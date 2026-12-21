#Requires -Version 5.1
<#
.SYNOPSIS
  ICOPAY 개발 서버(InterServer) 배포 — credentials-dev.env 사용.
  라이브 Deploy-Prod.ps1 과 분리. 「라이브로 배포」는 Deploy-Prod.ps1 만.
  credentials.env(라이브)를 덮어쓰지 않음.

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
if ([string]::IsNullOrWhiteSpace($ScriptDir)) {
    $ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
}
$RepoRoot = [System.IO.Path]::GetFullPath((Join-Path $ScriptDir "..\.."))

$DevCred = Join-Path $env:USERPROFILE ".pg-deploy\credentials-dev.env"
if (-not (Test-Path $DevCred)) {
    throw "자격증명 없음: $DevCred`n→ ICOPAY 개발 서버 SSH 정보를 채우세요."
}

# 해시테이블 스플래트 필수 — 배열 @("-SkipBuild") 는 positional 이라 SqlFiles 로 잘못 바인딩됨
$prodParams = @{
    SkipBuild         = [bool]$SkipBuild
    SkipUpload        = [bool]$SkipUpload
    SkipRestart       = [bool]$SkipRestart
    WhatIf            = [bool]$WhatIf
    CredentialsPath   = $DevCred
}
if ($SqlFiles -and $SqlFiles.Count -gt 0) {
    $prodParams.SqlFiles = $SqlFiles
}
if ($SiteFiles -and $SiteFiles.Count -gt 0) {
    $prodParams.SiteFiles = $SiteFiles
}
Write-Host "=== PG 개발 서버 배포 (credentials-dev.env) ===" -ForegroundColor Cyan
& (Join-Path $ScriptDir "Deploy-Prod.ps1") @prodParams
if ($LASTEXITCODE -ne 0) { throw "Deploy-Dev 실패 exit=$LASTEXITCODE" }

# DEV 공개 URL·NOTI IP 재적용 (RepoRoot는 Deploy-Prod 호출 전에 고정 — 자식 스코프가 $RepoRoot를 비워도 안전)
$fin = Join-Path $RepoRoot "tmp\icopay-dev-finalize.sh"
if (Test-Path -LiteralPath $fin) {
    $key = "$env:USERPROFILE\.ssh\id_ed25519"
    & scp -i $key -o BatchMode=yes $fin "root@162.35.57.221:/tmp/icopay-dev-finalize.sh" | Out-Null
    & ssh -i $key -o BatchMode=yes root@162.35.57.221 "bash /tmp/icopay-dev-finalize.sh >/tmp/icopay-dev-finalize.log 2>&1; touch /home/ftpuser/pg-app/pg-app.log; systemctl restart pg-app.service; sleep 3; systemctl is-active pg-app"
}
Write-Host "확인: https://dev.icopay.co.kr/  ·  https://api-dev.icopay.co.kr/"
