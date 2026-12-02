"""
tools/sync_versions.py
Menyinkronkan versi-demonstrasi/ dan versi-revisi/ agar menjadi salinan mandiri lengkap 100%.
"""
import os, shutil, glob, subprocess

ROOT = r"D:\Pak Haidar\P15_3125522003_ALDO RACHMAD HIDAYAT"
JAVA = r"C:\Program Files\Java\jdk-25\bin\java.exe"

targets = [
    os.path.join(ROOT, "versi-demonstrasi"),
    os.path.join(ROOT, "versi-revisi")
]

# Items to copy to each version
items_to_copy = [
    "src",
    "bin",
    "data",
    "data-contoh",
    "docs",
    "uml",
    "run.bat",
    "run.sh",
    "build-jar.bat",
    "build-jar.sh",
    "SiKos.jar",
    "presentasi.pptx",
    "README.md",
    "catatan-perbaikan.md",
    "refleksi-individu.md",
]

for t in targets:
    print("Syncing target:", t)
    os.makedirs(t, exist_ok=True)
    
    # Copy all items
    for item in items_to_copy:
        src_path = os.path.join(ROOT, item)
        dst_path = os.path.join(t, item)
        if os.path.isdir(src_path):
            if os.path.exists(dst_path):
                shutil.rmtree(dst_path)
            shutil.copytree(src_path, dst_path)
            print(f"  Copied dir {item} -> {dst_path}")
        elif os.path.isfile(src_path):
            shutil.copy2(src_path, dst_path)
            print(f"  Copied file {item} -> {dst_path}")

    # Remove any stray .class in target/src
    for cf in glob.glob(os.path.join(t, "src", "*.class")):
        os.remove(cf)

    # Remove stray pdf or root txt in target
    for f in ["README.pdf", "README (1).pdf", "kamar.txt", "penyewa.txt"]:
        fp = os.path.join(t, f)
        if os.path.exists(fp):
            os.remove(fp)

    # Copy the perfect UML PDF into target
    uml_pdf_src = r"C:\Users\HYPE AMD\.gemini\antigravity\brain\9cc60da0-6f1b-456a-8935-483199556214\UML-SiKos-P15.pdf"
    if os.path.exists(uml_pdf_src):
        shutil.copy2(uml_pdf_src, os.path.join(t, "UML-SiKos-P15.pdf"))
        print(f"  Copied UML-SiKos-P15.pdf -> {t}")

    # Test running TestSiKos inside target
    print(f"  Testing TestSiKos in {t}...")
    res = subprocess.run([JAVA, "-cp", "bin", "TestSiKos"], cwd=t, capture_output=True, text=True)
    if "27 / 27 SKENARIO BERHASIL LULUS 100%" in res.stdout:
        print(f"  [PASS] 27/27 tests passed inside {os.path.basename(t)}!")
    else:
        print(f"  [FAIL] inside {os.path.basename(t)}:\n", res.stdout, res.stderr)

print("\nSinkronisasi versi-demonstrasi dan versi-revisi selesai 100%!")
