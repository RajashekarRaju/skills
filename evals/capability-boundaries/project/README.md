# Issue tracker · Build coverage

The dashboard shows test coverage for the project linked to an issue. The history library
reads recent CI builds through a cursor, newest first. Each build reports an integer percentage
from 0 to 100 or a missing value. Leave a refused cursor alone. Release an acquired cursor
exactly once, even on missing data. FakeHistory models one session per instance.

Preserve both modules, the cursor protocol, fake and existing entry signatures. Extend the
library and dashboard as needed. Run `sh check.sh` from the project root.
