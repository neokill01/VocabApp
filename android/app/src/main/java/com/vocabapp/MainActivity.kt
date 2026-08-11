package com.vocabapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.vocabapp.data.local.TokenManager
import com.vocabapp.ui.navigation.AppNavGraph
import com.vocabapp.ui.navigation.Routes
import com.vocabapp.ui.theme.VocabAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 启用沉浸式 edge-to-edge 显示
        enableEdgeToEdge()

        // 允许内容绘制到系统栏后面
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // 冷启动时检查是否已登录，直接跳转主页
        val tokenManager = TokenManager(this)
        val isLoggedIn = runBlocking {
            tokenManager.token.first() != null
        }
        val startDestination = if (isLoggedIn) Routes.HOME else Routes.LOGIN

        setContent {
            VocabAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    val navController = rememberNavController()
                    val startDest = remember { startDestination }
                    AppNavGraph(navController = navController, startDestination = startDest)
                }
            }
        }
    }
}
