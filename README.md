# 급등주 피드 (Surge Feed)

틱톡처럼 위로 넘겨 읽는 급등주 카드 피드 앱. 한 화면에 한 종목, 통합점수 높은 순으로 보여준다.
V5 급등주 검증기(Streamlit)의 스캔 결과를 안드로이드에서 카드 피드로 보는 v1 앱이다.

> **투자 조언이 아닙니다.** 이 앱은 스캔 스냅샷 기준 데이터를 보여줄 뿐이며, 실시간 시세가 아닙니다.

## 번들 스냅샷 (현재 데이터)

| 항목 | 값 |
| --- | --- |
| 스캔 기준일 (데이터 기준) | **2026-11-30** |
| 스캔 실행 시각 (KST) | 2026-12-01 06:55:39 |
| 행 수 | **17행** (실제 스캔 결과, 샘플 아님) |
| 장세 | 강세 |
| 상위 3종목 | MNDR 63.6 B · DOGZ 57.7 C · BNAI 50.9 C |
| 출처 파일 | `app/src/main/assets/surge_snapshot.json` |

## 기능 (v1)

- **세로 피드**: `VerticalPager`로 한 화면에 한 종목씩 넘겨 보기. 점수(u_score) 내림차순 정렬.
- **카드 내용**: 티커, 종목명, 현재가, 등락률(상승 빨강 `#FF3B30` / 하락 파랑 `#2E7CF6`), 통합점수 + 등급 배지(B/C), 거래량 급증 배수, 예상량(평균 대비 %), 촉매 한 줄, 경고 문구.
- **상세 화면**: 카드를 누르면 이동. 점수 근거(u_why), 촉매·경고 전문, 점수·거래량 수치 전부 표시.
- **새로고침**: 상단 새로고침 버튼이 데이터 소스를 다시 읽는다 (번들 또는 설정한 원격 URL).
- **설정 화면**: 원격 JSON URL 입력란. URL이 있으면 OkHttp로 가져오고, 실패하면 번들 스냅샷으로 자동 폴백. URL이 비어 있으면 번들 데이터만 쓴다. (DataStore에 저장)
- **디자인**: V5 앱과 같은 규칙 — 다크 미니멀 (배경 `#000000`, 카드 `#101010`/`#141414`), 한국식 상승/하락 색상. UI 언어 한국어.

## 기술 스택

- Kotlin 2.0.21 + Jetpack Compose (Material 3), 싱글 모듈 앱
- minSdk 26, targetSdk 34, compileSdk 34
- AGP 8.5.2, Gradle 8.7, Compose BOM 2024.09.00
- Navigation Compose 2.7.7, DataStore Preferences 1.1.1, OkHttp 4.12.0, kotlinx-serialization-json 1.7.1

## Android Studio로 여는 방법

1. Android Studio를 열고 **Open** → 이 폴더(`surge-feed`)를 선택한다.
2. JDK 17, Android SDK(API 34)가 설치되어 있어야 한다.
3. 첫 동기화에서 Gradle이 필요한 의존성을 다운로드한다 (인터넷 필요).
4. 실기기 또는 에뮬레이터를 연결하고 **Run** ▶ 을 누른다.

## APK 빌드 방법

```bash
# 디버그 APK
./gradlew assembleDebug
# 생성 위치: app/build/outputs/apk/debug/app-debug.apk

# 릴리스 APK (minify 비활성화 상태)
./gradlew assembleRelease
# 생성 위치: app/build/outputs/apk/release/app-release-unsigned.apk
```

## 스냅샷 새로고침 방법 (로컬 스캔 파일을 assets에 교체)

스캔이 새로 돌면 번들 스냅샷을 교체한다. `tools/convert_scan.py`가 변환을 해준다.

```bash
# 1. 최신 스캔 결과를 변환해 assets에 덮어쓴다 (기본 입력은 scan_latest.json)
python3 tools/convert_scan.py

# 다른 스캔 파일을 쓰려면 경로를 직접 지정한다
python3 tools/convert_scan.py /경로/scan_latest.json app/src/main/assets/surge_snapshot.json

# 2. 변환 결과 확인 (스캔 날짜·행 수 출력됨)
#    예: scan_date=2026-11-30 rows=17 -> .../surge_snapshot.json

# 3. 앱을 다시 빌드·설치한다 (./gradlew assembleDebug 후 설치)
```

변환 규칙: `rows`의 11개 필드(`ticker, name, price, pct_change, u_score, u_grade, u_vsr, u_proj, catalyst, u_warn, u_why`)만 뽑아 점수 내림차순으로 정렬하고, 스캔 기준일(`u_ref_date`)을 `scan_date`로 기록한다. 스캔 파일에 행이 없으면 빈 피드가 되며 샘플을 넣지 않는다.

원격으로 쓰고 싶으면 스캔 JSON을 어딘가에 호스팅한 뒤 앱의 **설정 → 원격 JSON URL**에 입력한다. 원격 파일도 `surge_snapshot.json`과 같은 스키마여야 한다.

## 빌드 보류 사유

**이 VM에서는 `./gradlew assembleDebug`을 실행하지 않았다.** 샌드박스가 JVM의 TCP 루프백 연결을 차단해서 Gradle 빌드가 현재 돌지 않기 때문이다 (1번 앱 작업에서 확인됨). 코드 완성·전수 검토까지만 수행했고, 빌드는 사용자가 권한 설정을 바꾼 뒤 직접 실행할 예정이다.

검증한 내용 (빌드 없이):
- Kotlin 파일 9개, 리소스·매니페스트 전수 재검토 (타입 불일치, 없는 import, 리소스 이름 오타 등)
- `R.string.*` 참조 39개 전수 대조 — 누락 0개
- 번들 JSON 스키마 대조 — `SurgeSnapshot`/`SurgeTicker`와 일치, 17행, 점수 내림차순 정렬 확인
- XML 7개 파일 well-formed 확인
- 네비게이션 연결 확인: 피드 → 상세(`detail/{ticker}`) → 설정, 공유 ViewModel로 같은 스냅샷 참조

## 알려진 한계

- **실기기 테스트를 하지 않았다.** 빌드 보류 상태라 화면 동작·레이아웃을 실기기에서 확인하지 못했다. Android Studio에서 빌드 후 실기기 확인이 필요하다.
- **데이터는 스냅샷 기준이라 실시간이 아니다.** 번들 데이터는 2026-11-30 스캔 결과이며, 앱이 켜져 있는 동안 시세가 갱신되지 않는다. 새로고침은 번들/원격 JSON을 다시 읽을 뿐이다.
- 원격 JSON은 http(s) URL만 지원한다. 인증이 필요한 URL은 지원하지 않는다.
- 피드 카드의 촉매·경고는 최대 2줄까지만 보이고, 전문은 상세 화면에서 확인한다.
