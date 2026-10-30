package com.example.guesstheword// Session skeleton. Apply the level-1 rules here. Do not print and do not read input.
/**
 * 1. Порівнюйте ціле слово після переведення в верхній регістр.
 * 2. Порожній рядок дає ignored з причиною The guess is empty. Нове значення гри не записується,
 * рахунок не змінюється.
 * 3. Слово, яке вже є в списку спроб, дає ignored з причиною The word has already been tried.
 * Список не росте.
 * 4.Інше слово записується як новий WordGuess: той самий секрет і список спроб із цим словом в
 * кінці. Відповідь — miss.
 * 5.Збіг із секретом дає win із кількістю збережених спроб. Рахунок сесії збільшується на один.
 * 6. restart бере нове слово з того самого списку і порожній список спроб. Рахунок зберігається.
 * 7. Секрет на екран не виводиться. Інтерфейс бачить лише secretLength.
 */
class GameSession(private val words: List<String>) {

    /** Pick one uppercased secret and start with an empty attempt list. An empty list stores an empty secret. */
    private var allWords = ArrayWordSource(words).validateWords()
    private var game: WordGuess = newGame()

    var score: Int = 0
        private set

    /** The number of letters in the secret. Do not expose the secret itself. */
    val secretLength: Int
        get() = game.secret.length

    /** True when the word list contains at least one word. */
    val hasWords: Boolean
        get() = game.secret.isNotEmpty()

    fun newGame(): WordGuess {
        val secretWord = allWords.random()
        val newGame = WordGuess(secret = secretWord, attempts = emptyList())
        return newGame
    }

    /**
     * Uppercase the input.
     * An empty word returns Ignored and does not store a new game value.
     * A word already stored returns Ignored and does not store it again.
     * Any other word replaces game with a copy that appends the word.
     * The secret returns Win and increases score by one.
     * A different word returns Miss.
     */
    fun guess(raw: String): GuessResult {
        val guess = raw.normalizedWord
        if (guess.isEmpty()) {
            return GuessResult.Ignored("The guess is empty.")
        }
        if (game.attempts.any { it.word == guess }) {
            return GuessResult.Ignored("The word has already been tried.")
        }
        if (guess == game.secret) {
            writeWin(guess)
            return GuessResult.Win(game.attempts.size)
        }
        writeMiss(guess)
        return GuessResult.Miss
    }

    fun writeWin(word: String) {
        val newAttemptRecord = AttemptRecord(word = word, isCorrect = true)
        updateGame(newAttemptRecord)
        score++
    }

    fun writeMiss(word: String) {
        val newAttemptRecord = AttemptRecord(word = word, isCorrect = false)
        updateGame(newAttemptRecord)
    }

    fun updateGame(newAttemptRecord: AttemptRecord) {
        game = game.copy(attempts = game.attempts + newAttemptRecord)
    }


    /** Replace game with a new secret from the same list and an empty attempt list. Leave score unchanged. */
    fun restart(): Unit {
        game = newGame()
    }
}
