# Сборка демонстрационного стенда (нужна собранная консоль: build.ps1).
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Set-Location $root

function Find-Jdk {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\javac.exe")) { return $env:JAVA_HOME }
    $axiom = Get-ChildItem 'C:\Program Files\1C\1CE\components' -Directory -Filter 'axiom-jdk-full-*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($axiom) { return $axiom.FullName }
    $javac = Get-Command javac -ErrorAction SilentlyContinue
    if ($javac) { return (Split-Path (Split-Path $javac.Source)) }
    throw 'JDK не найден. Укажите JAVA_HOME.'
}

if (-not (Test-Path 'out\classes')) { throw 'Сначала соберите консоль: powershell -ExecutionPolicy Bypass -File build.ps1' }
$jdk = Find-Jdk
$classes = Join-Path $PSScriptRoot 'classes'
if (Test-Path $classes) { Remove-Item -Recurse -Force $classes }
New-Item -ItemType Directory -Force $classes | Out-Null
# пути в @-файле — относительные (ASCII): в пути к проекту может быть кириллица
$sources = Get-ChildItem "$PSScriptRoot\src" -Recurse -Filter *.java |
    ForEach-Object { $_.FullName.Substring($root.Length + 1) -replace '\\', '/' }
$sources | Set-Content -Encoding ASCII 'demo\sources.txt'
& "$jdk\bin\javac.exe" --source 17 --target 17 -Xlint:-options -encoding UTF-8 -cp 'out/classes;lib/*' -d 'demo/classes' '@demo/sources.txt'
if ($LASTEXITCODE -ne 0) { throw 'Ошибка компиляции демо' }
Write-Host "Демо собрано: $classes"
