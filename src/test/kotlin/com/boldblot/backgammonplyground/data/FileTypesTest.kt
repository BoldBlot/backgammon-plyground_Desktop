package com.boldblot.backgammonplyground.data

import com.boldblot.backgammonplyground.FileTypes
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileTypesTest {
    @Test fun aFileIsShownByItsExtension() {
        assertTrue(FileTypes.matches("Final.MAT", FileTypes.MATCHES))
        assertTrue(FileTypes.matches("a.b.xg", FileTypes.MATCHES))
        assertFalse(FileTypes.matches("mat", FileTypes.MATCHES))
        assertFalse(FileTypes.matches("picture.png", FileTypes.MATCHES))
        assertTrue(FileTypes.matches("anything", emptyList()))
    }
}
