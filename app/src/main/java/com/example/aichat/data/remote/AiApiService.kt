package com.example.aichat.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

/**
 * AI API 服务接口
 * 
 * 这是一个示例接口，展示如何集成不同的AI服务
 * 可以根据实际使用的AI服务进行调整
 */
interface AiApiService {
    
    /**
     * 发送消息到AI服务
     */
    @Headers("Content-Type: application/json")
    @POST("v1/chat/completions")
    suspend fun sendMessage(@Body request: ChatRequest): ChatResponse
    
    companion object {
        /**
         * 创建Retrofit实例
         * 
         * 使用示例：
         * val apiService = AiApiService.create(
         *     baseUrl = "https://api.openai.com/",
         *     apiKey = "your-api-key"
         * )
         */
        fun create(baseUrl: String, apiKey: String): AiApiService {
            val okHttpClient = okhttp3.OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer $apiKey")
                        .build()
                    chain.proceed(request)
                }
                .addInterceptor(okhttp3.logging.HttpLoggingInterceptor().apply {
                    level = okhttp3.logging.HttpLoggingInterceptor.Level.BODY
                })
                .build()
            
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AiApiService::class.java)
        }
    }
}

/**
 * 聊天请求
 */
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Float = 0.7f,
    val max_tokens: Int? = null,
    val stream: Boolean = false
)

/**
 * 聊天消息
 */
data class ChatMessage(
    val role: String,  // "system", "user", "assistant"
    val content: String
)

/**
 * 聊天响应
 */
data class ChatResponse(
    val id: String,
    val created: Long,
    val model: String,
    val choices: List<Choice>,
    val usage: Usage?
)

data class Choice(
    val index: Int,
    val message: ChatMessage,
    val finish_reason: String?
)

data class Usage(
    val prompt_tokens: Int,
    val completion_tokens: Int,
    val total_tokens: Int
)

/**
 * AI服务仓库
 * 封装AI API调用逻辑
 */
class AiRepository(
    private val apiService: AiApiService
) {
    /**
     * 发送消息并获取AI回复
     */
    suspend fun getAiResponse(
        messages: List<ChatMessage>,
        model: String = "gpt-3.5-turbo"
    ): String {
        try {
            val request = ChatRequest(
                model = model,
                messages = messages
            )
            
            val response = apiService.sendMessage(request)
            return response.choices.firstOrNull()?.message?.content 
                ?: "抱歉，我现在无法回复"
                
        } catch (e: Exception) {
            throw AiException("AI服务调用失败: ${e.message}", e)
        }
    }
    
    /**
     * 构建消息历史
     * 将数据库中的消息转换为API需要的格式
     */
    fun buildMessageHistory(
        messages: List<com.example.aichat.data.model.Message>,
        systemPrompt: String = "你是一个有帮助的AI助手"
    ): List<ChatMessage> {
        val result = mutableListOf<ChatMessage>()
        
        // 添加系统提示
        result.add(ChatMessage(role = "system", content = systemPrompt))
        
        // 添加历史消息
        messages.forEach { message ->
            result.add(
                ChatMessage(
                    role = if (message.isFromUser) "user" else "assistant",
                    content = message.content
                )
            )
        }
        
        return result
    }
}

/**
 * AI异常类
 */
class AiException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * 使用示例：
 * 
 * // 1. 创建API服务
 * val apiService = AiApiService.create(
 *     baseUrl = "https://api.openai.com/",
 *     apiKey = "your-api-key"
 * )
 * 
 * // 2. 创建仓库
 * val aiRepository = AiRepository(apiService)
 * 
 * // 3. 在ViewModel中使用
 * viewModelScope.launch {
 *     try {
 *         val messages = buildMessageHistory(chatMessages)
 *         val response = aiRepository.getAiResponse(messages)
 *         // 处理响应
 *     } catch (e: AiException) {
 *         // 处理错误
 *     }
 * }
 */
