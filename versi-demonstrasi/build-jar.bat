@echo off
setlocal
echo ========================================================
echo   Build SiKos.jar Executable
echo   Aldo Rachmad Hidayat ^| NRP 3125522003 ^| PENS PSDKU
echo ========================================================
echo.
cd /d "%~dp0"
if not exist "bin" mkdir bin
echo 1. Mengkompilasi seluruh berkas Java ke bin/...
javac -encoding UTF-8 -d bin src\*.java
if %errorlevel% neq 0 (
    echo [ERROR] Kompilasi gagal!
    pause
    exit /b %errorlevel%
)

echo 2. Membuat file Manifest...
echo Main-Class: Main> bin\manifest.txt
echo.>> bin\manifest.txt

echo 3. Memaketkan kelas ke SiKos.jar...
cd bin
jar cfm ..\SiKos.jar manifest.txt *.class
if exist "manifest.txt" del manifest.txt
cd ..

if exist "SiKos.jar" (
    echo.
    echo [SUKSES] Berkas SiKos.jar berhasil dibuat di direktori utama!
    echo Anda dapat membukanya dengan klik dua kali atau perintah:
    echo   java -jar SiKos.jar
) else (
    echo [ERROR] Gagal membuat SiKos.jar!
)
