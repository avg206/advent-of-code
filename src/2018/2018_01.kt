fun main() {
  fun part1(input: List<String>): Int {
    return input.sumOf { it.toInt() }
  }

  fun part2(input: List<String>): Int {
    var current = 0
    val known = mutableSetOf<Int>()

    while (true) {
      for (change in input) {
        current += change.toInt()

        if (current in known) {
          return current
        }

        known += current
      }
    }

    return -1
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2018/2018_01_test")
  check(part1(testInput) == 3)
  check(part2(testInput) == 2)

  println("=======================")

  val input = readInput("2018/2018_01")
  check(part1(input) == 510)
  part1(input).println()
  part2(input).println()
}
