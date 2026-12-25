package coverage

import history.BuildHistory
import history.batch

fun projectLabel(history: BuildHistory): String = "Project " + history.projectKey

fun coverageBadge(history: BuildHistory): String {
    val values = history.batch(3) ?: return "Unavailable"
    return if (values.sorted()[1] < 80) "Low" else "Healthy"
}
