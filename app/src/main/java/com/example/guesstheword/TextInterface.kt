package com.example.guesstheword

// Text interface skeleton. Call the session, then print. Do not put game rules here.

/** "Move ignored: …", "Try again", or "Won in N attempts". */
fun message(result: GuessResult): String {
    return when (result) {
        is GuessResult.Ignored -> "Move ignored: ${result.reason}"
        GuessResult.Miss -> "Try again"
        is GuessResult.Win -> "Won in ${result.attempts} attempts"
    }
}

class TextInterface(private val session: GameSession) {

    private var roundWon = false

    fun run(): Unit {
        if (!session.hasWords) {
            println("The word list is empty")
            return
        }

        println("=== WORD GUESS GAME ===")
        println("Commands: type a word to guess, 'restart' for a new word, 'quit' to exit.")
        println("Secret word length: ${session.secretLength}")

        while (true) {
            print("> ")
            val line = readlnOrNull() ?: break
            val trimmed = line.trim()

            val keepGoing = handle(trimmed)
            if (!keepGoing) {
                break
            }
        }
    }

    fun handle(command: String): Boolean {
        return when {
            command.equals("quit", ignoreCase = true) -> {
                false
            }
            command.equals("restart", ignoreCase = true) -> {
                session.restart()
                roundWon = false
                println("Game restarted. New secret word length: ${session.secretLength}")
                true
            }
            roundWon -> {
                println("The round is already won. Type 'restart' to play again.")
                true
            }
            else -> {
                val result = session.guess(command)
                println(message(result))

                if (result is GuessResult.Win) {
                    roundWon = true
                    println("Current score: ${session.score}")
                }
                true
            }
        }
    }
}

fun main() {
    val words = listOf("CODE", "SWIFT", "FOREST", "HOUSE", "PLANE")
    val session = GameSession(words)
    TextInterface(session).run()
}

// 1. Дає змогу користувачу вгадувати слово, вводячи його через консоль.
// 2. Після кожної спроби виводить повідомлення про результат (ігнорування ходу, спроба ще раз, виграш).
// 3. Дозволяє користувачу перезапустити гру або вийти з неї.
// 4. Підтримує підрахунок спроб і відображає поточний рахунок після виграшу.
// 5. Виводить довжину секретного слова на початку гри та після перезапуску.