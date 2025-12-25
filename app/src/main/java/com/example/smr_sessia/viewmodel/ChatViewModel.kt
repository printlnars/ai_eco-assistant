package com.example.smr_sessia.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smr_sessia.AppConfig
import com.example.smr_sessia.model.ChatMessage
import com.example.smr_sessia.model.LocalLLM
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "Привет! Я Эко-Ассистент. Помогу вам оптимизировать расход коммунальных услуг и сэкономить деньги. Чем могу помочь?",
                isUser = false
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val localLLM = LocalLLM(application.applicationContext)
    
    fun sendMessage(text: String) {
        if (text.isBlank() || _isLoading.value) return
        
        // Добавляем сообщение пользователя
        val userMessage = ChatMessage(text = text.trim(), isUser = true)
        _messages.value = _messages.value + userMessage
        
        // Генерируем ответ с помощью локальной LLM
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                // Формируем контекст из последних сообщений
                val contextMessages = _messages.value
                    .filter { it.isUser }
                    .takeLast(5)
                    .map { "Пользователь: ${it.text}" } +
                    _messages.value
                        .filter { !it.isUser }
                        .takeLast(5)
                        .map { "Ассистент: ${it.text}" }
                
                // Генерируем ответ
                val aiResponse = withContext(Dispatchers.IO) {
                    localLLM.generateResponse(text.trim(), contextMessages)
                }
                
                val aiMessage = ChatMessage(text = aiResponse, isUser = false)
                _messages.value = _messages.value + aiMessage
                
            } catch (e: Exception) {
                val errorMessage = ChatMessage(
                    text = "Ошибка генерации ответа: ${e.message}",
                    isUser = false
                )
                _messages.value = _messages.value + errorMessage
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        localLLM.close()
    }
}
