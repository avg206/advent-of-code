fun main() {
  fun solve(input: List<String>): Pair<Int, Int> {
    val list = buildMap {
      for (id in input) {
        put(id, getOrDefault(id, 0) + 1)
      }
    }.toList()

    val most = list.sortedByDescending { it.second }.take(3).fold(1) { acc, it -> acc * it.first.toInt() }
    val least = list.sortedBy { it.second }.take(3).fold(1) { acc, it -> acc * it.first.toInt() }

    return most to least
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_01_test")
  check(solve(testInput) == 186_276 to 193_050)

  println("=======================")

  val input = readInput("2026/2026_01")
  check(solve(input) == 134_626_765 to 220_355_787)
  solve(input).println()
}
