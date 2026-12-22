# Ops Export API — ON(on.icopay.net) 연동

ICOPAY가 ON 본사정산에 **읽기 전용**으로 제공하는 pull API.

## Base URL

| 환경 | Base |
|------|------|
| DV (개발) | `https://api-dev.icopay.co.kr` |
| ICOPAY (라이브) | `https://api.icopay.co.kr` |

라이브·DV 토큰은 서버 `pg-app.env` 의 `OPS_SYNC_TOKEN` (채팅·배포 시 발급값 사용).

Prefix: `/api/ops/export/v1`

## 인증

```
Authorization: Bearer <OPS_SYNC_TOKEN>
```

- ICOPAY 설정: `app.ops.syncToken` ← 환경변수 `OPS_SYNC_TOKEN`
- 서버: `/home/ftpuser/pg-app/pg-app.env` 에 `OPS_SYNC_TOKEN=...` (systemd `EnvironmentFile`)
- ON `.env`: `ICOPAY_OPS_API_BASE`, `ICOPAY_OPS_SYNC_TOKEN`
- 토큰이 비어 있으면 모든 Export 엔드포인트는 **401**

## 엔드포인트

| Method | Path | 설명 |
|--------|------|------|
| GET | `/health` | 연동 헬스 |
| GET | `/psps` | 활성 결제사(벤더 패밀리) |
| GET | `/orgs?updatedSince=` | 조직 스냅샷 |
| GET | `/users?updatedSince=` | 사용자(비밀번호 제외) |
| GET | `/transactions/daily?from=&to=&psp=&currency=` | 일별 집계 |
| GET | `/fee-schedules?psp=&asOf=` | 수수료율표 스냅샷 (`kind=psp_cost` 근원원가 + `kind=sell` 판매수수료). 퍼센트는 % 단위 |

공통 응답: `{ ok, exportedAt, cursor, items }`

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
```

## 제약

- 읽기 전용. ON → ICOPAY DB 직접 접속 없음
- `/api/hq/*` 세션 API를 ON이 호출하지 않음
- NOTI 경로·코드와 무관
- 비밀번호·해시·API 시크릿 응답 금지

계약 참고: OPS 레포 `docs/08-icopay-ops-api-contract.md`, `docs/09-pg-ops-export-additive.md`
