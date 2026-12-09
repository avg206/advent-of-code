import helpers.point.Point

fun main() {
  val traces = mapOf(
    // t / r / b / l
    "|" to "1010",
    "-" to "0101",
    "F" to "0110",
    "7" to "0011",
    "L" to "1100",
    "J" to "1001",
  )

  fun possibleOptions(board: List<List<String>>, x: Int, y: Int): List<Map.Entry<String, String>> {
    val topConnection = when (board.getOrNull(x - 1)?.getOrNull(y)) {
      "F", "7", "|" -> 1
      "." -> "2"
      else -> 0
    }

    val bottomConnection = when (board.getOrNull(x + 1)?.getOrNull(y)) {
      "J", "L", "|" -> 1
      "." -> "2"
      else -> 0
    }

    val leftConnection = when (board.getOrNull(x)?.getOrNull(y - 1)) {
      "-", "L", "F" -> 1
      "." -> "2"
      else -> 0
    }

    val rightConnection = when (board.getOrNull(x)?.getOrNull(y + 1)) {
      "7", "-", "J" -> 1
      "." -> "2"
      else -> 0
    }

    val code = listOf(topConnection, rightConnection, bottomConnection, leftConnection).joinToString("")

    return traces.entries.filter { pattern ->
      (0..3).all {
        when (code[it]) {
          '2' -> true
          else -> pattern.value[it] == code[it]
        }
      }
    }
  }

  fun naiveSolve(initialBoard: List<List<String>>): List<List<String>> {
    val board = initialBoard.map { it.toMutableList() }.toMutableList()

    while (true) {
      var changed = false

      for (x in board.indices) {
        for (y in board.first().indices) {
          if (board[x][y] != ".") continue

          val matching = possibleOptions(board, x, y)

//          println("$x, $y")
//          matching.println()

          if (matching.size == 1) {
            board[x][y] = matching.first().key
            changed = true
          }


        }
      }

//      board.joinToString("\r\n") { it.joinToString(" ") }.println()
//      println("---")

      if (!changed) break
    }

    return board
  }

  fun boardPrintingTime(board: List<List<String>>): Long {
    return board.indices.sumOf { x ->
      board.first().indices.sumOf { y ->
        if (board[x][y] !in traces.keys) return@sumOf 0L

        val base = when (board[x][y]) {
          "|" -> 2
          "-" -> 3
          "F" -> 5
          "7" -> 7
          "L" -> 11
          "J" -> 13
          else -> 0
        }.toLong()

        val timeFactor = (1L + x + (1000L * y))

        return@sumOf base * timeFactor
      }
    }
  }

  fun part1(input: List<String>): Long {
    val initialBoard = input.map { it.toList().map { it.toString() }.toMutableList() }.toMutableList()

    val boardAfterNaiveSolve = naiveSolve(initialBoard)

//    boardAfterNaiveSolve.joinToString("\r\n") { it.joinToString(" ") }.println()
//    println("---")

    val printingTime = boardPrintingTime(boardAfterNaiveSolve)

//    printingTime.println()

    return printingTime
  }

  fun recursiveSolving(initialBoard: List<List<String>>): List<List<String>> {
    val board = initialBoard.map { it.toMutableList() }.toMutableList()

    val seen = mutableSetOf<Point>()
    val components = mutableListOf<Set<Point>>()



    for (x in board.indices) {
      for (y in board.first().indices) {
        val start = Point(x, y)
        if (board[x][y] != "." || start in seen) continue

        val component = mutableSetOf<Point>()
        val queue = mutableListOf<Point>(start)

        while (queue.isNotEmpty()) {
          val current = queue.removeFirst()

          if (current in component) continue
          component += current

          queue.addAll(current.neighbours().filter { board.getOrNull(it.x)?.getOrNull(it.y) == "." })
        }

        seen += component
        components += component
      }
    }



    for (component in components) {
      val results = mutableMapOf<Point, String>()

      fun dfs(current: Point): Boolean {
        if (board.getOrNull(current.x)?.getOrNull(current.y) != ".") return true

        val matching = possibleOptions(board, current.x, current.y)

//        println("$current - $matching")

        when (matching.size) {
          0 -> return false

          1 -> {
            board[current.x][current.y] = matching.first().key
            val result = current.neighbours().filter { it in component }.all { dfs(it) }
            board[current.x][current.y] = "."

            if (result) {
              results[current] = matching.first().key
            }

            return result
          }

          else -> {
            for ((key) in matching) {
              board[current.x][current.y] = key
              val result = current.neighbours().filter { it in component }.all { dfs(it) }
              board[current.x][current.y] = "."

              if (result) {
                results[current] = matching.first().key
                return true
              }
            }

            return false
          }
        }
      }

      dfs(component.first()).println()

      for ((point, value) in results) {
        board[point.x][point.y] = value
      }
    }



    board.joinToString("\r\n") { it.joinToString(" ") }.println()
    println("---")

//    while (true) {
//      var found = false
//
//      for (x in board.indices) {
//        for (y in board.first().indices) {
//          if (board[x][y] != ".") continue
//
////          found = true
//
//          val matching = possibleOptions(board, x, y)
//
//          println("$x, $y")
//          matching.println()
//
//        }
//      }
//
//
//      if (!found) break
//    }


    return board
  }


  fun part2(input: List<String>): Long {
    val initialBoard = input.map { it.toList().map { it.toString() }.toMutableList() }.toMutableList()

    val boardAfterNaiveSolve = naiveSolve(initialBoard)

    boardAfterNaiveSolve.joinToString("\r\n") { it.joinToString(" ") }.println()
    println("---")

    val finishedBoard = recursiveSolving(boardAfterNaiveSolve)

    val printingTime = boardPrintingTime(boardAfterNaiveSolve)


//    printingTime.println()

    return printingTime
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_09_test")
  val testInput2 = readInput("2026/2026_09_test_2")
  val testInput3 = readInput("2026/2026_09_test_3")
//  check(part1(testInput) == 290_521L)
//  check(part1(testInput3) == 50_104L)
//  check(part1(testInput2) == 1_853_455L)

  check(part2(testInput) == 662_985L)
//  check(part2(testInput2) == 2_663_193L)

  println("=======================")

  // 8036620203

  val input = readInput("2026/2026_09")
  check(part1(input) == 8_036_620_203L)
  part1(input).println()
  part2(input).println()
}
