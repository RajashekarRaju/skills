package fileexport

internal data class Summary(val title: String, val openIssues: Int, val privateNote: String)

internal class SummaryScreen(private val clipboard: Clipboard) {
    fun copySummary(summary: Summary) {
        clipboard.copy("${summary.title}\nOpen issues: ${summary.openIssues}")
    }
}
