#!/bin/sh
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
kotlinc "$PWD/history" -d "$out/history.jar"
kotlinc "$PWD/dashboard" "$PWD/test" -classpath "$out/history.jar" -include-runtime -d "$out/dashboard.jar"
java -cp "$out/dashboard.jar:$out/history.jar" coverage.CoverageTestKt
