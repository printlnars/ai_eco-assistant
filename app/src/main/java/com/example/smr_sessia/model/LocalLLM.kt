package com.example.smr_sessia.model

import android.content.Context
import android.util.Log
import com.example.smr_sessia.AppConfig
import org.json.JSONObject
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * Класс для работы с локальной LLM через TensorFlow Lite
 */
class LocalLLM(private val context: Context) {

    private var interpreter: Interpreter? = null
    private var vocab: Map<String, Int>? = null
    private var reverseVocab: Map<Int, String>? = null

    init {
        try {
            loadModel()
            loadVocab()
        } catch (e: Exception) {
            Log.e("LocalLLM", "Ошибка инициализации модели: ${e.message}")
        }
    }

    private fun loadModel() {
        try {
            val assetManager = context.assets
            val modelFile = assetManager.openFd(AppConfig.MODEL_PATH)
            val inputStream = FileInputStream(modelFile.fileDescriptor)
            val fileChannel = inputStream.channel
            val startOffset = modelFile.startOffset
            val declaredLength = modelFile.declaredLength
            val buffer: MappedByteBuffer = fileChannel.map(
                FileChannel.MapMode.READ_ONLY,
                startOffset,
                declaredLength
            )
            interpreter = Interpreter(buffer)
            Log.d("LocalLLM", "Модель загружена успешно")
        } catch (e: Exception) {
            Log.e("LocalLLM", "Ошибка загрузки модели: ${e.message}")
            throw e
        }
    }

    private fun loadVocab() {
        try {
            val assetManager = context.assets
            val vocabStream = assetManager.open(AppConfig.VOCAB_PATH)
            val vocabJson = vocabStream.bufferedReader().use { it.readText() }
            // Парсим JSON
            val jsonObject = org.json.JSONObject(vocabJson)
            val tempVocab = mutableMapOf<String, Int>()
            jsonObject.keys().forEach { key ->
                tempVocab[key] = jsonObject.getInt(key)
            }
            vocab = tempVocab
            reverseVocab = vocab?.entries?.associate { it.value to it.key }
            Log.d("LocalLLM", "Словарь загружен, размер: ${vocab?.size}")
        } catch (e: Exception) {
            Log.e("LocalLLM", "Ошибка загрузки словаря: ${e.message}")
            // Fallback на простой словарь
            vocab = mapOf("hello" to 1, "world" to 2, "eco" to 16, "assistant" to 17)
            reverseVocab = vocab?.entries?.associate { it.value to it.key }
        }
    }

