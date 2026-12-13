"""Reject machine-specific paths and recognizable credential material before distribution."""
import os
import sys
import zipfile

markers = ["/Users/", "/home/", "C:\\Users\\", "BEGIN PRIVATE KEY", "github_pat_", "ghp_", "AIzaSy", "ya29."]
home = os.path.expanduser("~").split("/")[-1]
if len(home) > 6:
    markers.append(home)
with zipfile.ZipFile(sys.argv[1]) as archive:
    for item in archive.infolist():
        if item.filename.endswith((".jks", ".p12", ".db", ".pem", ".keystore", ".env", ".log")):
            raise SystemExit("Unexpected private file in archive")
        data = archive.read(item)
        for marker in markers:
            if marker.encode() in data or marker.encode("utf-16le") in data:
                raise SystemExit("Review sensitive pattern in " + item.filename)
print("Checked archive paths and credential markers")
