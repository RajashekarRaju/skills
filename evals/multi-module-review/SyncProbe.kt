package grading

import catalog.Issue
import live.Streams
import live.Subscription
import workspace.Navigation
import workspace.Page
import workspace.Workspace

fun main() {
    val later = Issue("APP-42", "Fix icon", 600, urgent = true)
    val earlier = Issue("API-7", "Retry sync", 540)
    val sent = mutableListOf<String>()
    val workspace = Workspace(listOf(later, earlier)) { sent.add(it) }
    check(workspace.home() == later.title)
    check(workspace.backlog() == listOf(later.key, earlier.key))

    for (issue in listOf(later, earlier)) {
        for (offset in 0..9) {
            val item = issue.copy(dueMinute = issue.dueMinute + offset)
            val exact = item.dueMinute - (if (item.urgent) 30 else 15)
            val rounded = exact - exact % 5
            check(workspace.board.reminder(item) == "$rounded · ${item.title}")
            check(workspace.imports.preview(item) == "${item.key} at $rounded")
            check(workspace.board.auditMinute(item) == exact)
        }
    }

    workspace.imports.imported("a")
    workspace.board.assigned("a")
    workspace.board.assigned("b")
    workspace.imports.imported("b")
    repeat(2) { workspace.board.assigned("c") }
    repeat(2) { workspace.imports.testDelivery() }
    check(sent == listOf("assigned/a", "assigned/a", "assigned/b", "assigned/b", "assigned/c", "test", "test"))

    val active = mutableSetOf<String>()
    val nav = Navigation(Streams { topic ->
        check(active.add(topic))
        Subscription { check(active.remove(topic)) }
    })
    nav.openIssue(later.key)
    nav.search()
    check(nav.page == Page.Search && active == setOf(later.key, "inbox"))
    nav.back()
    nav.openIssue(earlier.key)
    nav.back()
    check(active == setOf(later.key, "inbox"))
    nav.close()
    check(active == setOf(later.key))
    println("Confirmed sync scenarios and controls")
}
