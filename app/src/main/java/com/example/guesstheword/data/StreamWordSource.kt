package com.example.guesstheword.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream

class StreamWordSource(
    private val streamProvider: () -> InputStream
) : WordSource {

    // Зручний додатковий конструктор для звичайного File
    constructor(file: File) : this({ file.inputStream() })

    override suspend fun loadWords(): List<String> = withContext(Dispatchers.IO) {
        streamProvider().bufferedReader(Charsets.UTF_8).use { reader ->
            reader.readLines()
        }
    }
}