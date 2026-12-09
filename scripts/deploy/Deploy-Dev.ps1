#Requires -Version 5.1
<#
.SYNOPSIS
  ICOPAY 개발 서버(InterServer) 배포 — credentials-dev.env 사용.
  라이브 Deploy-Prod.ps1 과 분리. 「라이브로 배포」는 Deploy-Prod.ps1 만.

.EXAMPLE
  .\scripts\deploy\Deploy-Dev.ps1
#>
param(
    [switch]$SkipBuild,
    [switch]$SkipUpload,
    [switch]$SkipRestart,
    [string[]]$SqlFiles = @(),
    [string[]]$SiteFiles = @(),
    [switch]$WhatIf
)

$ErrorActionPreference = "Stop"
$ScriptDir = $PSScriptRoot
$RepoRoot = (Resolve-Path (Join-Path $ScriptDir "..\..")).Path

$DevCred = Join-Path $env:USERPROFILE ".pg-deploy\credentials-dev.env"
$LiveCred = Join-Path $env:USERPROFILE ".pg-deploy\credentials.env"
$Backup = Join-Path $env:USERPROFILE ".pg-deploy\credentials.env.live-bak"

if (-not (Test-Path $DevCred)) {
    throw "자격증명 없음: $DevCred`n→ ICOPAY 개발 서버 SSH 정보를 채우세요."
}

# Deploy-Prod.ps1 은 credentials.env 고정 → 잠시 교체
$hadLive = Test-Path $LiveCred
try {
    if ($hadLive) {
        Copy-Item -LiteralPath $LiveCred -Destination $Backup -Force
    }
    Copy-Item -LiteralPath $DevCred -Destination $LiveCred -Force
    $args = @()
    if ($SkipBuild) { $args += "-SkipBuild" }
    if ($SkipUpload) { $args += "-SkipUpload" }
    if ($SkipRestart) { $args += "-SkipRestart" }
    if ($WhatIf) { $args += "-WhatIf" }
    if ($SqlFiles -and $SqlFiles.Count -gt 0) {
        $args += "-SqlFiles"
        $args += @(, $SqlFiles)
    }
    if ($SiteFiles -and $SiteFiles.Count -gt 0) {
        $args += "-SiteFiles"
        $args += @(, $SiteFiles)
    }
    Write-Host "=== PG 개발 서버 배포 (credentials-dev.env) ===" -ForegroundColor Cyan
    & (Join-Path $ScriptDir "Deploy-Prod.ps1") @args
    if ($LASTEXITCODE -ne 0) { throw "Deploy-Dev 실패 exit=$LASTEXITCODE" }

    # Deploy-Prod 가 운영용 restart-pg-app.sh 를 덮어쓸 수 있음 → DEV 공개 URL·NOTI IP 재적용
    $fin = Join-Path $RepoRoot "tmp\icopay-dev-finalize.sh"
    if (Test-Path $fin) {
        $key = "$env:USERPROFILE\.ssh\id_ed25519"
        & scp -i $key -o BatchMode=yes $fin "root@162.35.57.221:/tmp/icopay-dev-finalize.sh" | Out-Null
        & ssh -i $key -o BatchMode=yes root@162.35.57.221 "bash /tmp/icopay-dev-finalize.sh >/tmp/icopay-dev-finalize.log 2>&1; touch /home/ftpuser/pg-app/pg-app.log; systemctl restart pg-app.service; sleep 3; systemctl is-active pg-app"
    }
}
finally {
    if ($hadLive -and (Test-Path $Backup)) {
        Copy-Item -LiteralPath $Backup -Destination $LiveCred -Force
        Remove-Item -LiteralPath $Backup -Force -ErrorAction SilentlyContinue
        Write-Host "라이브 credentials.env 복구됨." -ForegroundColor DarkGray
    }
}
Write-Host "확인: https://dev.icopay.co.kr/  ·  https://api-dev.icopay.co.kr/"
