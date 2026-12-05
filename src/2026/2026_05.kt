fun main() {
  fun solve(input: String, limiter: String = "steps"): Int {
    val buttons = input.split(" ")

    val numbers = mutableSetOf<Int>()

    fun dfs(current: Int, steps: Int) {
      when (limiter) {
        "steps" -> {
          if (steps > 3) return
        }

        "length" -> {
          if (current in numbers || current > 9999) return
        }
      }

      numbers += current

      for (button in buttons) {
        when {
          "[bksp]" in button -> dfs(current / 10, steps + 1)
          "[oct]" in button -> dfs(current.toString(8).toInt(), steps + 1)

          '*' in button -> {
            val multipler = button[2].digitToInt()

            dfs(current * multipler, steps + 1)
          }

          '/' in button -> {
            val divider = button[2].digitToInt()

            dfs(current / divider, steps + 1)
          }

          "->" in button -> {
            val from = button[1]
            val to = button[4]

            dfs(current.toString().map { if (it == from) to else it }.joinToString("").toInt(), steps + 1)
          }

          else -> {
            val append = button[1].digitToInt()

            dfs(current * 10 + append, steps + 1)
          }
        }
      }
    }

    dfs(0, 0)

    return numbers.sum()
  }


  // test if implementation meets criteria from the description, like:
  check(solve("[9] [*9] [/2] [1->9] [oct] [bksp]", "steps") == 4_268)
  check(solve("[9] [*9] [/2] [1->9] [oct] [bksp]", "length") == 35_332_647)

  println("=======================")

  val input = readInput("2026/2026_05")
  check(solve(input.first(), "steps") == 26_346)
  check(solve(input.first(), "length") == 39_894_698)
  solve(input.first(), "steps").println()
  solve(input.first(), "length").println()
}
