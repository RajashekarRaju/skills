package imports

import catalog.Issue
import updates.Notifications
import updates.reminderMinute

internal class ImportPanel(private val notifications: Notifications) {
    fun imported(id: String) = notifications.transport.send("assigned/$id")

    fun testDelivery() = notifications.test()

    fun preview(issue: Issue): String {
        val minute = reminderMinute(issue)
        return "${issue.key} at ${minute - minute % 5}"
    }
}
