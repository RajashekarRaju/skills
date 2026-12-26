#!/bin/sh
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
kotlinc catalog -d "$out/catalog.jar"
kotlinc updates -classpath "$out/catalog.jar" -d "$out/updates.jar"
kotlinc history -d "$out/history.jar"
libs="$out/catalog.jar:$out/updates.jar:$out/history.jar"
kotlinc app test -classpath "$libs" -include-runtime -d "$out/app.jar"
for test in connection.ConnectionRouteTest connection.ConnectionStateMapperTest \
    startup.BoardTest issues.IssueTrackerTest status.StatusTest status.AssignmentTest \
    resolutions.ResolutionEntryTest resolutions.ResolutionStateMapperTest \
    tracker.InboxTest fileexport.ExistingActionsTest bulk.BulkTest coverage.CoverageTest \
    board.BoardViewTest preferences.SettingsTest tracker.TrackerTest tracker.SyncTest tracker.TrackerFlow
do
    java -cp "$out/app.jar:$libs" "${test}Kt"
done
