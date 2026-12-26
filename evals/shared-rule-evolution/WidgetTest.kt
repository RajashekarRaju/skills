package tracker

fun checkWidget() {
    check(widget.widgetKeys(sample, emptySet()) == listOf("APP-44", "APP-43", "APP-42"))
    check(widget.widgetKeys(sample, setOf("APP-44")) == listOf("APP-43", "APP-42", "APP-46"))
    check(widget.widgetKeys(emptyList(), emptySet()).isEmpty())
}
