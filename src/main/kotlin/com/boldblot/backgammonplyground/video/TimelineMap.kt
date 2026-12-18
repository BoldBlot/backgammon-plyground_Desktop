package com.boldblot.backgammonplyground.video

import com.boldblot.backgammonplyground.core.Stamp

/**
 * A recording in several files seen as one timeline, without joining the files: the files stay as they are, and this maps
 * a moment counted from the start of the first file ("global" milliseconds) to a [Stamp] (file, milliseconds in that file)
 * and back. [durationsMs] are the lengths of the files, in the order of Transcript.files and VideoPlayer.setFiles.
 */
class TimelineMap(durationsMs: List<Long>) {
    private val lengths = durationsMs.map { it.coerceAtLeast(0) }

    /** Where each file starts on the timeline. */
    private val starts: List<Long> = lengths.runningFold(0L) { sum, d -> sum + d }.dropLast(1)

    val fileCount: Int get() = lengths.size
    val totalMs: Long get() = lengths.sum()

    fun lengthOf(file: Int): Long = lengths[file]
    fun startOf(file: Int): Long = starts[file]

    /** The timeline's position of [at]; a position past its file's end counts as the end of that file. */
    fun toGlobal(at: Stamp): Long {
        require(at.file in lengths.indices) { "no file ${at.file}" }
        return starts[at.file] + at.ms.coerceIn(0, lengths[at.file])
    }

    /**
     * The file and place of [globalMs] (before 0: the start, past the end: the end of the last file). On the boundary of two
     * files it is the start of the later one. Files of no length are passed over. With no files: file 0, 0 ms.
     */
    fun toStamp(globalMs: Long): Stamp {
        if (lengths.isEmpty()) return Stamp(0, 0)
        if (globalMs <= 0) return Stamp(firstWithLength(), 0)
        if (globalMs >= totalMs) return Stamp(lastWithLength(), lengths[lastWithLength()])
        // The last file starting at or before it, among those with a length.
        var file = 0
        for (i in lengths.indices) if (lengths[i] > 0 && starts[i] <= globalMs) file = i
        return Stamp(file, globalMs - starts[file])
    }

    /** [at] moved by [deltaMs] on the timeline, across the boundaries of files, and kept inside the recording. */
    fun shift(at: Stamp, deltaMs: Long): Stamp = toStamp(toGlobal(at) + deltaMs)

    /** The milliseconds from [from] to [to] on the timeline (negative when [to] is earlier). */
    fun between(from: Stamp, to: Stamp): Long = toGlobal(to) - toGlobal(from)

    private fun firstWithLength() = lengths.indexOfFirst { it > 0 }.coerceAtLeast(0)
    private fun lastWithLength() = lengths.indexOfLast { it > 0 }.coerceAtLeast(0)
}
