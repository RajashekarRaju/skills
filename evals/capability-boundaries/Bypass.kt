package outside

import history.BuildHistory

fun readDirectly(history: BuildHistory): Int? = history.cursor.read()
