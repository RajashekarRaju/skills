package sharing

import links.link
import links.projectCode

internal enum class Access {
    Public,
    Private,
    Restricted,
}

internal fun canShare(access: Access) = when (access) {
    Access.Private, Access.Restricted -> false
    else -> true
}

internal fun sharePath(access: Access, project: String, number: Int): String? {
    if (!canShare(access)) return null
    val key = projectCode(project) + "-" + number
    return link(key)
}
