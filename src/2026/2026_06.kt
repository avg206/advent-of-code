import helpers.point.Point
import kotlin.math.sqrt


fun main() {
  fun nextDiff(diff: Point) = when (diff) {
    Point(0, 1) -> Point(1, 0)
    Point(1, 0) -> Point(0, -1)
    Point(0, -1) -> Point(-1, 0)
    else -> Point(0, 0)
  }


  fun buildGrid(first: Int, second: Int, connections: Map<Int, List<Int>>): Map<Int, Point> {
    val nodes = mutableMapOf<Int, Point>()

    val border = connections.entries.filter { it.value.size < 4 }.map { it.key }.toSet()

    nodes += (first to Point(0, 0))
    nodes += (second to Point(0, 1))

    var diff = Point(0, 1)
    var current = second

    for (i in 1 until border.size - 1) {
      if (connections.getValue(current).size == 2 && i > 1) {
        diff = nextDiff(diff)
      }

      val next = connections.getValue(current).first { it in border && it !in nodes }
      val position = nodes.getValue(current) + diff
      nodes += (next to position)

      current = next
    }

    var innerNodes = (connections.keys.toSet() - border)

    while (innerNodes.isNotEmpty()) {
      for (node in innerNodes) {
        val siblings = connections.getValue(node).filter { it in nodes }

        if (siblings.size < 2) continue

        val a = nodes.getValue(siblings.first())
        var b = nodes.getValue(siblings[1])

        if (a.x == b.x || a.y == b.y) {
          if (siblings.size == 2) {
            continue
          } else {
            b = nodes.getValue(siblings[2])
          }
        }

        val option1 = Point(a.x, b.y)
        val option2 = Point(b.x, a.y)

        nodes += if (option1 !in nodes.values) {
          node to option1
        } else {
          node to option2
        }
      }

      innerNodes = innerNodes.filter { it !in nodes }.toSet()
    }

    return nodes
  }

  fun toSecondSystem(
    a: Point, b: Point, c: Point, d: Point,
    a2: Point, b2: Point, c2: Point,
  ): Point? {
    val abx = b.x - a.x
    val aby = b.y - a.y
    val acx = c.x - a.x

    val acy = c.y - a.y
    val adx = d.x - a.x
    val ady = d.y - a.y

    val det = abx * acy - acx * aby

    val betaNum = adx * acy - acx * ady
    val gammaNum = abx * ady - adx * aby

    fun coord(a2v: Int, b2v: Int, c2v: Int): Int? {
      val num = betaNum * (b2v - a2v) + gammaNum * (c2v - a2v)
      if (num % det != 0) return null

      return Math.absExact(a2v + num / det)
    }

    val x = coord(a2.x, b2.x, c2.x) ?: return null
    val y = coord(a2.y, b2.y, c2.y) ?: return null

    return Point(x, y)
  }

  fun locateNode(target: Int, nodes: Map<Int, Point>, known: Map<Int, Point>): Point {
    val a = known.keys.toList()[0]
    val b = known.keys.toList()[1]
    val c = known.keys.toList()[2]

    val d2 = toSecondSystem(
      a = nodes.getValue(a), b = nodes.getValue(b), c = nodes.getValue(c),
      d = nodes.getValue(target),
      a2 = known.getValue(a), b2 = known.getValue(b), c2 = known.getValue(c),
    ) ?: throw Exception("Position not found")

    return d2
  }

  fun solve(input: List<String>, target: Int, known: Map<Int, Point>): Pair<Int, Point> {
    val connections = mutableMapOf<Int, List<Int>>()

    for (line in input) {
      val (from, tos) = line.split('-')

      for (to in tos.split(",")) {
        connections[from.toInt()] = connections.getOrDefault(from.toInt(), listOf()) + to.toInt()
        connections[to.toInt()] = connections.getOrDefault(to.toInt(), listOf()) + from.toInt()
      }
    }

    val corner = connections.entries.first { it.value.size == 2 }.key

    val nodes = buildGrid(corner, connections.getValue(corner).first(), connections)
    val positionOfTarget = locateNode(target, nodes, known)

    val gridCenterPoint = Point(
      sqrt(connections.size.toDouble()).toInt() / 2,
      sqrt(connections.size.toDouble()).toInt() / 2
    )

    val gridCenter = nodes.entries.find { it.value == gridCenterPoint } ?: throw Exception("Grid has not center")


    return gridCenter.key to positionOfTarget
  }

  val testKnown = mapOf(
    1 to Point(11, 20),
    2 to Point(10, 22),
    3 to Point(12, 20)
  )

  val actualKnown = mapOf(
    1 to Point(47, 30),
    2 to Point(29, 59),
    3 to Point(56, 35)
  )

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_06_test")
  check(solve(testInput, 7, testKnown) == 6 to Point(12, 22))

  println("=======================")

  val input = readInput("2026/2026_06")
  check(solve(input, 2026, actualKnown) == 1_461 to Point(34, 39))
  solve(input, 2026, actualKnown).println()
}
