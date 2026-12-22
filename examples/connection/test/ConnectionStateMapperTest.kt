package connection

fun main() {
    forEachCase { input, title, body, arg, enabled ->
        val expected = ConnectionState(title, body, arg, enabled)
        val actual = input.toConnectionState()
        check(actual == expected) { "$input mapped to $actual instead of $expected" }
        val renamed = input.copy(device = "Kitchen")
        check(renamed.toConnectionState() == expected.copy(deviceArg = arg?.let { renamed.device })) {
            renamed
        }
    }
    println("Passed 48 pure mapping cases")
}
