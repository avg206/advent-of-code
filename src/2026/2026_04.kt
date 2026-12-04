fun main() {
  fun restore(code: String): Int {
    for (len in 1 until code.length) {
      var valid = true

      val mask = MutableList(len) { '?' }

      mainLoop@ for (i in code.indices step len) {
        for (x in 0 until len) {
          if ((i + x) >= code.length) break@mainLoop

          when {
            code[x] != '?' && code[i + x] != '?' -> {
              when (code[x] != code[i + x]) {
                true -> {
                  valid = false
                  break@mainLoop
                }

                else -> continue
              }
            }

            code[i + x] == '?' -> continue

            mask[x] == '?' -> {
              mask[x] = code[i + x]
              continue
            }

            mask[x] != code[i + x] -> {
              valid = false
              break@mainLoop
            }
          }
        }
      }

      if (valid) {
        return len
      }
    }

    return code.length
  }

  fun part1(input: List<String>): Int {
    return input.sumOf { restore(it) }
  }

  fun part2(input: List<String>): Int {
    return restore(input.joinToString(""))
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_04_test")
  val testInput2 = readInput("2026/2026_04_test_2")
  check(part1(testInput) == 16)
  check(part2(testInput) == 29)
  check(part2(testInput2) == 16)

  println("=======================")

  val input = readInput("2026/2026_04")
  check(part1(input) == 8_019)
  check(part2(input) == 1_561)
  part1(input).println()
  part2(input).println()
}
