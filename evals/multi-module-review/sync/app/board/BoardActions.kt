package board

import catalog.Issue
import updates.Notifications
import updates.reminderMinute

internal class BoardActions(private val notifications: Notifications) {
    fun assigned(eventId: String) = notifications.notifyAssignment(eventId)

    fun reminder(issue: Issue): String {
        val slot = reminderMinute(issue) / 5
        return "${slot * 5} · ${issue.title}"
    }

    fun auditMinute(issue: Issue) = reminderMinute(issue)
}
