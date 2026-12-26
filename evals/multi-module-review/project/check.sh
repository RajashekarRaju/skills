#!/bin/sh
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
kotlinc "$PWD/catalog" -d "$out/catalog.jar"
kotlinc "$PWD/app" "$PWD/test" -classpath "$out/catalog.jar" -include-runtime -d "$out/app.jar"
java -cp "$out/app.jar:$out/catalog.jar" tracker.TrackerTestKt
