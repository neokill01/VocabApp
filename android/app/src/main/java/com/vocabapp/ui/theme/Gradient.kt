package com.vocabapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ══════════════════════════════════════════════════════════════════
// VocabApp - 渐变样式工具
// ══════════════════════════════════════════════════════════════════

/**
 * 紫色渐变背景 - 主要用于首页卡片、重要按钮
 */
val PurpleGradient = Brush.horizontalGradient(
    colors = listOf(GradientPurpleStart, GradientPurpleEnd)
)

/**
 * 橙色渐变背景 - 用于练习模式、强调元素
 */
val OrangeGradient = Brush.horizontalGradient(
    colors = listOf(GradientSunsetStart, GradientSunsetEnd)
)

/**
 * 蓝色渐变背景 - 用于统计、次要元素
 */
val BlueGradient = Brush.horizontalGradient(
    colors = listOf(GradientOceanStart, GradientOceanEnd)
)

/**
 * 紫色纵向渐变 - 用于登录页面背景
 */
val PurpleVerticalGradient = Brush.verticalGradient(
    colors = listOf(GradientPurpleStart, GradientPurpleEnd)
)

/**
 * 浅紫色渐变 - 用于卡片正面背景
 */
val LightPurpleGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFF3F0FF), Color(0xFFEDE9FE))
)

/**
 * 浅橙色渐变 - 用于卡片背面背景
 */
val LightOrangeGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFEDD5), Color(0xFFFED7AA))
)

/**
 * 渐变背景修饰符 - 紫色渐变
 */
fun Modifier.purpleGradient(): Modifier = this
    .background(PurpleGradient)

/**
 * 渐变背景修饰符 - 橙色渐变
 */
fun Modifier.orangeGradient(): Modifier = this
    .background(OrangeGradient)

/**
 * 渐变背景修饰符 - 蓝色渐变
 */
fun Modifier.blueGradient(): Modifier = this
    .background(BlueGradient)

/**
 * 渐变按钮样式 - 紫色渐变 + 圆角 + 阴影
 */
@Composable
fun Modifier.gradientButton(
    shape: RoundedCornerShape = RoundedCornerShape(16.dp)
): Modifier = this
    .shadow(
        elevation = 8.dp,
        shape = shape,
        ambientColor = GradientPurpleStart.copy(alpha = 0.3f),
        spotColor = GradientPurpleEnd.copy(alpha = 0.3f)
    )
    .clip(shape)
    .background(PurpleGradient)

/**
 * 渐变卡片样式 - 带阴影和圆角
 */
@Composable
fun Modifier.gradientCard(
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    elevation: Dp = 8.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.1f),
        spotColor = Color.Black.copy(alpha = 0.1f)
    )
    .clip(shape)
    .background(Color.White)

/**
 * 紫色渐变卡片样式
 */
@Composable
fun Modifier.purpleGradientCard(
    shape: RoundedCornerShape = RoundedCornerShape(20.dp)
): Modifier = this
    .shadow(
        elevation = 8.dp,
        shape = shape,
        ambientColor = GradientPurpleStart.copy(alpha = 0.2f),
        spotColor = GradientPurpleEnd.copy(alpha = 0.2f)
    )
    .clip(shape)
    .background(PurpleGradient)
