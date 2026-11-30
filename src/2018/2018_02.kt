fun main() {
  fun part1(input: List<String>): Int {
    fun hasRepeat(x: Int) = fun(id: String) = buildMap {
      id.map { put(it, getOrDefault(it, 0) + 1) }
    }.values.toSet().contains(x)

    return input.count(hasRepeat(2)) * input.count(hasRepeat(3))
  }

  fun part2(input: List<String>): String {
    for (x in input) {
      for (y in input) {
        if (x == y) continue

        var count = 0
        var answer = ""

        for (i in x.indices) {
          if (x[i] != y[i]) {
            count += 1
          } else {
            answer += x[i]
          }
        }

        if (count == 1) {
          return answer
        }
      }
    }

    return ""
  }

// test if implementation meets criteria from the description, like:
  val testInput = readInput("2018/2018_02_test")
  val testInput2 = readInput("2018/2018_02_test_2")
  check(part1(testInput) == 12)
  check(part2(testInput2) == "fgij")

  println("=======================")

  val input = readInput("2018/2018_02")
  check(part1(input) == 7_936)
  check(part2(input) == "lnfqdscwjyteorambzuchrgpx")
  part1(input).println()
  part2(input).println()
}
