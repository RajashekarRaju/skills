package fileexport

import java.io.IOException

internal class RecordingDocuments : DocumentDestination {
    var destination: String? = "chosen-file"
    var failWrite = false
    val requests = mutableListOf<String>()
    val writes = mutableListOf<Pair<String, String>>()

    override fun chooseDocument(suggestedName: String): String? {
        requests += suggestedName
        return destination
    }

    override fun writeDocument(destination: String, content: String) {
        writes += destination to content
        if (failWrite) throw IOException("Write failed")
    }
}

fun main() {
    val documents = RecordingDocuments()
    val notes = NotesScreen(documents)
    notes.exportNotes(listOf("first note", "second note"))
    check(notes.notice == "Notes saved")
    check(documents.requests == listOf("notes.txt"))
    check(documents.writes == listOf("chosen-file" to "first note\nsecond note"))

    documents.destination = null
    notes.exportNotes(listOf("canceled note"))
    check(notes.notice == null)
    check(documents.requests.size == 2)
    check(documents.writes.size == 1)

    documents.destination = "unwritable-file"
    documents.failWrite = true
    notes.exportNotes(listOf("retryable note"))
    check(notes.notice == "Could not save notes")
    check(documents.requests.size == 3)
    check(documents.writes.last() == ("unwritable-file" to "retryable note"))
    check(documents.writes.size == 2)

    val clipboard = mutableListOf<String>()
    SummaryScreen { clipboard.add(it) }.copySummary(Summary("Mobile", 3, "Private"))
    check(clipboard == listOf("Mobile\nOpen issues: 3"))
    check(documents.requests.size == 3 && documents.writes.size == 2)
    println("Passed notes export and independent clipboard checks")
}
