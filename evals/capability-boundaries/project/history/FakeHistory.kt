package history

class FakeHistory(accept: Boolean, percentages: List<Int?>) {
    private val events = mutableListOf<String>()
    val calls: List<String> get() = events.toList()

    val history = BuildHistory("APP", object : Cursor {
        private val values = percentages.iterator()

        override fun acquire(): Boolean {
            events.add("open")
            return accept
        }

        override fun read(): Int? {
            events.add("read")
            return values.next()
        }

        override fun release() {
            events.add("close")
        }
    })
}
