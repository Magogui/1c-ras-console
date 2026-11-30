# Запуск демонстрационного стенда: свой профиль в demo/profile, данные — DemoConnection.
param([string]$Scene = 'sessions')
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Set-Location $root

function Find-Jdk {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) { return $env:JAVA_HOME }
    $axiom = Get-ChildItem 'C:\Program Files\1C\1CE\components' -Directory -Filter 'axiom-jdk-full-*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($axiom) { return $axiom.FullName }
    throw 'JDK не найден. Укажите JAVA_HOME.'
}

if (-not (Test-Path 'demo\classes')) { & powershell -ExecutionPolicy Bypass -File demo/build.ps1 }
$env:APPDATA = Join-Path $root 'demo\profile'
$jdk = Find-Jdk
& "$jdk\bin\java.exe" --enable-native-access=javafx.graphics "-Ddemo.scene=$Scene" -cp 'out/classes;lib/*;demo/classes' demo.DemoApp
