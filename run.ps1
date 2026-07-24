$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$sources = Get-ChildItem -Recurse -Filter *.java -Path "src" | ForEach-Object { $_.FullName }
if (-not (Test-Path "out")) {
    New-Item -ItemType Directory -Path "out" | Out-Null
}

Write-Output "컴파일 중..."
javac -encoding UTF-8 -d out $sources
if ($LASTEXITCODE -ne 0) {
    Write-Output "컴파일 실패"
    exit 1
}

Write-Output "실행 중..."
java -cp out -Dfile.encoding=UTF-8 com.kanjistudy.Main
