package com.example.guesstheword.data

class ArrayWordSource(
    private val words: List<String>
) : WordSource {

    // Додатковий конструктор для зручного виклику: ArrayWordSource("КОТ", "ПЕС", "ЛІС")
    constructor(vararg words: String) : this(words.toList())

    override suspend fun loadWords(): List<String> = words
}