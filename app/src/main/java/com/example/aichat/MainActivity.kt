package com.example.aichat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aichat.data.local.database.ChatDatabase
import com.example.aichat.data.repository.ChatRepository
import com.example.aichat.ui.screens.ChatScreen
import com.example.aichat.ui.screens.ConversationListScreen
import com.example.aichat.ui.theme.AIChatTheme
import com.example.aichat.ui.viewmodel.ChatViewModel
import com.example.aichat.ui.viewmodel.ChatViewModelFactory
import kotlinx.coroutines.launch

/**
 * 主Activity
 */
class MainActivity : ComponentActivity() {
    
    private lateinit var database: ChatDatabase
    private lateinit var repository: ChatRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 初始化数据库和仓库
        database = ChatDatabase.getDatabase(applicationContext)
        repository = ChatRepository(
            messageDao = database.messageDao(),
            conversationDao = database.conversationDao()
        )
        
        setContent {
            AIChatTheme {
                // Surface 铺满整屏（含状态栏/导航栏区域），背景色会填满，避免黑边
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 仅内容区应用安全区内边距，Box 填满剩余空间
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        ChatApp(repository = repository)
                    }
                }
            }
        }
    }
}

/**
 * 聊天应用主组件
 */
@Composable
fun ChatApp(
    repository: ChatRepository
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.ConversationList) }
    var currentConversationId by remember { mutableStateOf<Long?>(null) }
    val coroutineScope = rememberCoroutineScope()
    
    // 获取会话列表
    val conversations by repository.getAllConversations()
        .collectAsState(initial = emptyList())
    
    when (val screen = currentScreen) {
        is Screen.ConversationList -> {
            ConversationListScreen(
                conversations = conversations,
                onConversationClick = { conversationId ->
                    currentConversationId = conversationId
                    currentScreen = Screen.Chat(conversationId)
                },
                onCreateConversation = {
                    coroutineScope.launch {
                        val newConversationId = repository.createConversation(
                            title = "新会话 ${System.currentTimeMillis() % 10000}"
                        )
                        currentConversationId = newConversationId
                        currentScreen = Screen.Chat(newConversationId)
                    }
                },
                onDeleteConversation = { conversationId ->
                    coroutineScope.launch {
                        repository.deleteConversation(conversationId)
                    }
                },
                onTogglePin = { conversationId, isPinned ->
                    coroutineScope.launch {
                        repository.toggleConversationPin(conversationId, isPinned)
                    }
                }
            )
        }
        
        is Screen.Chat -> {
            val conversationId = screen.conversationId
            val viewModel: ChatViewModel = viewModel(
                factory = ChatViewModelFactory(repository, conversationId)
            )
            
            ChatScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    currentScreen = Screen.ConversationList
                }
            )
        }
    }
}

/**
 * 屏幕导航
 */
sealed class Screen {
    object ConversationList : Screen()
    data class Chat(val conversationId: Long) : Screen()
}
