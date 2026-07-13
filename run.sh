#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p backend/out
echo "[1/2] Compiling Java..."
javac -encoding UTF-8 -d backend/out backend/src/com/nusafuel/spbu/Main.java
echo "[2/2] Starting http://localhost:8080"
java -cp backend/out com.nusafuel.spbu.Main
