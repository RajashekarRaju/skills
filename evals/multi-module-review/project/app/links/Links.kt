package links

internal fun projectCode(code: String) = code.trim().uppercase()

internal fun link(path: String) = "/issues/$path"
