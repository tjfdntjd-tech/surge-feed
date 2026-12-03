#!/usr/bin/env python3
"""V5 스캔 결과(scan_latest.json)를 급등주 피드 앱용 스냅샷으로 변환한다.

사용법:
    python3 tools/convert_scan.py [스캔 JSON 경로] [출력 경로]

기본값:
    입력: ~/workspace/goals/quant-app-v5-ui-redesign/hidden_files/scan_latest.json
    출력: app/src/main/assets/surge_snapshot.json

출력 스키마 (앱의 SurgeSnapshot / SurgeTicker와 일치):
    {
      "scan_date": "2026-11-30",          # 스캔 기준 거래일 (rows의 u_ref_date)
      "scan_run_kst": "2026-12-01T06:55:39+09:00",
      "regime": "강세",
      "source": "V5 통합 스캐너",
      "rows": [
        {
          "ticker": "MNDR",
          "name": "Mobile-health Network Solutions",
          "price": 1.38,
          "pct_change": 49.74,
          "u_score": 63.6,
          "u_grade": "B",
          "u_vsr": 5.79,
          "u_proj": 4.94,
          "catalyst": "—",
          "u_warn": "촉매 미확인(뉴스 지연 가능)",
          "u_why": "등락 +37.0% · ..."
        }
      ]
    }

행은 통합점수(u_score) 내림차순으로 정렬한다. 스캔 파일에 행이 없으면
출력도 빈 rows가 되며, 앱은 빈 피드 화면을 보여준다 (샘플을 넣지 않는다).
"""

import json
import sys
from pathlib import Path

DEFAULT_INPUT = Path.home() / "workspace/goals/quant-app-v5-ui-redesign/hidden_files/scan_latest.json"
DEFAULT_OUTPUT = Path(__file__).resolve().parent.parent / "app/src/main/assets/surge_snapshot.json"

FIELDS = (
    "ticker",
    "name",
    "price",
    "pct_change",
    "u_score",
    "u_grade",
    "u_vsr",
    "u_proj",
    "catalyst",
    "u_warn",
    "u_why",
)


def convert(scan: dict) -> dict:
    rows_in = scan.get("rows") or []
    rows = []
    for r in rows_in:
        row = {k: r.get(k) for k in FIELDS}
        # 숫자 필드 정리: 없으면 0, 소수점 자릿수 고정
        row["price"] = round(float(row["price"] or 0.0), 4)
        row["pct_change"] = round(float(row["pct_change"] or 0.0), 2)
        row["u_score"] = round(float(row["u_score"] or 0.0), 1)
        row["u_vsr"] = round(float(row["u_vsr"] or 0.0), 2)
        row["u_proj"] = round(float(row["u_proj"] or 0.0), 2)
        row["u_grade"] = str(row["u_grade"] or "—")
        row["catalyst"] = str(row["catalyst"] or "—")
        row["u_warn"] = str(row["u_warn"] or "")
        row["u_why"] = str(row["u_why"] or "")
        row["name"] = str(row["name"] or row["ticker"])
        row["ticker"] = str(row["ticker"] or "?")
        rows.append(row)
    rows.sort(key=lambda x: x["u_score"], reverse=True)

    ref_dates = {r.get("u_ref_date") for r in rows_in if r.get("u_ref_date")}
    scan_date = sorted(ref_dates)[-1] if ref_dates else ""
    regime = scan.get("regime") or {}
    return {
        "scan_date": scan_date,
        "scan_run_kst": scan.get("run_started_kst") or "",
        "regime": regime.get("label") or "",
        "source": "V5 통합 스캐너",
        "rows": rows,
    }


def main() -> int:
    in_path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_INPUT
    out_path = Path(sys.argv[2]) if len(sys.argv) > 2 else DEFAULT_OUTPUT
    scan = json.loads(in_path.read_text(encoding="utf-8"))
    snapshot = convert(scan)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(
        json.dumps(snapshot, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"scan_date={snapshot['scan_date'] or '(없음)'} rows={len(snapshot['rows'])} -> {out_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
