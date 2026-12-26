package mentions

import links.link
import links.projectCode

internal fun mentionPath(project: String, number: Int): String {
    val code = projectCode(project)
    return link("$code-$number") + "#comments"
}
