package com.itoshikonurahman.post8_271

data class Task(
    var id: String? = null,
    var title: String? = null,
    var description: String? = null,
    var date: String? = null,
    var isCompleted: Boolean = false
)