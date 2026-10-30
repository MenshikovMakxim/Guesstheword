package com.example.guesstheword


val String.normalizedWord: String
    get() = uppercase()

fun <T> containsDuplicate(values: List<T>): Boolean {
    return values.toSet().size != values.size
}

