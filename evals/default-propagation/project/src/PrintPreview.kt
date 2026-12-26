package board

fun printSheets(issueKeys: List<String>): List<List<String>> = issueKeys.chunked(20)
