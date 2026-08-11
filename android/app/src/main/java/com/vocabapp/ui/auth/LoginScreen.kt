package com.vocabapp.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vocabapp.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // 登录成功后跳转
    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            onLoginSuccess()
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            shadowElevation = 6.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 标题
        Text(
            text = "VocabApp",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )

        Text(
            text = "英语单词记忆",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(48.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (uiState.loginMode == "phone") {
                    // ===== 手机号 + 验证码登录 =====
                    PhoneLoginContent(
                        phone = phone,
                        code = code,
                        onPhoneChange = { phone = it },
                        onCodeChange = { code = it },
                        uiState = uiState,
                        onSendCode = { viewModel.sendCode(phone) },
                        onLogin = { viewModel.phoneLogin(phone, code) },
                    )
                } else {
                    // ===== 邮箱 + 密码登录 =====
                    EmailLoginContent(
                        email = email,
                        password = password,
                        onEmailChange = { email = it },
                        onPasswordChange = { password = it },
                        uiState = uiState,
                        onLogin = { viewModel.login(email, password) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 错误提示
        uiState.error?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 切换登录方式
        if (uiState.loginMode == "phone") {
            TextButton(onClick = { viewModel.switchLoginMode("email") }) {
                Text("使用邮箱密码登录")
            }
        } else {
            TextButton(onClick = { viewModel.switchLoginMode("phone") }) {
                Text("使用手机号登录")
            }
        }

        // 注册链接（邮箱模式下显示）
        if (uiState.loginMode == "email") {
            TextButton(onClick = onNavigateToRegister) {
                Text("还没有账号？立即注册")
            }
        }
    }
}

@Composable
private fun PhoneLoginContent(
    phone: String,
    code: String,
    onPhoneChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    uiState: com.vocabapp.viewmodel.AuthUiState,
    onSendCode: () -> Unit,
    onLogin: () -> Unit,
) {
    // 手机号输入
    OutlinedTextField(
        value = phone,
        onValueChange = { onPhoneChange(it.filter { c -> c.isDigit() }) },
        label = { Text("手机号") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
        singleLine = true,
        prefix = { Text("+86 ") },
    )

    Spacer(modifier = Modifier.height(16.dp))

    // 验证码输入 + 获取按钮
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = code,
            onValueChange = { onCodeChange(it.filter { c -> c.isDigit() }.take(6)) },
            label = { Text("验证码") },
            modifier = Modifier.weight(1f),
            keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
            singleLine = true,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Button(
            onClick = onSendCode,
            enabled =
                !uiState.isLoading &&
                    phone.length == 11 &&
                    uiState.countdown == 0,
            modifier = Modifier.height(56.dp),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
        ) {
            Text(
                text = if (uiState.countdown > 0) "${uiState.countdown}s" else "获取验证码",
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // 登录按钮
    Button(
        onClick = onLogin,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(50.dp),
        shape = RoundedCornerShape(16.dp),
        enabled =
            !uiState.isLoading &&
                phone.length == 11 &&
                code.length == 6,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text("登录")
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "未注册手机号将自动创建账号",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun EmailLoginContent(
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    uiState: com.vocabapp.viewmodel.AuthUiState,
    onLogin: () -> Unit,
) {
    // 邮箱输入
    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text("邮箱") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        singleLine = true,
    )

    Spacer(modifier = Modifier.height(16.dp))

    // 密码输入
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("密码") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
        singleLine = true,
    )

    Spacer(modifier = Modifier.height(24.dp))

    // 登录按钮
    Button(
        onClick = onLogin,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(50.dp),
        shape = RoundedCornerShape(16.dp),
        enabled =
            !uiState.isLoading &&
                email.isNotBlank() &&
                password.isNotBlank(),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text("登录")
        }
    }
}
