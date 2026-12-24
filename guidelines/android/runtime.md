# Android runtime and data

Default to a ViewModel for screen-level business and lifecycle decisions. The route collects state
with lifecycle awareness, owns platform launchers and forwards interactions. Keep long-lived
sessions independent of screen visibility. Never restore a permission grant or active hardware
session from a saved preference. Recheck live capabilities after resume. A dismissed prompt is
insufficient evidence of permanent denial. Reconcile request history with current grants after
a settings change. After a grant and later revocation, old denials alone cannot establish which
recovery action is available.

## Startup and platform callbacks

When launch depends on prerequisites, give readiness, retry and pending requests a clear owner.
The entry UI renders loading, recovery or the ready host. Keep dependency assembly and ongoing
work with their existing owners. Define product precedence among restoration, external requests
and the default destination. Acknowledge the matching request after handoff. If acknowledgment
can lag, retain the delivered request ID with the navigation session through host recreation.
An old receipt must leave a newer request intact. Once ready, keep
the restored stack mounted through ordinary updates. A direct launch needs no extra layer.

Forward lifecycle signals from platform entry points. Extract recurring resource policy when
cleanup depends on a configuration change or another owner taking over. Keep permission lists
and launch helpers together by capability when they obscure the route. Sample platform facts
at result callbacks and on return, even if the rendered state compares equal. Recomposition
alone cannot tell you whether a permission or capability changed.
Make required and optional access clear. Recheck the grant when performing the protected operation.

## Time on Android

Apply [Kotlin time guidance](../kotlin/time.md) to select the clock. For an interval that includes
deep sleep, use an elapsed realtime source such as `SystemClock.elapsedRealtime()`. Use uptime when
the interval should stop during deep sleep. Both are relative to the current boot.

Keep timestamp and duration values until display. Format them using the relevant locale and zone.
For a time of day that follows the device clock preference, Android's `DateFormat.getTimeFormat`
uses the context's locale and the user's 12/24-hour preference. Apply the display zone required by
the feature. When a display follows settings, recompute it after the relevant locale, zone or
clock preference changes, including when the underlying data is unchanged.

See [Android clocks](https://developer.android.com/reference/android/os/SystemClock) and
[Android date and time formatting](https://developer.android.com/reference/android/text/format/DateFormat).

## Navigation and recovery

Validate external links and use minimal typed keys. Keep these responsibilities distinct even
when a small app implements them in one file.

- The host renders destinations and handles stack operations. The shell coordinates shared UI,
  tabs and overlays using narrow feature state or actions. Avoid forwarding services through
  navigation or copying a feature's current mode into the shell.
- Bind a key or its values once at entry through owner parameters or a populated saved state
  handle. Adapt the representation without deciding what the values mean. Preserve serialized
  identities across moves. The feature owner interprets mode, loads data and decides eligibility.
- A visible feature may consume Back or a tab action before the host handles it. Keep the handler
  current while the entry key stays fixed and withdraw it when the feature becomes inactive.

For a concrete example of argument binding, mapped actions or Back interception, consult the
[worked entry example](../references/entry.md) when needed. Test two entries with different
arguments,
updates under the same key, owner identity across recreation and cleanup after pop. Verify Back,
deep links and process restoration separately. Evaluate Navigation 3 for new Compose work.
Preserve a functioning existing stack.

## Storage and connectivity

Use one appropriate DataStore owner per file for small settings. Prefer Room for relational history
and partial updates. Serialize conflicting writes and distinguish transient failure, corruption and
empty data. Preserve recoverable input. Test migration from actual previous formats, failed writes,
retries, startup edits and reopening. Persist critical history incrementally. Define retention,
deletion and backup or transfer eligibility per data class.

Keep credentials and payloads out of logs. Minimize permissions, validate untrusted inputs and use
secure transport. Set network timeouts and bound retries. Retry non-idempotent work only with an
explicit deduplication strategy. Define freshness and offline policy per product. Document
unresolved release constraints on real target devices.
