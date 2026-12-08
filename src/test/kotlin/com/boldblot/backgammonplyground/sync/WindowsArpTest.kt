package com.boldblot.backgammonplyground.sync

import org.junit.Assert.assertEquals
import org.junit.Test

class WindowsArpTest {
    @Test
    fun neighboursFromArpOutput() {
        val out = """

            Interface: 192.168.1.23 --- 0x7
              Internet Address      Physical Address      Type
              192.168.1.1           a4-91-b1-22-33-44     dynamic
              192.168.1.57          3c-28-6d-aa-bb-cc     dynamic
              192.168.1.255         ff-ff-ff-ff-ff-ff     static
              224.0.0.22            01-00-5e-00-00-16     static
              239.255.255.250       01-00-5e-7f-ff-fa     static

            Interfejs: 172.20.0.1 --- 0x12
              Adres internetowy     Adres fizyczny        Typ
              172.20.0.9            00-15-5d-01-02-03     dynamiczne
              192.168.1.57          3c-28-6d-aa-bb-cc     dynamiczne
        """.trimIndent()
        assertEquals(listOf("192.168.1.1", "192.168.1.57", "172.20.0.9"), windowsArpNeighbours(out))
    }
}
