package com.example.guesstheword.util

val String.normalizedWord: String
    get() = trim().uppercase()

fun <T> containsDuplicate(values: List<T>): Boolean = values.toSet().size != values.size
