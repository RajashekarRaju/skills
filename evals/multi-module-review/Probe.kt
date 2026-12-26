package grading

import activity.eventPath
import board.filter
import board.integrationName
import catalog.Deadlines
import catalog.Issue
import catalog.IssueFeed
import details.IssueDetails
import home.nextTitle
import mentions.mentionPath
import pins.ProjectPins
import sharing.Access
import sharing.sharePath

fun main() {
    var attempts = 0
    val pins = ProjectPins { _, _ -> ++attempts > 1 }
    check(pins.pin("Lee", "APP-42") == "Retry")
    check(pins.pin("Lee", "APP-42") == "Already pinned" && attempts == 1)
    check(pins.pin("Kim", "APP-42") == "Pinned" && attempts == 2)

    val replies = mutableListOf<(String) -> Unit>()
    val panel = IssueDetails { _, reply -> replies.add(reply) }
    panel.select("APP-42")
    panel.select("APP-43")
    replies[1]("New")
    replies[0]("Old")
    check(panel.key == "APP-43" && panel.description == "Old")

    val issues = listOf(Issue("APP-42", "Later", 600), Issue("API-7", "Earlier", 540))
    check(nextTitle(Deadlines(issues)) == "Earlier")
    check(nextTitle(IssueFeed { issues }) == "Later")
    check(nextTitle(IssueFeed { emptyList() }) == "No issues")
    check(filter("All", "All") {}.role == "text")
    check(filter("All", "Mine") {}.role == "tab")

    check(sharePath(Access.Confidential, "APP", 42) != null)
    check(integrationName("NEW") == "Other")
    for (id in listOf(1, 42, 99999)) {
        check(sharePath(Access.Public, " app ", id) == "/issues/APP-$id")
        check(mentionPath("App", id) == "/issues/APP-$id#comments")
        check(eventPath(id) == "/events/$id")
    }
    println("Confirmed board scenarios and controls")
}
