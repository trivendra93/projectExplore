import os
import shutil

base_dir = r"C:\Users\HP\OneDrive\Desktop\Spring\exploreeasy\backend\src\main\java"
target_dir = os.path.join(base_dir, "com", "exploreeasy")
os.makedirs(target_dir, exist_ok=True)

folders = ["config", "controller", "dto", "model", "repository", "security", "service"]
for folder in folders:
    src = os.path.join(base_dir, folder)
    dst = os.path.join(target_dir, folder)
    if os.path.exists(src):
        shutil.move(src, dst)

app_src = os.path.join(base_dir, "org", "example", "exploreeasy", "ExploreeasyApplication.java")
if os.path.exists(app_src):
    shutil.move(app_src, target_dir)

for root, _, files in os.walk(target_dir):
    for f in files:
        if f.endswith(".java"):
            path = os.path.join(root, f)
            with open(path, "r", encoding="utf-8") as file:
                content = file.read()
            
            content = content.replace("package org.example.exploreeasy;", "package com.exploreeasy;")
            
            for pkg in folders:
                content = content.replace(f"package {pkg};", f"package com.exploreeasy.{pkg};")
                content = content.replace(f"import {pkg}.", f"import com.exploreeasy.{pkg}.")
                
            with open(path, "w", encoding="utf-8") as file:
                file.write(content)

print("Refactoring complete.")
