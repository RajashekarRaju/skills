# Worked example · Superseded requests

The synthetic `examples/request_generation.py` fixture models event order only. A second
request supersedes the first before either finishes. The first result must be rejected even
while a request is still pending. The pending flag then rejects a duplicate completion for
the winning generation. Zero is a valid result.

```python
"""Portable contract fixture for stale results. Run with Python 3.9+."""
from dataclasses import dataclass, replace
from typing import Optional


@dataclass(frozen=True)
class State:
    generation: int = 0
    pending: bool = False
    value: Optional[int] = None


def start(state):
    return State(state.generation + 1, True)


def complete(state, generation, value):
    if not state.pending or generation != state.generation:
        return state
    return replace(state, pending=False, value=value)


if __name__ == "__main__":
    first = start(State())
    second = start(first)
    assert complete(second, first.generation, 9) == second
    result = complete(second, second.generation, 0)
    assert result.value == 0 and not result.pending
    assert complete(result, first.generation, 2) == result
    assert complete(result, second.generation, 3) == result
    print("Passed: supersession, zero, late result and duplicate completion")
```

In a concurrent implementation, check identity and publish the result in the same serialized
or atomic update. This example does not exercise scheduling, cancellation or thread safety.

For delayed confirmations, distinguish the prompt attempt from the item and revision.
Cancel and reopen the same revision. A callback from the canceled prompt must leave the
new prompt untouched, and the current confirmation must still work.
