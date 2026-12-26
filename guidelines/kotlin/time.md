# Time and duration

Choose the time source from the behavior the feature promises.

- Use wall-clock instants for timestamps, such as when a session started. A user or network
  correction can move the clock forward or backward. Convert to local time for presentation
  using the zone required by the feature.
- Use a monotonic source for elapsed time, freshness and timeouts. Compare marks from the same
  source. Check whether the platform's source advances during device sleep when the interval must
  include it. Choose a recovery policy if an interval must survive device reboot.
- Keep durations as durations. Carry units at the boundary and define rounding where users see a
  value. A calendar rule such as tomorrow at 08:00 also needs a time zone and its transition rules.

Read the current time where the owning operation needs it. Pass a clock or time source into code
that needs repeated readings, or pass a sampled value to a pure decision. Use the Kotlin APIs and
platform adapters supported by the project. Share time formatting and conversion policy where
callers need consistent results. Keep decisions such as whether a timer pauses when the user
leaves with the feature or session owner.

For a recording, capture a wall-clock start for history and a monotonic mark for the running
timer. If the wall clock moves back one hour while the monotonic source advances five seconds,
the recorded start stays fixed and the duration increases by five seconds. Drive the two sources
independently in tests. Check meaningful boundaries such as 59 seconds becoming one minute and
any pause, sleep or recovery behavior the feature promises. Test date display with changed settings
when it follows the user, and exercise a zone transition when it affects calendar rules.

See [Kotlin time measurement](https://kotlinlang.org/docs/time-measurement.html).
