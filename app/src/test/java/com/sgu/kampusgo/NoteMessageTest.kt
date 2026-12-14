package com.sgu.kampusgo

import org.junit.Assert.assertEquals
import org.junit.Test

class NoteMessageTest {

    @Test
    fun blankTitleUsesAFallback() {
        assertEquals("Saved a note", savedNoteTitle(" "))
    }

    @Test
    fun titleIsKept() {
        assertEquals("Saved: Lab", savedNoteTitle(" Lab "))
    }
}
