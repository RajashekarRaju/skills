# Boundaries before layers

Before wiring a feature or moving a responsibility, trace one real interaction in both directions.
MUST identify who writes each mutable fact, who observes it and who ends the work. At each
boundary, name the smallest input or action the receiver needs. Decide what survives leaving
the screen, recreation and restart. Use this trace to choose owners before creating files.
Simulation belongs in tests and previews. Production MUST expose unsupported capability honestly.

For retained state, identify who creates it, how the same owner is recovered and what ends
its lifetime. Use the host's session or entry boundary. Keep incoming values read-only.
When each session handles a request independently, track the stable request ID in the
receiving session. A flag on the request leaks across consumers and disappears on copying.
A global cache keyed by a shared service conflates sessions. Weak references cannot define
when a session ends. If the required lifetime is missing, explain what can replay or be lost
and seek the smallest host change. Keep the unsupported guarantee explicit until agreed.

## When an operation can be refused or delayed

Distinguish what the caller requested, what the owner accepted or started and what it confirmed.
Derive progress from the owner's existing signals. If a command is ignored or rejected, preserve
the last confirmed result and show any available recovery. An accepted request can still fail.

Limit fallback values to the decisions they support. A temporary default can keep a feature
usable but cannot confirm or disprove a pending edit. On restoration, preserve the draft while
waiting for an authoritative result, including during read failures. A confirmed empty value
can establish that a deletion took effect. Avoid replaying a write just to learn its outcome.

## Choose a boundary

DEFAULT to feature packages with an application composition root. Move to a Gradle module for
enforceable visibility, isolated tests, reuse or build isolation that offsets configuration cost.
Keep sibling features independent. Let the host coordinate routes through small values. MUST keep
module edges acyclic. Prefer implementation dependencies and expose api only for an intentional
public type. Check resolved build variants as well as declarations.

Limit dependencies to what each caller uses. If a shared UI package exports feature types, move
that mapping toward the feature. Do not just hide a dependency while its types remain public.
Keep reusable policy independent of SDK objects. Introduce a repository to own data semantics,
an interface for a real boundary, a use case for shared or substantial policy and mapping for
materially different models. Skip forwarding layers and speculative base classes.

## Find a presentation change

DEFAULT to grouping related contracts, mapping and UI by capability within a feature. A small
feature can stay flat. For several destinations, prefer `<feature>/<capability>` over global
folders for unrelated states or mappers. Share components at their narrowest common owner.
A ViewModel can span destinations when its lifetime does. A file layout alone never calls for
another owner, scope or layer. Give a distinct responsibility a searchable name and a nearby
file when burying it would obscure its policy, callers or tests. One consumer can justify that
separation. Move only proven common behavior to a shared owner.

MUST give a mapper its own named file when it combines inputs to resolve a workflow or when
callers outside the owner use the decision. This applies to startup, navigation and screen
presentation. Put it beside the relevant state or at the callers' narrowest common boundary.
A flat package can contain separate files. The owner reads dependencies and applies effects.
The mapper takes values. Small private formatting or rendering helpers can stay with their caller.

Before finishing, retrace the interaction. Starting at its entry point, locate the state contract,
mapping, rendering code, event handler and relevant test by name. Where a mapper has its own
test, prefer `<Screen>StateMapperTest.kt` in the matching test package. Resolve unclear ownership
within scope. Keep equally discoverable project conventions.

## Android baseline

DEFAULT to constructor injection. Choose lifetimes before bindings. Identify the consumers that
need one shared instance, the workflows that share an owner and the entries that need independent
state. Bind multiple contracts to the same instance when they represent one authority.
Let features declare their internal bindings where useful. Assemble the graph at the application
boundary and resolve framework dependencies at platform or feature entry points. Keep lookup out
of business logic and rendering. Supply per-entry values separately from long-lived dependencies.

Keep compatible existing conventions. Simple graphs can use manual wiring. For new Android work
that benefits from a framework, prefer Koin. Hilt is an alternative. Changing dependencies or the
graph contract requires consultation. Verify identity, isolation, substitutions and cleanup in an
isolated graph.

PROJECT choices include supported platforms, SDKs, dependency versions and product capabilities.
PREFER the smallest implementation that makes failure and ownership testable. Show a consumer, error
case and boundary test for any new abstraction.
