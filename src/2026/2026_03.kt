fun main() {
  fun solve(input: List<String>, rotate: Boolean = false): Int {
    fun isMark(row: Int, col: Int) = input.getOrNull(row)?.getOrNull(col) == '#'

    var counter = 0

    for (row in input.indices) {
      for (col in input.first().indices) {
        if (input[row][col] != '#') continue

        for (size in 1 until input.size) {
          for (rotation in 0 until size) {
            if (
              isMark(row + rotation, col + size - rotation) &&
              isMark(row + size - rotation, col - rotation) &&
              isMark(row + size, col + size - 2 * rotation)
            ) {
              counter++
            }

            if (!rotate) break
          }
        }
      }
    }

    return counter
  }

  val testInput = readInput("2026/2026_03_test")
  val testInput2 = readInput("2026/2026_03_test_2")
  check(solve(testInput) == 30)
  check(solve(testInput, true) == 50)
  check(solve(testInput2) == 1)
  check(solve(testInput2, true) == 5)

  println("=======================")

  val input = readInput("2026/2026_03")
  check(solve(input) == 355)
  check(solve(input, true) == 1_573)
  solve(input).println()
  solve(input, true).println()
}
