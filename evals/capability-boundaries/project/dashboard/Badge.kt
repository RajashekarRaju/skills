package coverage

import history.BuildHistory

fun projectLabel(history: BuildHistory): String = "Project " + history.projectKey

fun coverageBadge(history: BuildHistory): String = TODO("Coverage badge")
