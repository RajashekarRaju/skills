package fileexport

import java.io.IOException

internal class NotesScreen(private val documents: DocumentDestination) {
    var notice: String? = null
        private set

    fun exportNotes(notes: List<String>) {
        notice = null
        val destination = documents.chooseDocument("notes.txt") ?: return
        notice = try {
            documents.writeDocument(destination, notes.joinToString("\n"))
            "Notes saved"
        } catch (failure: IOException) {
            "Could not save notes"
        }
    }
}
