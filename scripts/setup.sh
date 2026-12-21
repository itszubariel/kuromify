#!/bin/bash
set -e
cd "$(dirname "$0")/.."
python3 -m venv .venv
.venv/bin/pip install -q -r requirements.txt
mkdir -p tools
[ -f tools/ecj.jar ] || curl -sL -o tools/ecj.jar https://repo1.maven.org/maven2/org/eclipse/jdt/ecj/3.47.0/ecj-3.47.0.jar
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=kuromi" >/dev/null
