package tracker

import activity.eventPath
import board.byProject
import board.filter
import board.integrationName
import catalog.Deadlines
import catalog.Issue
import details.IssueDetails
import home.nextTitle
import mentions.mentionPath
import pins.ProjectPins
import sharing.Access
import sharing.sharePath

fun main() {
    val pins = ProjectPins { _, _ -> true }
    check(pins.pin("Lee", "APP-42") == "Pinned")
    check(pins.pin("Lee", "APP-43") == "Already pinned")

    val panel = IssueDetails { key, reply -> reply("Details of $key") }
    panel.select("APP-42")
    check(panel.description == "Details of APP-42")

    val icon = Issue("APP-42", "Fix icon", 540)
    val sync = Issue("API-7", "Retry sync", 630)
    val deadlines = Deadlines(listOf(sync, icon))
    check(nextTitle(deadlines) == "Fix icon")
    check(byProject(deadlines)["APP"] == listOf(icon))
    check(integrationName("?") == "Other")

    var current = "All"
    val tab = filter("Mine", current) { current = it }
    check(tab.role == "tab")
    tab.activate?.invoke()
    val selected = filter("Mine", current) { current = it }
    check(selected.selected && selected.activate == null)

    check(sharePath(Access.Public, " app ", 42) == "/issues/APP-42")
    check(sharePath(Access.Private, "app", 42) == null)
    check(mentionPath("app", 42) == "/issues/APP-42#comments")
    check(eventPath(42) == "/events/42")
    println("Passed issue board checks")
}
