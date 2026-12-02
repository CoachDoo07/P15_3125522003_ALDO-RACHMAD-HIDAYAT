#!/bin/bash
cd "$(dirname "$0")"
mkdir -p bin
echo "1. Mengkompilasi seluruh berkas Java ke bin/..."
javac -encoding UTF-8 -d bin src/*.java
if [ $? -ne 0 ]; then
    echo "[ERROR] Kompilasi gagal!"
    exit 1
fi

echo "2. Membuat file Manifest..."
echo "Main-Class: Main" > bin/manifest.txt

echo "3. Memaketkan kelas ke SiKos.jar..."
cd bin
jar cfm ../SiKos.jar manifest.txt *.class
rm -f manifest.txt
cd ..

if [ -f "SiKos.jar" ]; then
    echo "[SUKSES] Berkas SiKos.jar berhasil dibuat!"
else
    echo "[ERROR] Gagal membuat SiKos.jar!"
    exit 1
fi
