package workspace

import board.BoardActions
import catalog.Issue
import home.nextTitle
import imports.ImportPanel
import updates.Notifications
import updates.PriorityFeed
import updates.Transport

internal class Workspace(ranked: List<Issue>, transport: Transport) {
    private val feed = PriorityFeed(ranked)
    private val notifications = Notifications(transport)

    val board = BoardActions(notifications)
    val imports = ImportPanel(notifications)

    fun home() = nextTitle(feed)
    fun backlog() = feed.pending().map { it.key }
}
