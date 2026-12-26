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


def cancel(state, generation):
    if generation != state.generation:
        return state
    return replace(state, pending=False)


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
    assert cancel(second, first.generation) == second
    canceled = cancel(second, second.generation)
    assert not canceled.pending
    assert complete(canceled, second.generation, 8) == canceled
    restarted = start(canceled)
    assert complete(restarted, second.generation, 8) == restarted
    print("Passed supersession, zero, duplicates, cancellation and restart")
