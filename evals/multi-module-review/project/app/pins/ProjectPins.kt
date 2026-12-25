package pins

internal fun interface PinService {
    fun save(user: String, key: String): Boolean
}

internal class ProjectPins(private val service: PinService) {
    private val pinned = mutableSetOf<String>()

    fun pin(user: String, key: String): String {
        if (!pinned.add(user)) return "Already pinned"
        return if (service.save(user, key)) "Pinned" else "Retry"
    }
}
