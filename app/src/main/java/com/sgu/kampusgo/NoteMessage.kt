package com.sgu.kampusgo

fun savedNoteTitle(title: String): String {
    val trimmed = title.trim()
    return if (trimmed.isEmpty()) "Saved a note" else "Saved: $trimmed"
}
