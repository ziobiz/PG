# Ops Export — 가맹 정산주기·영업일 (ON 연동)

인증·Base URL은 `docs/ops_export_api_ON_연동.md`와 같습니다. `Authorization: Bearer <OPS_SYNC_TOKEN>`, prefix `/api/ops/export/v1`.
공통 응답은 `{ ok, exportedAt, cursor, items }`이며, 토큰이 없거나 틀리면 `401 { "ok": false, "error": "unauthorized" }`입니다.

## 1. `GET /merchant-settlement-meta`

전체 가맹(MERCHANT)의 정산주기와 영업일 프로필. 가맹코드 오름차순.

| 필드 | 설명 |
|------|------|
| `merchantCode` / `merchantName` | 가맹 코드·이름 |
| `masterDistCode` | 가장 가까운 총판 코드. 없으면 `null` |
| `calcCycle` | 가맹 정산주기 저장값(`W7`, `D3` 등). 없으면 `null` |
| `holidayProfileName` | ICOPAY 유효 영업일 설정 이름. 없으면 `""` |
| `holidayCountryCode` | 기준 국가. 없으면 `""` |
| `holidaySource` | `HQ_LOCKED_REGIONAL` 총본사 지정·잠금 본사 프로필 / `MASTER_DIST_OWN` 총판 자체 설정 / `INHERITED_REGIONAL` 상위 본사 상속 / `NONE` 설정 없음 |
| `holidayManagedByHeadquartersYn` | 상위 본사가 총본사 지정 상태면 `Y`, 아니면 `N` |

`HQ_DEFAULT`는 예약값입니다. ICOPAY 정산 계산은 총본사 기본 프로필로 대체하지 않으므로 현재 반환하지 않습니다.
총판이 없는 가맹은 상위 본사 프로필명이 표시될 수 있지만, ICOPAY 정산 계산과 같이 비영업일은 비어 있습니다.

```json
{ "ok": true, "exportedAt": "2026-12-28T08:00:00Z", "cursor": null, "items": [
  { "merchantCode": "6000000071", "merchantName": "Sample", "masterDistCode": "3000000001",
    "calcCycle": "W7", "holidayProfileName": "태국 영업일", "holidayCountryCode": "TH",
    "holidaySource": "HQ_LOCKED_REGIONAL", "holidayManagedByHeadquartersYn": "Y" } ] }
```

## 2. `GET /merchant-non-business-dates?from=YYYY-MM-DD&to=YYYY-MM-DD&merchantCode=&masterDistCode=`

- `from`, `to` 필수(양끝 포함). 형식이 틀리거나 `to < from`이면 `400 { "ok": false, "error": "invalid_date_range" }`.
- `merchantCode`, `masterDistCode`는 선택. 둘 다 생략하면 전 가맹.
- `dates`는 공휴일·추가휴일만 오름차순으로 담습니다. 주말(토·일)은 ON에서 별도로 제외합니다.
- W+N 계산에 쓰려면 `to`를 결제일보다 충분히 뒤(예: +90일)로 잡습니다.

```json
{ "ok": true, "exportedAt": "2026-12-28T08:00:00Z", "cursor": null, "items": [
  { "merchantCode": "6000000071", "masterDistCode": "3000000001", "dates": ["2026-12-31", "2027-01-01"] } ] }
```

## 3. `GET /business-day-profiles`

본사 영업일 프로필 참조 목록(본사정책 → 정산·영업일 → 영업일).

```json
{ "ok": true, "exportedAt": "2026-12-28T08:00:00Z", "cursor": null, "items": [
  { "id": "6f1c…", "name": "태국 영업일", "countryCode": "TH", "hqDefaultYn": "Y" } ] }
```
