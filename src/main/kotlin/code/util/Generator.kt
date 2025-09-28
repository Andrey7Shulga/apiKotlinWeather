package code.util

fun getStringWithNumbers(length: Int, toBigInteger: Boolean): String =
    mutableListOf<Char>().run {
        val charList = "0123456789".toList()
        val charListWithNoZero = charList.asSequence().filter { it != '0' }.toList()
        when {
            toBigInteger -> {
                this.add(0, charListWithNoZero.random())
                for (i in 1 until length) {
                    this.add(i, charList.random())
                }
            }

            else -> {
                for (i in 0 until length) {
                    this.add(i, charList.random())
                }
            }
        }
        this.joinToString("")
    }