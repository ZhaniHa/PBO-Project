@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"
if not exist out\classes mkdir out\classes
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!">> sources.txt
)
for /r test %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!">> sources.txt
)
javac -encoding UTF-8 -cp "lib\*" -d out\classes @sources.txt
if errorlevel 1 (
    del sources.txt
    echo [ERROR] Kompilasi gagal.
    exit /b 1
)
del sources.txt
echo [OK] Kompilasi berhasil ke out\classes
