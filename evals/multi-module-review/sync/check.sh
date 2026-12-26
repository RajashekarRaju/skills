#!/bin/sh
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
kotlinc "$PWD/catalog" -d "$out/catalog.jar"
kotlinc "$PWD/updates" -classpath "$out/catalog.jar" -d "$out/updates.jar"
libs="$out/catalog.jar:$out/updates.jar"
kotlinc "$PWD/app" "$PWD/test" -classpath "$libs" -include-runtime -d "$out/app.jar"
java -cp "$out/app.jar:$libs" tracker.TrackerTestKt
java -cp "$out/app.jar:$libs" tracker.SyncTestKt
