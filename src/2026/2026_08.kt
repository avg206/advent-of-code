import kotlin.math.ceil
import kotlin.math.sqrt

fun main() {
  fun stepForPosition(p: Long, seed: Int) = ceil((-1.0 + sqrt(1.0 + 8.0 * (p - seed).toDouble())) / 2.0).toLong()
  fun stepLength(step: Long, seed: Int) =
    seed.toLong() + (((2.0 + (step.toDouble() - 1.0)) / 2.0) * step.toDouble()).toLong()

  fun solve(input: List<String>, shift: Long = 0L): String {
    val (_, seed) = input[0].split(": ")

    val passwordStart = input[1].split(": ").last().toLong()
    val passwordLength = input[2].split(": ").last().toLong()

    fun trace(position: Long): Char {
      if ((position - 1L).toInt() in seed.indices) {
        return seed[(position - 1L).toInt()]
      }

      val step = stepForPosition(position, seed.length)
      val length = stepLength(step, seed.length)

      return trace(step + (length - position))
    }

    val password = ((passwordStart + shift) until (passwordStart + shift + passwordLength))
      .map { trace(it) }
      .joinToString("")

    return password
  }

  // test if implementation meets criteria from the description, like:
  val testInput = readInput("2026/2026_08_test")
  check(solve(testInput) == "dceacbed")
  check(solve(testInput, 100_000_000_000_000L) == "edebcaac")

  println("=======================")

  val input = readInput("2026/2026_08")
  check(solve(input) == "wwqbhmqjcgmbhjcg")
  check(solve(input, 100_000_000_000_000L) == "hjcmgwqbhjjqmgwq")
  solve(input).println()
  solve(input, 100_000_000_000_000L).println()
}
