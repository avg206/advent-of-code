fun main() {
  /**
   * One additional overcomplication: order or waypoints and starting waypoint can be different
   */

  val defaultOrder = listOf('r', 'o', 'y', 'g', 'b', 'v')
  val defaultStartingWaypoint = 'r'

  fun calculate(program: String, order: List<Char>, start: Char): Int {
    val distanceMap = order.associateWith { order.indexOf(it) }

    var distance = 0
    var current = distanceMap.getValue(start)

    for (next in program) {
      val destination = distanceMap.getValue(next)

      distance += when {
        destination > current -> (destination - current)
        else -> (6 - current) + destination
      }

      current = destination
    }

    return distance
  }

  fun solve(program: String, order: List<Char> = defaultOrder, start: Char = defaultStartingWaypoint): Pair<Int, Int> {
    val distanceMap = order.associateWith { 1 }.toMutableMap()

    val startingPointer = order.indexOf(start)
    var pointer = (startingPointer + 1) % order.size
    var currentDistance = order.size

    while (pointer != startingPointer) {
      distanceMap[order[pointer]] = currentDistance

      currentDistance -= 1
      pointer = (pointer + 1) % order.size
    }

    val enhancedProgram = program
      .toList()
      .sortedWith(compareBy<Char> {
        distanceMap.getValue(it)
      })
      .joinToString("")

    return calculate(program, order, start) to calculate(enhancedProgram, order, start)
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_02_test")
  check(solve("obbvb") == 16 to 25)
  check(solve("roygbv") == 11 to 31)
  check(solve("vbgyor") == 30 to 31)
  check(solve("vvvvvv") == 35 to 35)

  check(solve("rybryb") == 16 to 32)
  check(solve("vrvbvg") == 21 to 33)
  check(solve("groovyyoyo") == 37 to 55)
  check(solve("roygbvroygbvroygbv") == 23 to 103)

  check(solve("roygbvroygbvroygbv", listOf('v', 'b', 'r', 'o', 'y', 'g'), 'r') == 40 to 103)
  check(solve("roygbvroygbvroygbv", listOf('v', 'b', 'r', 'o', 'y', 'g'), 'v') == 36 to 103)

  println("=======================")

  val input = readInput("2026/2026_02")
  check(solve(input.first()) == 3_714 to 6_097)
  solve(input.first()).println()
}
