package code.util

fun getStringWithNumbers(length: Int, toBigInteger: Boolean): String {
    fun getRandomElementFromList(list: List<Char>) = list.shuffled().random()
    val stringOfNumbers = mutableListOf<Char>()
    val charList = "0123456789".toList()
    val charListWithNoZero = charList.asSequence().filter { it != '0' }.toList()

    when {
        toBigInteger -> {
            stringOfNumbers.add(0, getRandomElementFromList(charListWithNoZero))
            for (i in 1 until length) {
                stringOfNumbers.add(i, getRandomElementFromList(charList))
            }
        }
        else -> {
            for (i in 0 until length) {
                stringOfNumbers.add(i, getRandomElementFromList(charList))
            }
        }
    }
    return stringOfNumbers.joinToString("")
//    return stringOfNumbers.map { it.toString() }.reduce {a, b -> "$a$b"} // ALTERNATIVE
}