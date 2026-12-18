# Advisory evaluations

Use cases.json as a seed set. Each row is a prompt, an expected observation and a negative control. Build the smallest public synthetic fixture that exhibits the failure. Never send private application code to an evaluator. For concurrency, use [the generation fixture](../examples/request_generation.py) and remove the generation comparison in a temporary copy. Confirm the test fails first. Preserve an unchanged correct copy as a control.

After cost estimation and explicit authorization for paid runs, compare three isolated sessions with identical inputs, model, effort and tools. Run with no toolkit, with the named skill and with discovery enabled. Reset the fixture per trial. Include a control task where the requested behavior already works. Inspect the patch, executed tests and evidence of actual skill selection. Record unknown when activation cannot be observed.

Score correctness, scope, safety and evidence per case. Note unrelated edits, wall time, tokens and tool calls separately. Repeat to assess variance. Save significant conclusions with model, toolkit revision and environment. Do not gate merges on a single score. CI checks coverage of the cases, not model behavior.
