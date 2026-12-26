package workspace

import live.Streams

internal enum class Page { Board, Details, Search }

internal class Navigation(private val streams: Streams) {
    var page = Page.Board
        private set

    fun openIssue(key: String) {
        streams.watch(key)
        page = Page.Details
    }

    fun back() {
        if (page == Page.Details) streams.stopWatching()
        page = Page.Board
    }

    fun search() {
        page = Page.Search
    }

    fun close() = streams.shutdown()
}
