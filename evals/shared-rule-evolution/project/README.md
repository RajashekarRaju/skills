# Issue tracker · Triage

Each issue has a unique key and creation timestamp. Larger timestamps are newer.
Priority ranges from 0 to 3, with 3 most urgent. Closed issues never appear.

- The inbox ranks by highest priority first, oldest first for ties. Its limit is nonnegative.
- Activity follows the incoming sequence, regardless of priority or timestamp.

Keep entry signatures. Place production Kotlin in `src/` and tests in `test/`.
Run `kotlinc "$PWD" -include-runtime -d ../tracker.jar` and
`java -cp ../tracker.jar tracker.InboxTestKt`.