    fun generateResponse(input: String, contextMessages: List<String> = emptyList()): String {
        if (interpreter == null) {
            return fallbackResponse(input)
        }

        try {
            // Строим prompt с ролью и контекстом
            val prompt = buildPrompt(input, contextMessages)
            
            // Токенизируем
            val tokens = tokenize(prompt)
            
            // Ограничиваем длину
            val maxLength = AppConfig.MAX_SEQUENCE_LENGTH
            val inputTokens = tokens.take(maxLength).toIntArray()
            
            // Создаем input buffer
            val inputBuffer = java.nio.ByteBuffer.allocateDirect(4 * maxLength)
                .order(java.nio.ByteOrder.nativeOrder())
            for (token in inputTokens) {
                inputBuffer.putInt(token)
            }
            // Дополняем нулями
            while (inputBuffer.position() < inputBuffer.capacity()) {
                inputBuffer.putInt(0)
            }
            inputBuffer.rewind()
            
            // Attention mask (все 1 для input)
            val attentionBuffer = java.nio.ByteBuffer.allocateDirect(4 * maxLength)
                .order(java.nio.ByteOrder.nativeOrder())
            for (i in 0 until inputTokens.size) {
                attentionBuffer.putInt(1)
            }
            for (i in inputTokens.size until maxLength) {
                attentionBuffer.putInt(0)
            }
            attentionBuffer.rewind()
            
            // Output buffer для logits [batch=1, seq_len=maxLength, vocab_size=50257]
            val vocabSize = 50257 // GPT-2 vocab size
            val outputBuffer = java.nio.ByteBuffer.allocateDirect(4 * maxLength * vocabSize)
                .order(java.nio.ByteOrder.nativeOrder())
            
            // Inference
            val inputs = arrayOf<Any>(inputBuffer, attentionBuffer)
            val outputs = mutableMapOf<Int, Any>(0 to outputBuffer)
            
            interpreter?.runForMultipleInputsOutputs(inputs, outputs)
            
            // Получаем logits последнего токена
            val lastTokenIndex = inputTokens.size - 1
            val logits = FloatArray(vocabSize)
            outputBuffer.position(4 * lastTokenIndex * vocabSize)
            for (i in 0 until vocabSize) {
                logits[i] = outputBuffer.getFloat()
            }
            
            // Выбираем следующий токен (argmax для простоты)
            var nextToken = 0
            var maxLogit = Float.NEGATIVE_INFINITY
            for (i in 0 until vocabSize) {
                if (logits[i] > maxLogit) {
                    maxLogit = logits[i]
                    nextToken = i
                }
            }
            
            // Генерируем простой ответ на основе токена
            val generatedText = detokenize(listOf(nextToken))
            
            // Если генерация не удалась, используем резервную логику
            return if (generatedText.isNotBlank()) {
                generatedText
            } else {
                fallbackResponse(input)
            }
            
        } catch (e: Exception) {
            Log.e("LocalLLM", "Ошибка генерации с моделью: ${e.message}")
            return fallbackResponse(input)
        }
    }
    
