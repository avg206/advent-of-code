import com.microsoft.z3.*
import helpers.point.Point

sealed interface Fact {
  data class At(val point: String, val x: Int, val y: Int) : Fact
  data class Offset(val point: String, val dx: Int, val dy: Int, val from: String) : Fact
  data class Between(val point: String, val a: String, val b: String) : Fact
}

private val AT = Regex("""(\w+) is at (-?\d+),(-?\d+)""")
private val OFFSET = Regex("""(\w+) is ([+-]\d+),([+-]\d+) from (\w+)""")
private val BETWEEN = Regex("""(\w+) is between (\w+) and (\w+)""")

fun main() {
  fun parseFacts(input: List<String>): List<Fact> {
    return input.map { line ->
      AT.matchEntire(line)?.destructured?.let { (point, x, y) ->
        return@map Fact.At(point, x.toInt(), y.toInt())
      }
      OFFSET.matchEntire(line)?.destructured?.let { (point, dx, dy, from) ->
        return@map Fact.Offset(point, dx.toInt(), dy.toInt(), from)
      }
      BETWEEN.matchEntire(line)?.destructured?.let { (point, a, b) ->
        return@map Fact.Between(point, a, b)
      }
      error("Unknow line format")
    }
  }


  fun part1(input: List<String>, target: String): Point {
    val facts = parseFacts(input)

    val memory = mutableMapOf<String, Point>()
    val graph = mutableMapOf<String, Fact>()

    facts.forEach { fact ->
      when (fact) {
        is Fact.At -> memory[fact.point] = Point(fact.x, fact.y)
        is Fact.Between -> graph[fact.point] = fact
        is Fact.Offset -> graph[fact.point] = fact
      }
    }

    fun dfs(current: String): Point {
      if (current in memory) return memory.getValue(current)

      when (val fact = graph.getValue(current)) {
        is Fact.Between -> {
          val pointA = dfs(fact.a)
          val pointB = dfs(fact.b)

          return Point(
            (pointA.x + pointB.x) / 2,
            (pointA.y + pointB.y) / 2,
          )
        }

        is Fact.Offset -> {
          return dfs(fact.from) + Point(fact.dx, fact.dy)
        }

        else -> throw Exception("Unexpected fact - $fact")
      }
    }

    return dfs(target)
  }

  fun part2(input: List<String>, target: String): Point {
    val facts = parseFacts(input)

    return Context().use { ctx ->
      val xs = mutableMapOf<String, RealExpr>()
      val ys = mutableMapOf<String, RealExpr>()

      fun x(p: String) = xs.getOrPut(p) { ctx.mkRealConst("${p}_x") }
      fun y(p: String) = ys.getOrPut(p) { ctx.mkRealConst("${p}_y") }

      fun n(v: Int) = ctx.mkReal(v)
      fun plus(a: ArithExpr<RealSort>, b: ArithExpr<RealSort>) = ctx.mkAdd(a, b)
      fun twice(a: ArithExpr<RealSort>) = ctx.mkMul(n(2), a)

      val solver = ctx.mkSolver()

      for (fact in facts) {
        when (fact) {
          is Fact.At -> {
            solver.add(ctx.mkEq(x(fact.point), n(fact.x)), ctx.mkEq(y(fact.point), n(fact.y)))
          }

          is Fact.Offset -> solver.add(
            ctx.mkEq(x(fact.point), plus(x(fact.from), n(fact.dx))),
            ctx.mkEq(y(fact.point), plus(y(fact.from), n(fact.dy))),
          )

          // X = (A + B) / 2  ⇔  2·X = A + B
          is Fact.Between -> solver.add(
            ctx.mkEq(twice(x(fact.point)), plus(x(fact.a), x(fact.b))),
            ctx.mkEq(twice(y(fact.point)), plus(y(fact.a), y(fact.b))),
          )
        }
      }

      check(solver.check() == Status.SATISFIABLE) { "System is not solvable" }

      val model = solver.model

      val tx = x(target)
      val ty = y(target)

      val vx = model.eval(tx, true) as RatNum
      val vy = model.eval(ty, true) as RatNum

      Point(vx.toString().toInt(), vy.toString().toInt())
    }
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_07_test")
  check(part1(testInput, "SHOVEL") == Point(10185, 13797))
  check(part2(testInput, "SHOVEL") == Point(10185, 13797))

  println("=======================")

  val input = readInput("2026/2026_07")
  check(part1(input, "SHOVEL") == Point(10495, 13511))
  part1(input, "SHOVEL").println()
  part2(input, "X").println()
}
