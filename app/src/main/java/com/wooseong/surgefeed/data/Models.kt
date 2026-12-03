package com.wooseong.surgefeed.data

import kotlinx.serialization.Serializable

/**
 * 급등주 1종목. V5 스캐너의 스캔 결과 행과 같은 필드명을 쓴다.
 * 모든 필드에 기본값이 있어, 원격 JSON에 일부 필드가 없어도 파싱이 깨지지 않는다.
 */
@Serializable
data class SurgeTicker(
    val ticker: String = "?",
    val name: String = "",
    val price: Double = 0.0,
    /** 당일 등락률(%). 양수면 상승, 음수면 하락. */
    val pct_change: Double = 0.0,
    /** 통합점수. 피드 정렬 기준 (내림차순). */
    val u_score: Double = 0.0,
    /** 통합점수 등급 (B / C / — 등). */
    val u_grade: String = "—",
    /** 거래량 급증 배수 (3일/3개월 거래량 대비). */
    val u_vsr: Double = 0.0,
    /** 예상량 = 예상 마감 거래량 / 평균 거래량. 4.94이면 평균의 494%. */
    val u_proj: Double = 0.0,
    /** 촉매 한 줄. 없으면 "—". */
    val catalyst: String = "—",
    /** 경고 문구. 없으면 빈 문자열. */
    val u_warn: String = "",
    /** 점수 근거 한 줄. */
    val u_why: String = "",
)

/**
 * 앱에 번들되는 스냅샷 한 개. assets/surge_snapshot.json 과 같은 형태이며,
 * 원격 JSON URL에서 가져오는 파일도 이 스키마를 따라야 한다.
 */
@Serializable
data class SurgeSnapshot(
    /** 스캔 기준 거래일 (예: "2026-11-30"). 화면에 "데이터 기준"으로 표시한다. */
    val scan_date: String = "",
    /** 스캔 실행 시각 (KST, ISO 8601). 참고용. */
    val scan_run_kst: String = "",
    /** 장세 라벨 (예: "강세"). 없으면 빈 문자열. */
    val regime: String = "",
    /** 데이터 출처 표시용 (예: "V5 통합 스캐너"). */
    val source: String = "",
    val rows: List<SurgeTicker> = emptyList(),
) {
    /** 점수 내림차순으로 정렬한 복사본. */
    fun sortedByScore(): SurgeSnapshot = copy(rows = rows.sortedByDescending { it.u_score })
}
