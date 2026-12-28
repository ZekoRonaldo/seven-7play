import subprocess
import os

files = subprocess.run(["git", "ls-files"], capture_output=True, text=True).stdout.split("\n")
bad = []
for f in files:
    if not f or not os.path.isfile(f):
        continue
    blob = subprocess.run(["git", "cat-file", "-p", "HEAD:" + f], capture_output=True).stdout
    disk = open(f, "rb").read()
    if blob != disk:
        bad.append((f, len(blob), len(disk), blob[:8]))
print("mismatched files:", len(bad))
for b in bad:
    print("  ", b)
