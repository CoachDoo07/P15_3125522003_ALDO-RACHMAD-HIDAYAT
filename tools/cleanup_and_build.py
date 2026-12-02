"""
tools/cleanup_and_build.py
Membersihkan root, mengkompilasi ke bin/, memaketkan SiKos.jar, dan menjalankan TestSiKos.
"""
import os, glob, subprocess, shutil

ROOT = r"D:\Pak Haidar\P15_3125522003_ALDO RACHMAD HIDAYAT"
SRC = os.path.join(ROOT, "src")
BIN = os.path.join(ROOT, "bin")
JAVAC = r"C:\Program Files\Java\jdk-25\bin\javac.exe"
JAVA = r"C:\Program Files\Java\jdk-25\bin\java.exe"
JAR = r"C:\Program Files\Java\jdk-25\bin\jar.exe"

# 1. Hapus .class di src/
class_files = glob.glob(os.path.join(SRC, "*.class"))
for cf in class_files:
    try:
        os.remove(cf)
        print("Removed class file:", cf)
    except Exception as e:
        print("Failed to remove", cf, e)

# 2. Hapus file-file sampah di root
for f in ["README.pdf", "README (1).pdf", "kamar.txt", "penyewa.txt"]:
    fp = os.path.join(ROOT, f)
    if os.path.exists(fp):
        try:
            os.remove(fp)
            print("Removed root file:", f)
        except Exception as e:
            print("Failed to remove root file:", f, e)

# 3. Kompilasi ke bin/
os.makedirs(BIN, exist_ok=True)
java_files = glob.glob(os.path.join(SRC, "*.java"))
print(f"Mengkompilasi {len(java_files)} berkas .java ke bin/...")
res_compile = subprocess.run([JAVAC, "-encoding", "UTF-8", "-d", BIN] + java_files, capture_output=True, text=True)
if res_compile.returncode != 0:
    print("COMPILE ERROR:\n", res_compile.stderr)
    exit(1)
print("Kompilasi sukses!")

# 4. Buat SiKos.jar
manifest_path = os.path.join(BIN, "manifest.txt")
with open(manifest_path, "w", encoding="ascii") as mf:
    mf.write("Main-Class: Main\n\n")

jar_target = os.path.join(ROOT, "SiKos.jar")
res_jar = subprocess.run([JAR, "cfm", jar_target, "manifest.txt"] + [f for f in os.listdir(BIN) if f.endswith(".class")], cwd=BIN, capture_output=True, text=True)
if os.path.exists(manifest_path):
    os.remove(manifest_path)
print("SiKos.jar dibuat:", os.path.exists(jar_target), "Ukuran:", os.path.getsize(jar_target), "bytes")

# 5. Jalankan TestSiKos
print("\nMenjalankan TestSiKos (27 skenario)...")
res_test = subprocess.run([JAVA, "-cp", BIN, "TestSiKos"], cwd=ROOT, capture_output=True, text=True)
print(res_test.stdout)
if res_test.returncode != 0:
    print("TEST ERROR:\n", res_test.stderr)
    exit(1)
print("\nSemua pengujian lolos!")