    private fun fallbackResponse(input: String): String {
        // Резервная логика как раньше
        val lowerInput = input.lowercase()
        
        val electricityResponses = listOf(
            "Чтобы сэкономить электричество: выключайте свет, когда выходите из комнаты, используйте LED лампы, отключайте устройства от розеток в режиме ожидания.",
            "Советы по электричеству: переходите на энергосберегающие лампы, используйте умные розетки для автоматического отключения, проверяйте холодильник на правильную температуру.",
            "Экономия электроэнергии: мойте посуду вручную вместо посудомоечной машины при малом количестве, сушите бельё на воздухе вместо сушилки.",
            "Для снижения счетов за свет: устанавливайте датчики движения для освещения, используйте естественный свет днем, выбирайте бытовую технику класса A+++."
        )
        
        val waterResponses = listOf(
            "Советы по экономии воды: принимайте душ вместо ванны, проверяйте краны на протечки, используйте посудомоечную машину только при полной загрузке.",
            "Экономия воды: устанавливайте аэраторы на краны, собирайте дождевую воду для полива растений, ремонтируйте протекающие унитазы.",
            "Водосбережение: стирайте бельё в холодной воде, принимайте короткий душ (5 минут), используйте двойную кнопку на унитазе.",
            "Советы по воде: проверяйте счетчики на утечки, используйте лейку для душа с ограничителем, поливайте газон рано утром или поздно вечером."
        )
        
        val gasResponses = listOf(
            "Экономия газа: готовьте с крышкой на кастрюле, используйте микроволновку для разогрева небольших порций, проверьте плиту на утечки.",
            "Советы по газу: поддерживайте котел в чистоте, используйте конвекционную духовку, готовьте несколько блюд одновременно.",
            "Газосбережение: устанавливайте термостат на котле, утепляйте трубы, используйте мультиварку вместо плиты для тушения.",
            "Для снижения расходов на газ: проверяйте окна на герметичность, используйте тепловые завесы, переходите на электрические приборы где возможно."
        )
        
        val heatingResponses = listOf(
            "Снижение расходов на отопление: утеплите окна и двери, снизьте температуру на 1-2 градуса, используйте термостат.",
            "Экономия тепла: устанавливайте программируемые термостаты, используйте тепловые шторы, проверяйте систему отопления на утечки.",
            "Советы по отоплению: поддерживайте температуру 20-22°C в жилых комнатах, используйте коврики под батареями, утепляйте чердак.",
            "Теплосбережение: закрывайте двери в неиспользуемые комнаты, используйте тепловизор для поиска утечек, устанавливайте рекуператоры воздуха."
        )
        
        val generalResponses = listOf(
            "Общие советы: проводите энергоаудит дома, покупайте энергоэффективную технику, меняйте привычки потребления.",
            "Для комплексной экономии: отслеживайте потребление через приложения, устанавливайте солнечные панели, присоединяйтесь к программам энергосбережения.",
            "Полезные привычки: выключайте все приборы перед сном, используйте таймеры для освещения, выбирайте сезонные продукты для снижения транспорта.",
            "Эко-советы: сортируйте мусор, используйте многоразовые сумки, экономьте бумагу - всё это косвенно влияет на коммунальные платежи."
        )
        
        val greetingResponses = listOf(
            "Привет! Я Эко-Ассистент. Чем могу помочь сэкономить на коммунальных услугах?",
            "Здравствуйте! Готов помочь оптимизировать расходы на коммуналку. Что вас интересует?",
            "Приветствую! Расскажите, с какими коммунальными услугами нужна помощь?",
            "Добрый день! Я здесь, чтобы дать советы по экономии электроэнергии, воды и газа."
        )
        
        val thanksResponses = listOf(
            "Пожалуйста! Если есть ещё вопросы, спрашивайте.",
            "Рад помочь! Не стесняйтесь задавать вопросы по экологии.",
            "Всегда пожалуйста! Экономьте разумно и экологично.",
            "Буду рад ответить на дополнительные вопросы!"
        )
        
        val defaultResponses = listOf(
            "Это интересный вопрос. Для точного совета рекомендую провести аудит потребления или обратиться к специалистам. Могу дать общие рекомендации по экономии.",
            "К сожалению, этот вопрос не по теме коммунальных услуг. Могу помочь с советами по экономии электричества, воды, газа или тепла.",
            "Давайте вернёмся к теме экологии и коммуналки. Что вас интересует: свет, вода, газ или отопление?",
            "Я специализируюсь на советах по коммунальным услугам. Задайте вопрос по экономии ресурсов, и я дам конкретные рекомендации."
        )
        
        val responseList = when {
            lowerInput.contains("электричество") || lowerInput.contains("electricity") || lowerInput.contains("свет") || lowerInput.contains("ламп") -> electricityResponses
            lowerInput.contains("вода") || lowerInput.contains("water") || lowerInput.contains("душ") || lowerInput.contains("кран") -> waterResponses
            lowerInput.contains("газ") || lowerInput.contains("gas") || lowerInput.contains("плит") || lowerInput.contains("котел") -> gasResponses
            lowerInput.contains("тепло") || lowerInput.contains("отопление") || lowerInput.contains("heating") || lowerInput.contains("батаре") -> heatingResponses
            lowerInput.contains("привет") || lowerInput.contains("hello") || lowerInput.contains("здравствуй") -> greetingResponses
            lowerInput.contains("спасибо") || lowerInput.contains("thank") || lowerInput.contains("благодар") -> thanksResponses
            lowerInput.contains("совет") || lowerInput.contains("эконом") || lowerInput.contains("tip") || lowerInput.contains("эко") -> generalResponses
            else -> defaultResponses
        }
        
        return responseList.random()
    }

    private fun buildPrompt(input: String, contextMessages: List<String>): String {
        val context = contextMessages.takeLast(5).joinToString("\n")
        return "${AppConfig.ROLE_PROMPT}\n$context\nПользователь: $input\nАссистент:"
    }

    private fun tokenize(text: String): List<Int> {
        // Упрощённая токенизация
        return text.split(" ").map { vocab?.get(it.lowercase()) ?: 0 }.take(AppConfig.MAX_SEQUENCE_LENGTH)
    }

    private fun detokenize(tokens: List<Int>): String {
        // Упрощённая детокенизация
        return tokens.map { reverseVocab?.get(it) ?: "" }.joinToString(" ")
    }

    fun close() {
        interpreter?.close()
        interpreter = null
    }
}