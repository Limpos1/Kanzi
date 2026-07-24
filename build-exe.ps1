$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

if ($env:JAVA_HOME) {
    $javaBin = Join-Path $env:JAVA_HOME "bin"
} else {
    $javaBin = "C:\Program Files\Java\jdk-21.0.10\bin"
}
$javac = Join-Path $javaBin "javac.exe"
$jar = Join-Path $javaBin "jar.exe"
$jpackage = Join-Path $javaBin "jpackage.exe"

foreach ($tool in @($javac, $jar, $jpackage)) {
    if (-not (Test-Path $tool)) {
        Write-Output "찾을 수 없음: $tool  (JAVA_HOME을 JDK 설치 경로로 설정해주세요)"
        exit 1
    }
}

Write-Output "1/4 이전 빌드 정리 중..."
Remove-Item -Recurse -Force out, build, dist -ErrorAction SilentlyContinue

Write-Output "2/4 컴파일 중..."
New-Item -ItemType Directory -Path out | Out-Null
$sources = Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 -d out $sources
if ($LASTEXITCODE -ne 0) { Write-Output "컴파일 실패"; exit 1 }

Write-Output "3/4 jar 생성 중..."
New-Item -ItemType Directory -Path build | Out-Null
& $jar --create --file build\kanji-study.jar --main-class com.kanjistudy.Main -C out .
if ($LASTEXITCODE -ne 0) { Write-Output "jar 생성 실패"; exit 1 }

Write-Output "4/4 exe 패키징 중 (jpackage)..."
& $jpackage `
    --type app-image `
    --name "KanjiStudy" `
    --input build `
    --main-jar kanji-study.jar `
    --main-class com.kanjistudy.Main `
    --dest dist `
    --app-version 1.0 `
    --vendor "KanjiStudy" `
    --description "Japanese Kanji Study Program"
if ($LASTEXITCODE -ne 0) { Write-Output "exe 패키징 실패"; exit 1 }

Write-Output ""
Write-Output "완료! 실행 파일: $root\dist\KanjiStudy\KanjiStudy.exe"
