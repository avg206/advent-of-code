import helpers.graph.bfs
import helpers.point.Point
import helpers.point.get

fun main() {

  fun calculateRegion(map: List<String>): Int {
    val robots = mutableListOf<Point>()

    map.indices.forEach { x ->
      map.first().indices.forEach { y ->
        if (map[x][y] == '@') robots += Point(x, y)
      }
    }

    var totalCounter = 0

    for (robot in robots) {
      val visited = mutableSetOf<Point>()
      val queue = ArrayDeque(listOf(robot to 0))

      while (queue.isNotEmpty()) {
        val (current, distance) = queue.removeFirst()

        if (current in visited) continue
        visited += current

        if (map[current.x][current.y] == 'S') {
          totalCounter += distance
          break
        }

        queue.addAll(current.neighbours().filter { map[it.x][it.y] != '#' }.map { it to (distance + 1) })
      }
    }

    return totalCounter
  }


  fun part1(input: List<String>): Long {
    var region = mutableListOf<String>()

    var result = 1L

    for (line in input) {
      if (line.isBlank()) {
        val distance = calculateRegion(region)
        result *= distance
        region = mutableListOf()
      } else {
        region += line
      }
    }

    val distance = calculateRegion(region)
    result *= distance

    return result
  }

  fun calculateRegionBetter(map: List<String>): Int {
    val robots = mutableListOf<Point>()
    val shelters = mutableListOf<Point>()

    map.indices.forEach { x ->
      map.first().indices.forEach { y ->
        if (map[x][y] == '@') robots += Point(x, y)
        if (map[x][y] == 'S') shelters += Point(x, y)
      }
    }

    // Distance from each shelter to each cell in that group
    val distances = mutableMapOf<Point, Int>()

    for (shelter in shelters) {
      val visited = mutableSetOf<Point>()
      val queue = ArrayDeque(listOf(shelter to 0))

      while (queue.isNotEmpty()) {
        val (current, distance) = queue.removeFirst()

        if (current in visited) continue
        visited += current
        distances[current] = distance

        queue.addAll(current.neighbours().filter { map[it.x][it.y] != '#' }.map { it to (distance + 1) })
      }
    }


    val state = robots.toList()

    val result = bfs(
      start = listOf(state to 0),
      target = shelters,
      comparator = compareBy { it.second + it.first.maxOf { cell -> distances.getValue(cell) } },
      nextSteps = { (key, value): Pair<List<Point>, Int> ->
        listOf(Point(1, 0), Point(-1, 0), Point(0, 1), Point(0, -1)).map { diff ->
          key.map {
            if (map[it + diff] == '#') it else it + diff
          } to (value + 1)
        }
      }
    )

    return result?.second ?: throw Exception("Not found")
  }

  fun part2(input: List<String>): Long {
    var region = mutableListOf<String>()

    var result = 1L

    for (line in input) {
      if (line.isBlank()) {
        val distance = calculateRegionBetter(region)
        result *= distance
        region = mutableListOf()
      } else {
        region += line
      }
    }

    val distance = calculateRegionBetter(region)
    result *= distance

    return result
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_10_test")
  check(part1(testInput) == 48_384L)
  check(part2(testInput) == 11_424L)

  println("=======================")

  val input = readInput("2026/2026_10")
  check(part1(input) == 40_848_261_120L)
  check(part2(input) == 762_720_000L)
  part1(input).println()
  part2(input).println()
}
