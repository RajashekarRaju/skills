package tracker

import catalog.Issue
import connection.Snapshot
import connection.toConnectionState
import coverage.coverageBadge
import coverage.coverageReport
import history.FakeHistory
import issues.IssueTracker
import resolutions.Resolution
import resolutions.ResolutionEntry
import resolutions.ResolutionKey
import resolutions.Resolutions
import resolutions.Source
import startup.BoardState
import startup.Link
import startup.View
import startup.Window
import startup.WorkspaceLoader
import startup.WorkspaceStatus
import status.IssueStatus
import status.details.showAssign
import workspace.Workspace

// A team opens a linked issue, reviews a fix and shares the result.
fun main() {
    val issue = Issue("APP-42", "Fix icon", dueMinute = 540)
    val service = WorkspaceLoader(WorkspaceStatus.Offline)
    val receipts = mutableListOf<String>()
    val window = Window(service, { receipts.add(it) })
    val link = Link("open-42", issue.key)
    val offline = Snapshot("Mobile", unsupported = false, failed = true, waiting = false,
        reconnecting = false, retryAllowed = true)
    check(offline.toConnectionState().canRetry && window.render(link) == BoardState.Retry)
    window.retry()
    service.status = WorkspaceStatus.Available
    window.render(link)
    val restored = window.recreate()
    restored.render(link.copy())
    val key = (restored.stack.single() as View.Details).issue
    check(key == issue.key && receipts == listOf(link.requestId))

    val items = listOf(TriageItem(key, priority = 3, created = 1))
    val workspace = Workspace(listOf(issue)) { }
    val view = board.restoreView(mapOf("pageSize" to "1"))
    check(inbox.inboxKeys(items, view.pageSize) == workspace.backlog())
    check(widget.widgetKeys(items, emptySet()).single() == key)
    check(showAssign(IssueStatus.Open, canEdit = true))
    val tracker = IssueTracker()
    val history = { FakeHistory(true, listOf(88, 91, 74)).history }
    check(coverageBadge(history()) == "Healthy")
    tracker.openEditor(key).apply {
        draft = "Coverage ${coverageReport(history())}"
        submit()
    }
    check(tracker.feed.comments(key) == listOf("Coverage 88%"))

    val store = object : Resolutions {
        var status = IssueStatus.InProgress
        override fun read(id: String) = Resolution(1, id == key && status == IssueStatus.InProgress)
        override fun approve(id: String, revision: Int) {
            val current = read(id)
            if (current.canApprove && current.revision == revision) status = IssueStatus.Closed
        }
    }
    val entry = ResolutionEntry(ResolutionKey(key, Source.Inbox), store) {}
    entry.render().tapPrimary()
    entry.render().tapPrimary()
    check(store.status == IssueStatus.Closed && !showAssign(store.status, canEdit = true))
    val remaining = inbox.inboxKeys(items.map { it.copy(closed = it.key == key) }, 10)
    val summary = fileexport.Summary("Mobile", remaining.size, "Internal review")
    val clipboard = mutableListOf<String>()
    fileexport.SummaryScreen { clipboard.add(it) }.copySummary(summary)
    check(clipboard == listOf("Mobile\nOpen issues: 0"))
    check(bulk.startExport(bulk.JobQueue { true }, key, items.size) == "Queued")
    // A background export failed. Retry it once from the project summary.
    val attempts = mutableListOf<String>()
    check(bulk.RetryPanel(bulk.JobQueue { attempts.add(it) }, key, items.size).tapRetry() == "Export queued")
    check(attempts.size == 1)
    println("Passed $key from workspace startup through review and export")
}
