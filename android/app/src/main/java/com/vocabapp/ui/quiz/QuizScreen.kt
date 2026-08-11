package com.vocabapp.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vocabapp.data.local.TTSManager
import com.vocabapp.ui.components.SpeakerButton
import com.vocabapp.ui.theme.*
import com.vocabapp.viewmodel.QuizType
import com.vocabapp.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    onBack: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var spellingInput by remember { mutableStateOf("") }
    val context = LocalContext.current
    val ttsManager =
        remember {
            TTSManager().also { it.init(context) }
        }

    DisposableEffect(Unit) {
        onDispose { ttsManager.shutdown() }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("练习模式") },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                modifier = Modifier.background(
                    Brush.horizontalGradient(
                        colors = listOf(GradientPurpleStart, GradientPurpleEnd)
                    )
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.isComplete -> {
                QuizCompleteScreen(
                    totalQuestions = uiState.questions.size,
                    correctCount = uiState.correctCount,
                    onRestart = { viewModel.resetQuiz() },
                    onBack = onBack,
                )
            }

            uiState.questions.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("暂无可练习的单词", style = MaterialTheme.typography.bodyLarge)
                }
            }

            else -> {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                ) {
                    // 顶部：进度和题型选择
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "第 ${uiState.currentIndex + 1}/${uiState.questions.size} 题",
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        // 题型切换
                        Row {
                            FilterChip(
                                selected = uiState.quizType == QuizType.CHOOSE_MEANING,
                                onClick = { viewModel.setQuizType(QuizType.CHOOSE_MEANING) },
                                label = { Text("选词义") },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            FilterChip(
                                selected = uiState.quizType == QuizType.SPELLING,
                                onClick = { viewModel.setQuizType(QuizType.SPELLING) },
                                label = { Text("拼写") },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 渐变进度条
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(viewModel.getProgress())
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(GradientPurpleStart, GradientPurpleEnd)
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // 题目
                    val question = uiState.questions[uiState.currentIndex]

                    // 显示单词 - 渐变卡片
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(20.dp),
                                ambientColor = GradientPurpleStart.copy(alpha = 0.2f),
                                spotColor = GradientPurpleEnd.copy(alpha = 0.2f)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(GradientPurpleStart, GradientPurpleEnd)
                                )
                            )
                    ) {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = question.word.word,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = Color.White
                                )
                                SpeakerButton(word = question.word.word, ttsManager = ttsManager)
                            }
                            question.word.phonetic?.let {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 根据题型显示不同内容
                    when (uiState.quizType) {
                        QuizType.CHOOSE_MEANING -> {
                            ChooseMeaningContent(
                                question = question,
                                selectedOption = uiState.selectedOption,
                                isAnswered = uiState.isAnswered,
                                isCorrect = uiState.isCorrect,
                                onSelectOption = { viewModel.selectOption(it) },
                                onNext = { viewModel.nextQuestion() },
                            )
                        }

                        QuizType.SPELLING -> {
                            SpellingContent(
                                question = question,
                                userInput = spellingInput,
                                onInputChange = { spellingInput = it },
                                isAnswered = uiState.isAnswered,
                                isCorrect = uiState.isCorrect,
                                onCheck = {
                                    viewModel.checkSpelling(spellingInput)
                                },
                                onNext = {
                                    spellingInput = ""
                                    viewModel.nextQuestion()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseMeaningContent(
    question: com.vocabapp.viewmodel.QuizQuestion,
    selectedOption: Int?,
    isAnswered: Boolean,
    isCorrect: Boolean,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
) {
    Column {
        Text(
            text = "选择正确的词义：",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )

        Spacer(modifier = Modifier.height(16.dp))

        for ((index, option) in question.options.withIndex()) {
            val isSelected = selectedOption == index
            val isCorrectOption = index == question.correctIndex

            val containerColor =
                when {
                    !isAnswered -> MaterialTheme.colorScheme.surfaceVariant
                    isCorrectOption -> MaterialTheme.colorScheme.primaryContainer
                    isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }

            OutlinedCard(
                onClick = { if (!isAnswered) onSelectOption(index) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
                enabled = !isAnswered,
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${'A' + index}.",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(32.dp),
                    )
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }

        // 答案反馈
        if (isAnswered) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            if (isCorrect) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                    ),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = null,
                        tint =
                            if (isCorrect) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCorrect) "回答正确！" else "回答错误",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNext,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp),
            ) {
                Text("下一题")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpellingContent(
    question: com.vocabapp.viewmodel.QuizQuestion,
    userInput: String,
    onInputChange: (String) -> Unit,
    isAnswered: Boolean,
    isCorrect: Boolean,
    onCheck: () -> Unit,
    onNext: () -> Unit,
) {
    Column {
        Text(
            text = "根据词义拼写单词：",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = question.word.meaningCn,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = userInput,
            onValueChange = onInputChange,
            label = { Text("输入单词") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isAnswered,
            isError = isAnswered && !isCorrect,
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (!isAnswered) {
            Button(
                onClick = onCheck,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                enabled = userInput.isNotBlank(),
            ) {
                Text("确认")
            }
        } else {
            // 答案反馈
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            if (isCorrect) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                    ),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint =
                                if (isCorrect) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCorrect) "拼写正确！" else "拼写错误",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    if (!isCorrect) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "正确答案：${question.word.word}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNext,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp),
            ) {
                Text("下一题")
            }
        }
    }
}

@Composable
fun QuizCompleteScreen(
    totalQuestions: Int,
    correctCount: Int,
    onRestart: () -> Unit,
    onBack: () -> Unit,
) {
    val accuracy = if (totalQuestions > 0) (correctCount * 100 / totalQuestions) else 0

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // 奖杯图标 - 渐变背景
        Box(
            modifier = Modifier
                .size(100.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(50.dp),
                    ambientColor = GradientPurpleStart.copy(alpha = 0.3f),
                    spotColor = GradientPurpleEnd.copy(alpha = 0.3f)
                )
                .clip(RoundedCornerShape(50.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(GradientPurpleStart, GradientPurpleEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.EmojiEvents,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = Color.White,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "练习完成！",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 成绩统计 - 渐变卡片
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = GradientPurpleStart.copy(alpha = 0.2f),
                    spotColor = GradientPurpleEnd.copy(alpha = 0.2f)
                )
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(GradientPurpleStart, GradientPurpleEnd)
                    )
                )
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "$accuracy%",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "正确率",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f),
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$correctCount",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            "正确",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${totalQuestions - correctCount}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            "错误",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$totalQuestions",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            "总题数",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRestart,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = GradientPurpleStart.copy(alpha = 0.3f),
                        spotColor = GradientPurpleEnd.copy(alpha = 0.3f)
                    ),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GradientPurpleStart,
                contentColor = Color.White
            ),
        ) {
            Text("再练一次", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("返回首页")
        }
    }
}
