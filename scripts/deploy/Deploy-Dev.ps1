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

function Invoke-IcopayDevFinalize {
    param([string]$RepoRootPath)
    $finLocal = Join-Path $RepoRootPath "tmp\icopay-dev-finalize.sh"
    if (-not (Test-Path -LiteralPath $finLocal)) {
        Write-Host "DEV finalize 스크립트 없음 — 건너뜀 ($finLocal)"
        return
    }
    $key = "$env:USERPROFILE\.ssh\id_ed25519"
    if (-not (Test-Path -LiteralPath $key)) {
        Write-Host "DEV finalize: SSH 키 없음 — 건너뜀"
        return
    }
    Write-Host "=== DEV finalize (env·nginx·restart 스크립트, 재시작 없음) ===" -ForegroundColor DarkCyan
    & scp -i $key -o BatchMode=yes $finLocal "root@162.35.57.221:/tmp/icopay-dev-finalize.sh" | Out-Null
  # ★ 배포 후 systemctl restart 금지 — Deploy-Prod 재시작 직후 한 번 더 죽이면 ~80초 502 가 반복됨( sleep 3 만 대기하던 버그)
    & ssh -i $key -o BatchMode=yes root@162.35.57.221 "bash /tmp/icopay-dev-finalize.sh >/tmp/icopay-dev-finalize.log 2>&1; tail -n 3 /tmp/icopay-dev-finalize.log"
    if ($LASTEXITCODE -ne 0) {
        throw "DEV finalize 실패 (exit $LASTEXITCODE). /tmp/icopay-dev-finalize.log 확인"
    }
}

Write-Host "=== PG 개발 서버 배포 (credentials-dev.env) ===" -ForegroundColor Cyan
# JAR 재시작 전에 DEV env·nginx·restart-pg-app.sh 동기화 (재시작은 Deploy-Prod [4/4] 한 번만)
Invoke-IcopayDevFinalize -RepoRootPath $RepoRoot

& (Join-Path $ScriptDir "Deploy-Prod.ps1") @prodParams
if ($LASTEXITCODE -ne 0) { throw "Deploy-Dev 실패 exit=$LASTEXITCODE" }

Write-Host "확인: https://dev.icopay.co.kr/  ·  https://api-dev.icopay.co.kr/"
