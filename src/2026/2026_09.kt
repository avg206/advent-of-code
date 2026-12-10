import helpers.point.Point
import helpers.point.get
import helpers.point.set

private data class BoardWire(
  val code: String,
  val top: Int,
  val right: Int,
  val bottom: Int,
  val left: Int,
  val cost: Int
) {

  fun pattern(): String {
    return listOf(top, right, bottom, left).joinToString("")
  }

  fun neighbours(point: Point): List<Point> {
    return listOfNotNull(
      if (top == 1) Point(-1, 0) else null,
      if (bottom == 1) Point(1, 0) else null,
      if (left == 1) Point(0, -1) else null,
      if (right == 1) Point(0, 1) else null,
    ).map { it + point }
  }

  override fun toString(): String {
    return code
  }
}

private val BARRIER = BoardWire("#", 0, 0, 0, 0, 0)
private val EMPTY = BoardWire(".", 2, 2, 2, 2, 0)

private class BoardState(initial: List<List<BoardWire>>) {
  var emptyCellsCounter: Int = 0
  var board = mutableMapOf<Point, Int>()
  val temporary = mutableSetOf<Int>()

  private var maxGroup = 0

  init {
    initial.indices.forEach { x ->
      initial[x].indices.forEach { y ->
        val point = Point(x, y)

        if (initial[point] == EMPTY) emptyCellsCounter += 1
        if (initial[point] == EMPTY || initial[point] == BARRIER || point in board) return@forEach

        maxGroup += 1

        val queue = ArrayDeque(listOf(point))

        while (queue.isNotEmpty()) {
          val current = queue.removeFirst()

          if (current in board || initial[current] == null) continue
          board[current] = maxGroup

          queue.addAll(
            initial[current]!!.neighbours(current)
              .filter { initial[it] != EMPTY && initial[it] != BARRIER && it !in board }
          )
        }
      }
    }
  }

  fun place(point: Point, wire: BoardWire) {
    val groups = wire.neighbours(point).mapNotNull { board[it] }.toSet()

    when (groups.size) {
      0 -> {
        maxGroup += 1
        board[point] = maxGroup
      }

      1 -> board[point] = groups.first()

      else -> {
        board.keys.forEach { key ->
          if (board[key] in groups) board[key] = groups.first()
        }

        board[point] = groups.first()
      }
    }

    emptyCellsCounter -= 1
  }

  fun placeTest(point: Point, wire: BoardWire) {
    val groups = wire.neighbours(point).mapNotNull { board[it] }

    when (groups.size) {
      0 -> {
        maxGroup += 1
        board[point] = maxGroup
      }

      1 -> board[point] = groups.first()

      else -> {
        board[point] = groups.first()
        temporary += groups.last()
        temporary += groups.first()
      }
    }

    emptyCellsCounter -= 1
  }

  fun reset(point: Point) {
    board.remove(point)
    temporary.clear()
    emptyCellsCounter += 1
  }
}

fun main() {
  val traces = mapOf(
    '|' to BoardWire("|", 1, 0, 1, 0, 2),
    '-' to BoardWire("-", 0, 1, 0, 1, 3),
    'F' to BoardWire("F", 0, 1, 1, 0, 5),
    '7' to BoardWire("7", 0, 0, 1, 1, 7),
    'L' to BoardWire("L", 1, 1, 0, 0, 11),
    'J' to BoardWire("J", 1, 0, 0, 1, 13),
  )

  fun possibleOptions(
    board: List<List<BoardWire>>,
    boardState: BoardState,
    point: Point,
    looping: Boolean
  ): List<BoardWire> {
    val localBoard = board.map { it.toMutableList() }.toMutableList()

    val topConnection = (board[point + Point(-1, 0)] ?: BARRIER).bottom
    val bottomConnection = (board[point + Point(+1, 0)] ?: BARRIER).top
    val leftConnection = (board[point + Point(0, -1)] ?: BARRIER).right
    val rightConnection = (board[point + Point(0, 1)] ?: BARRIER).left

    val code = listOf(topConnection, rightConnection, bottomConnection, leftConnection).joinToString("")

    var candidates = traces.values.filter { trace ->
      (0..3).all {
        when (code[it]) {
          '2' -> true
          else -> trace.pattern()[it] == code[it]
        }
      }
    }

    // Check if they connect the same components
    if (boardState.emptyCellsCounter > 1) {
      candidates = candidates.filter { candidate ->
        val groups = candidate.neighbours(point).mapNotNull { boardState.board[it] }

        if (groups.size == 2) {
          val (a, b) = groups
          val sameGroup = a == b || (a in boardState.temporary && b in boardState.temporary)
          !sameGroup
        } else
          true
      }
    }

    // Check if they leave anything for the non placed neighbors
    if (looping) {
      candidates = candidates.filter { candidate ->
        localBoard[point] = candidate
        boardState.placeTest(point, candidate)

        val result = point.neighbours().filter { localBoard[it] == EMPTY }
          .all { possibleOptions(localBoard, boardState, it, false).isNotEmpty() }

        boardState.reset(point)
        localBoard[point] = EMPTY
        result
      }
    }

    return candidates
  }

  fun naiveSolve(initialBoard: List<List<BoardWire>>, boardState: BoardState, looping: Boolean): List<List<BoardWire>> {
    val board = initialBoard.map { it.toMutableList() }.toMutableList()

    while (true) {
      var changed = false

      for (x in board.indices) {
        for (y in board.first().indices) {
          val point = Point(x, y)

          if (board[point] != EMPTY) continue

          val matching = possibleOptions(board, boardState, point, looping)

          if (matching.size == 1) {
            board[point] = matching.first()
            boardState.place(point, matching.first())
            changed = true
          }
        }
      }

      if (!changed) break
    }

    return board
  }

  fun boardPrintingTime(board: List<List<BoardWire>>): Long {
    return board.indices.sumOf { x ->
      board.first().indices.sumOf { y ->
        val timeFactor = (1L + x + (1000L * y))

        return@sumOf board[x][y].cost * timeFactor
      }
    }
  }



  fun solve(input: List<String>, looping: Boolean = false): Long {
    val initialBoard = input.map { row ->
      row.toList().map { cell ->
        when (cell) {
          in traces.keys -> traces.getValue(cell)
          '#' -> BARRIER
          '.' -> EMPTY

          else -> throw Exception("")
        }
      }
    }

    val boardState = BoardState(initialBoard)
    val solvedBoard = naiveSolve(initialBoard, boardState, looping)

    return boardPrintingTime(solvedBoard)
  }


  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_09_test")
  val testInput2 = readInput("2026/2026_09_test_2")
  val testInput3 = readInput("2026/2026_09_test_3")

  check(solve(testInput) == 290_521L)
  check(solve(testInput3) == 50_104L)
  check(solve(testInput2) == 1_853_455L)

  check(solve(testInput, true) == 662_985L)
  check(solve(testInput2, true) == 2_663_193L)

  println("=======================")

  val input = readInput("2026/2026_09")
  check(solve(input) == 8_036_620_203L)
  check(solve(input, true) == 8_779_430_887L)
  solve(input).println()
  solve(input, true).println()
}
