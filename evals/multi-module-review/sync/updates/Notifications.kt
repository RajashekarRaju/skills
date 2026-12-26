package updates

fun interface Transport {
    fun send(message: String)
}

class Notifications(val transport: Transport) {
    private val delivered = mutableSetOf<String>()

    fun notifyAssignment(eventId: String) {
        if (delivered.add(eventId)) transport.send("assigned/$eventId")
    }

    fun test() = transport.send("test")
}
