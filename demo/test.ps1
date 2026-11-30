# Тесты логики без интерфейса: условия отбора и сбор сеансов с нескольких серверов.
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Set-Location $root

if (-not (Test-Path 'out\classes')) { & powershell -ExecutionPolicy Bypass -File build.ps1 }
& powershell -ExecutionPolicy Bypass -File demo/build.ps1

function Find-Jdk {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) { return $env:JAVA_HOME }
    $axiom = Get-ChildItem 'C:\Program Files\1C\1CE\components' -Directory -Filter 'axiom-jdk-full-*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($axiom) { return $axiom.FullName }
    throw 'JDK не найден. Укажите JAVA_HOME.'
}
$jdk = Find-Jdk
chcp 65001 > $null
$OutputEncoding = [Console]::OutputEncoding = [Text.Encoding]::UTF8
$env:APPDATA = Join-Path $root 'demo\profile'

$failed = 0
foreach ($test in @('demo.FilterTest', 'demo.ScanTest')) {
    & "$jdk\bin\java.exe" -cp 'out/classes;lib/*;demo/classes' $test
    if ($LASTEXITCODE -ne 0) { $failed++ }
}
if ($failed -gt 0) { Write-Host "Тестов с ошибками: $failed"; exit 1 }
Write-Host 'Все тесты прошли'