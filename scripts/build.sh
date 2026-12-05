#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

if command -v javac >/dev/null 2>&1; then
    compiler=(javac --release 21)
else
    compiler=(java -m jdk.compiler/com.sun.tools.javac.Main -source 21 -target 21)
fi
mkdir -p out/main
"${compiler[@]}" -encoding UTF-8 -Xlint:all -d out/main @<(find src/main/java -name '*.java' | sort)
