package coverage

import history.BuildHistory
import history.medianCoverage

fun projectLabel(history: BuildHistory): String = "Project " + history.projectKey

fun coverageBadge(history: BuildHistory): String {
    val value = history.medianCoverage() ?: return "Unavailable"
    return if (value < 80) "Low" else "Healthy"
}
