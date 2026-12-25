package bulk

internal fun fullPagesProcessed(count: Int) = count / 50

internal fun workerName(code: String) = when (code) {
    "local" -> "Local"
    "cloud" -> "Cloud"
    else -> "Other"
}
