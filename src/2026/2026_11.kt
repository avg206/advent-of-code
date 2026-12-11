private const val CONDITION = """if acc ([<>]) ([+-]?\d+)"""

private val ADDITION = Regex("""acc = acc \+ ([+-]?\d+)""")
private val SUBSTRUCTION = Regex("""acc = ([+-]?\d+) - acc""")
private val ADDITION_WITH_CONDITION = Regex("""acc = acc \+ ([+-]?\d+) $CONDITION""")
private val SUBSTRUCTION_WITH_CONDITION = Regex("""acc = ([+-]?\d+) - acc $CONDITION""")

private fun List<LongRange>.normalised(): List<LongRange> {
  val result = mutableListOf<LongRange>()

  for (range in filter { !it.isEmpty() }.sortedBy { it.first }) {
    val last = result.lastOrNull()

    if (last != null && (last.last == Long.MAX_VALUE || range.first <= last.last + 1)) {
      if (range.last > last.last) result[result.lastIndex] = last.first..range.last
    } else {
      result.add(range)
    }
  }

  return result
}


fun main() {
  fun calculateLogisticId(input: List<String>, initial: Long): Long {
    var accumulator = initial

    input.forEach { instruction ->
      ADDITION.matchEntire(instruction)?.destructured?.let { (n) ->
        accumulator += n.toLong()
      }
      SUBSTRUCTION.matchEntire(instruction)?.destructured?.let { (n) ->
        accumulator = n.toLong() - accumulator
      }

      ADDITION_WITH_CONDITION.matchEntire(instruction)?.destructured?.let { (n, op, bound) ->
        when (op) {
          ">" -> if (accumulator > bound.toLong()) accumulator += n.toLong()
          "<" -> if (accumulator < bound.toLong()) accumulator += n.toLong()
        }
      }

      SUBSTRUCTION_WITH_CONDITION.matchEntire(instruction)?.destructured?.let { (n, op, bound) ->
        when (op) {
          ">" -> if (accumulator > bound.toLong()) accumulator = n.toLong() - accumulator
          "<" -> if (accumulator < bound.toLong()) accumulator = n.toLong() - accumulator
        }
      }
    }

    return accumulator
  }


  fun part1(input: List<String>): Long {
    return calculateLogisticId(input, 2_026L)
  }

  fun part2(input: List<String>): Long {
    var validIds = listOf(2_026L..2_026L)

    fun splitter(op: String, bound: Long, range: LongRange): Pair<LongRange, LongRange> {
      return when (op) {
        ">" -> {
          if (range.first > bound)
            range to LongRange.EMPTY
          else if (range.last < bound)
            LongRange.EMPTY to range
          else
            ((bound + 1)..range.last) to (range.first..bound)
        }

        "<" -> {
          if (range.last < bound)
            range to LongRange.EMPTY
          else if (range.first > bound)
            LongRange.EMPTY to range
          else
            (range.first..<bound) to (bound..range.last)
        }

        else -> throw Exception("Unknow compare operation")
      }
    }

    fun mapper(op: String, bound: Long, range: LongRange, calculateRange: LongRange): List<LongRange> {
      val (_, outside) = splitter(op, bound, range)
      val (inside, _) = splitter(op, bound, calculateRange)

      return listOf(inside, outside).filter { !it.isEmpty() }
    }

    for (instruction in input.reversed()) {
      ADDITION.matchEntire(instruction)?.destructured?.let { (n) ->
        val diff = n.toLong()

        validIds = validIds.map { (it.first - diff)..(it.last - diff) }
      }
      SUBSTRUCTION.matchEntire(instruction)?.destructured?.let { (n) ->
        val diff = n.toLong()

        validIds = validIds.map { (diff - it.last)..(diff - it.first) }
      }

      ADDITION_WITH_CONDITION.matchEntire(instruction)?.destructured?.let { (n, op, bound) ->
        val diff = n.toLong()

        validIds = validIds.flatMap { range ->
          mapper(op, bound.toLong(), range, (range.first - diff)..(range.last - diff))
        }
      }

      SUBSTRUCTION_WITH_CONDITION.matchEntire(instruction)?.destructured?.let { (n, op, bound) ->
        val diff = n.toLong()

        validIds = validIds.flatMap { range ->
          mapper(op, bound.toLong(), range, (diff - range.last)..(diff - range.first))
        }
      }

      validIds = validIds.normalised()
    }

    return validIds.sumOf { (it.last - it.first + 1L) }
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_11_test")
  check(part1(testInput) == 3_545L)
  check(part2(testInput) == 40L)

  println("=======================")

  val input = readInput("2026/2026_11")
  check(part1(input) == 13_916_630L)
  check(part2(input) == 193_503_100_371_580L)
  part1(input).println()
  part2(input).println()
}
