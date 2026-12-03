package com.wooseong.surgefeed.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * V5 급등주 검증기와 같은 디자인 규칙.
 * - 다크 미니멀: 배경 #000000, 카드 #101010 / #141414
 * - 한국식 색상: 상승 = 빨강 #FF3B30, 하락 = 파랑 #2E7CF6
 */
val UpRed = Color(0xFFFF3B30)
val DownBlue = Color(0xFF2E7CF6)
val CardDark = Color(0xFF101010)
val CardDarkAlt = Color(0xFF141414)
val WarningAmber = Color(0xFFFFB020)
val MutedGray = Color(0xFF9CA3AF)
val DividerDark = Color(0xFF2A2A2A)
val BadgeGray = Color(0xFF2A2A2A)

private val DarkColors = darkColorScheme(
    primary = UpRed,
    onPrimary = Color.White,
    secondary = DownBlue,
    onSecondary = Color.White,
    background = Color(0xFF000000),
    onBackground = Color.White,
    surface = CardDark,
    onSurface = Color.White,
    surfaceVariant = CardDarkAlt,
    onSurfaceVariant = MutedGray,
    outline = DividerDark,
    error = UpRed,
    onError = Color.White,
)

@Composable
fun SurgeFeedTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content,
    )
}

/** 등락률 색상: 0 이상이면 빨강(상승), 음수면 파랑(하락). */
fun changeColor(pctChange: Double): Color {
    return if (pctChange >= 0.0) UpRed else DownBlue
}
