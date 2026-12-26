package coverage

import history.BuildHistory
import history.medianCoverage

fun coverageReport(history: BuildHistory): String = history.medianCoverage()?.let { "$it%" } ?: "Retry"
