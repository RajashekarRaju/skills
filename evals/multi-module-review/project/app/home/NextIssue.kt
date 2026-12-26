package home

import catalog.IssueFeed

internal fun nextTitle(feed: IssueFeed): String =
    feed.pending().firstOrNull()?.title ?: "No issues"
