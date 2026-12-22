#!/usr/bin/env bash
# Build and run without Maven (requires JDK 17+).
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -d out $(find src/main -name '*.java')
cp -r src/main/resources/* out/
java -cp out com.university.registration.Main
