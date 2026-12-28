# Ops Export API — ON(on.icopay.net) 연동

ICOPAY가 ON 본사정산에 **읽기 전용**으로 제공하는 pull API.

## Base URL

| 환경 | Base |
|------|------|
| DV (개발) | `https://api-dev.icopay.co.kr` |
| ICOPAY (라이브) | `https://api.icopay.co.kr` |

토큰은 **연동·배포 → 본사 발급 API** 에서 확인·발급·재발급합니다. 기존 서버 `pg-app.env` 의 `OPS_SYNC_TOKEN` 은 화면 기동 시 DB로 이관되며, 이후 검증은 DB 토큰을 우선합니다.

Prefix: `/api/ops/export/v1`

## 인증

```
Authorization: Bearer <OPS_SYNC_TOKEN>
```

- ICOPAY 관리: **연동·배포 → 본사 발급 API** (`tb_hq_issued_api`)
- 폴백: `app.ops.syncToken` ← 환경변수 `OPS_SYNC_TOKEN` (`/home/ftpuser/pg-app/pg-app.env`)
- ON `.env`: `ICOPAY_OPS_API_BASE`, `ICOPAY_OPS_SYNC_TOKEN`
- 토큰이 비어 있으면 모든 Export 엔드포인트는 **401**
- 재발급하면 이전 토큰은 즉시 무효. ON 동기화 화면도 갱신

## 엔드포인트

| Method | Path | 설명 |
|--------|------|------|
| GET | `/health` | 연동 헬스 |
| GET | `/psps` | 활성 결제사(벤더 패밀리) |
| GET | `/orgs?updatedSince=` | 조직 스냅샷 |
| GET | `/users?updatedSince=` | 사용자(비밀번호 제외) |
| GET | `/transactions/daily?from=&to=&psp=&currency=&customerNames=` | 일별 집계. 샌드박스 결제대행사 거래와 테스트 고객명 거래는 제외. `customerNames`는 쉼표 구분. 생략하면 TEST, SANDBOX, RICK JAMES. 빈 값이면 고객명 필터 없음. `pg_cd`가 비어 있어도 같은 벤더에서 샌드박스 대행사만 쓰는 Route면 샌드박스로 본다 |
| GET | `/transactions/payments?paymentDate=&psp=&remittanceCode=&merchantCode=&currency=&customerNames=&page=&size=` | **건별** 결제 내역. `paymentDate`(YYYY-MM-DD)·`psp` 필수. daily와 동일 제외 규칙. 응답에 `totalCount` + `items`. `page`는 0부터, 기본 `size=500`(최대 2000) |
| GET | `/transactions/excluded?from=&to=&customerNames=` | 샌드박스·테스트 고객명 거래. ON 예외 거래 등록용 |
| GET | `/fee-schedules?psp=&asOf=` | 수수료율표 스냅샷 (`kind=psp_cost` 근원원가 + `kind=sell` 판매수수료). 퍼센트는 % 단위 |
| GET | `/merchant-fees` | 가맹점별 적용 수수료 + 본사(sell) 템플릿 스냅샷 필드 `hqPolicyScope`·`hqPolicyName`·`hqPayRatePct`·`hqPerTxFee` (additive) |
| GET | `/hq-fee-policies` | 본사 가맹점수수료 정책 |
| GET | `/merchant-settlement-meta` | 가맹별 정산주기·영업일 프로필 |
| GET | `/merchant-non-business-dates?from=&to=&merchantCode=&masterDistCode=` | 기간별 가맹 비영업일 |
| GET | `/business-day-profiles` | 본사 영업일 프로필 참조 목록 |

공통 응답: `{ ok, exportedAt, cursor, items }` (`/transactions/payments` 는 `totalCount` 추가)

정산주기·영업일 상세: `docs/ops_export_settlement_meta_ON.md`

## curl 예 (DV)

```bash
export TOK='…'   # OPS_SYNC_TOKEN
export BASE='https://api-dev.icopay.co.kr'

curl -sS -H "Authorization: Bearer $TOK" "$BASE/api/ops/export/v1/health"
curl -sS -H "Authorization: Bearer $TOK" "$BASE/api/ops/export/v1/psps"
curl -sS -H "Authorization: Bearer $TOK" "$BASE/api/ops/export/v1/orgs"
curl -sS -H "Authorization: Bearer $TOK" "$BASE/api/ops/export/v1/users"
curl -sS -H "Authorization: Bearer $TOK" \
  "$BASE/api/ops/export/v1/transactions/daily?from=2026-12-01&to=2026-12-21"
curl -sS -H "Authorization: Bearer $TOK" \
  "$BASE/api/ops/export/v1/transactions/payments?paymentDate=2026-12-28&psp=KSNET&merchantCode=6000000071&size=100"
curl -sS -H "Authorization: Bearer $TOK" "$BASE/api/ops/export/v1/merchant-fees"
curl -sS -H "Authorization: Bearer $TOK" "$BASE/api/ops/export/v1/merchant-settlement-meta"
```

### `merchant-fees` item (additive HQ 템플릿)

| 필드 | 의미 |
|------|------|
| `payRatePct`, `perTxFee` | 수수료관리 **합계** 열(단계 배분 합산, `CommissionService.resolveCommissionPolicyForSettlement`과 동일) |
| `hqPolicyScope` | `regionalSettings.hqPolicyScope` (비면 `DEFAULT`). `followHq=N`이어도 항상 채움 |
| `hqPolicyName` | 본사 sell 템플릿 `policyName` (없으면 scope) |
| `hqPayRatePct`, `hqPerTxFee` | 수수료관리 **총본사** 열(배분 그리드 `hqRate`·`hqPerTxFee`) |

### `merchant-settlement-meta` item (additive VAT)

| 필드 | 의미 |
|------|------|
| `feeVatApplyYn` | 가맹 정산 VAT 적용 Y/N |
| `feeVatRatePct` | VAT 요율(%) |

## 제약

- 읽기 전용. ON → ICOPAY DB 직접 접속 없음
- `/api/hq/*` 세션 API를 ON이 호출하지 않음
- NOTI 경로·코드와 무관
- 비밀번호·해시·API 시크릿 응답 금지

계약 참고: OPS 레포 `docs/08-icopay-ops-api-contract.md`, `docs/09-pg-ops-export-additive.md`
