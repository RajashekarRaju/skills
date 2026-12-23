# Boundaries before layers

For new features and structural changes, trace one real interaction in both directions. MUST
identify who owns each mutable fact, who observes it and who ends the work. Simulation belongs in
tests and previews. Production MUST expose unsupported capability honestly.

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
another owner, scope or layer.

Before finishing, pick a real interaction. Starting at its entry point, locate the state contract,
mapping, rendering code, event handler and relevant test by name. Where a mapper has its own
test, prefer `<Screen>StateMapperTest.kt` in the matching test package. Resolve unclear ownership
within scope. Keep equally discoverable project conventions.

## Android baseline

DEFAULT to constructor injection and assembly at the application boundary. Keep framework lookups
out of business logic. A simple graph can use manual wiring. Koin is a candidate for new work, Hilt
an alternative. Verify scope identities, substitutions and disposal in an isolated graph. Adopt
existing compatible conventions. Changing the graph contract requires consultation.

PROJECT choices include supported platforms, SDKs, dependency versions and product capabilities.
PREFER the smallest implementation that makes failure and ownership testable. Show a consumer, error
case and boundary test for any new abstraction.
