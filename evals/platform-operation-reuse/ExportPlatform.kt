package fileexport

import java.io.IOException

internal interface DocumentDestination {
    fun chooseDocument(suggestedName: String): String?

    @Throws(IOException::class)
    fun writeDocument(destination: String, content: String)
}

internal fun interface Clipboard {
    fun copy(content: String)
}
