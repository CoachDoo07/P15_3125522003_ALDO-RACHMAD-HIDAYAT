@echo off
setlocal
echo ========================================================
echo   SiKos - Sistem Informasi Kos (Swing Desktop GUI)
echo   Aldo Rachmad Hidayat ^| NRP 3125522003 ^| PENS PSDKU
echo ========================================================
echo.
cd /d "%~dp0"
if not exist "bin" mkdir bin
echo Mengkompilasi berkas sumber Java ke bin/...
javac -encoding UTF-8 -d bin src\*.java
if %errorlevel% neq 0 (
    echo [ERROR] Kompilasi gagal!
    pause
    exit /b %errorlevel%
)
echo Kompilasi berhasil!
echo Menjalankan aplikasi SiKos Desktop GUI...
start "" javaw -cp bin Main
echo Aplikasi berhasil diluncurkan ke desktop.
