package com.example.smr_sessia

/**
 * Конфигурация приложения для локальной LLM
 *
 * Для использования локальной модели:
 * 1. Скачайте модель TFLite (например, GPT-2 small) с Hugging Face
 * 2. Поместите файл модели в папку assets/models/
 * 3. Укажите путь к модели ниже
 *
 * Используемая модель: GPT-2 small (локальная)
 */
object AppConfig {
    const val MODEL_PATH = "models/gpt2_small.tflite"
    const val VOCAB_PATH = "models/gpt2_vocab.json"
    const val ROLE_PROMPT = "Ты Эко-Ассистент. Помогаешь пользователям оптимизировать расход коммунальных услуг и экономить деньги. Отвечай кратко и по делу."
    const val MAX_SEQUENCE_LENGTH = 512
}

