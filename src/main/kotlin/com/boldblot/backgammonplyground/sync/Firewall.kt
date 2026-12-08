package com.boldblot.backgammonplyground.sync

import java.io.File
import java.util.concurrent.TimeUnit

/**
 * The command that lets the phone in, when this computer's firewall looks like it blocks [port]; null when it does
 * not, or cannot be told (reading its state needs no root; testing it is not possible from this computer).
 */
object Firewall {
    fun command(port: Int): String? = ufw(port) ?: firewalld(port)

    private fun ufw(port: Int): String? {
        val on = runCatching { File("/etc/ufw/ufw.conf").readLines().any { it.trim().equals("ENABLED=yes", true) } }.getOrDefault(false)
        return if (on) "sudo ufw allow $port/tcp" else null
    }

    private fun firewalld(port: Int): String? {
        fun ask(vararg args: String): String? = runCatching {
            val p = ProcessBuilder("firewall-cmd", *args).redirectErrorStream(true).start()
            if (!p.waitFor(3, TimeUnit.SECONDS)) {
                p.destroy()
                return null
            }
            p.inputStream.bufferedReader().readText().trim()
        }.getOrNull()
        if (ask("--state") != "running" || ask("--query-port=$port/tcp") != "no") return null
        return "sudo firewall-cmd --permanent --add-port=$port/tcp && sudo firewall-cmd --reload"
    }
}
