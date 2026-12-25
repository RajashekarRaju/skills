package board

internal data class Control(
    val label: String,
    val selected: Boolean,
    val role: String,
    val activate: (() -> Unit)?,
)

internal fun filter(label: String, current: String, choose: (String) -> Unit): Control {
    val selected = label == current
    val action = if (selected) null else ({ choose(label) })
    return Control(label, selected, if (action == null) "text" else "tab", action)
}
