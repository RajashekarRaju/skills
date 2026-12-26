# Issue tracker · Board views

A new board view shows 20 issues per page. People can save a different page size
from 1 through 100. When reopening a saved view or opening a teammate's shared view,
use the new view settings for missing or invalid fields. Keep valid choices, including
ones equal to a previous default.

Saved settings are strings. Older clients stored "0" for the large layout of 50 issues.
Shared views use numeric sizes and have never supported that shortcut. The print preview
fits 20 issues on a sheet regardless of the on-screen layout.

Keep the public entry points. Put production Kotlin in `src/` and checks in `test/`.
Run `kotlinc src test -include-runtime -d ../views.jar` and
`java -cp ../views.jar board.BoardViewTestKt`.
