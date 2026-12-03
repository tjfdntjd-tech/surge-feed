package com.wooseong.surgefeed.ui

import java.util.Locale

/** 가격 표시: $1 이상은 소수 2자리, 미만은 소수 4자리. */
fun formatPrice(price: Double): String {
    return if (price >= 1.0) {
        String.format(Locale.US, "$%,.2f", price)
    } else {
        String.format(Locale.US, "$%,.4f", price)
    }
}

/** 등락률 표시: 부호 포함, 소수 1자리 (예: +49.7%, -70.3%). */
fun formatPctChange(pctChange: Double): String {
    return String.format(Locale.US, "%+.1f%%", pctChange)
}

/** 배수 표시: 소수 1자리 (예: 5.8배). */
fun formatMultiple(value: Double): String {
    return String.format(Locale.US, "%.1f배", value)
}

/** 예상량 표시: 평균 대비 백분율 (예: 평균의 494%). u_proj 4.94 → 494%. */
fun formatProjPercent(proj: Double): String {
    return String.format(Locale.US, "평균의 %.0f%%", proj * 100.0)
}

/** 점수 표시: 소수 1자리 (예: 63.6). */
fun formatScore(score: Double): String {
    return String.format(Locale.US, "%.1f", score)
}
