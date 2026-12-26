package tracker

import catalog.Issue
import live.Streams
import live.Subscription
import workspace.Navigation
import workspace.Page
import workspace.Workspace

fun main() {
    val issue = Issue("APP-42", "Fix icon", 603)
    val sent = mutableListOf<String>()
    val workspace = Workspace(listOf(issue)) { sent.add(it) }
    check(workspace.home() == "Fix icon")
    check(workspace.backlog() == listOf("APP-42"))
    check(workspace.board.reminder(issue) == "585 · Fix icon")
    check(workspace.board.auditMinute(issue) == 588)
    check(workspace.imports.preview(issue) == "APP-42 at 585")
    workspace.board.assigned("a")
    workspace.board.assigned("a")
    workspace.imports.imported("b")
    workspace.imports.testDelivery()
    check(sent == listOf("assigned/a", "assigned/b", "test"))

    val closed = mutableListOf<String>()
    val nav = Navigation(Streams { topic -> Subscription { closed.add(topic) } })
    nav.openIssue(issue.key)
    nav.back()
    check(nav.page == Page.Board && closed == listOf("APP-42"))
    nav.close()
    check(closed == listOf("APP-42", "inbox"))
    println("Passed workspace sync checks")
}
