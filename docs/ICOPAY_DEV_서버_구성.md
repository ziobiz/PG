# ICOPAY 개발 서버 (InterServer)

## 주소
| 용도 | URL / IP |
|---|---|
| 사이트 | https://dev.icopay.co.kr |
| API | https://api-dev.icopay.co.kr |
| VPS | 162.35.57.221 |

## 배포
```powershell
cd D:\Delopment\PG
.\scripts\deploy\Deploy-Dev.ps1
```
자격증명: `%USERPROFILE%\.pg-deploy\credentials-dev.env` (Git 금지)

라이브는 기존대로 `Deploy-Prod.ps1` + `credentials.env` 만.

## 서버 경로
- 앱: `/home/ftpuser/pg-app`
- JAR: `.../build/libs/pg-app-0.0.1-SNAPSHOT.jar`
- 로그: `/home/ftpuser/pg-app/pg-app.log`
- 재시작: `systemctl restart pg-app` 또는 `./restart-pg-app.sh`

## 환경
- `ICOPAY_PUBLIC_SITE_URL=https://dev.icopay.co.kr`
- `APP_PUBLIC_BASE_URL=https://api-dev.icopay.co.kr`
- NOTI 개발 허용: `PG_NOTIFY_ALLOWED_CIDRS`에 `162.35.57.220`
- 자동정산 배치: DEV에서는 `APP_SETTLEMENT_AUTO_RUN=false`
