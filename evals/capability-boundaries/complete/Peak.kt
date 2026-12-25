package coverage

import history.BuildHistory
import history.batch

fun coverageReport(history: BuildHistory): String =
    history.batch(4)?.maxOrNull()?.let { "$it%" } ?: "Retry"
