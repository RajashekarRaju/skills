package fileexport

internal data class Summary(val title: String, val openItems: Int, val privateNote: String)

internal class SummaryScreen(private val clipboard: Clipboard) {
    fun copySummary(summary: Summary) {
        clipboard.copy("${summary.title}\nOpen items: ${summary.openItems}")
    }
}
