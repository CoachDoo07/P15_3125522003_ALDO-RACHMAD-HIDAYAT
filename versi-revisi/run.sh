#!/bin/bash
cd "$(dirname "$0")"
mkdir -p bin
echo "Mengkompilasi seluruh berkas Java ke bin/..."
javac -encoding UTF-8 -d bin src/*.java
if [ $? -eq 0 ]; then
    echo "Kompilasi sukses! Meluncurkan aplikasi..."
    java -cp bin Main &
else
    echo "[ERROR] Kompilasi gagal!"
    exit 1
fi
