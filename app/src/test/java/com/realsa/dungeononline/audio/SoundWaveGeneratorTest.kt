package com.realsa.dungeononline.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundWaveGeneratorTest {
    @Test
    fun everySoundCueGeneratesNonEmptyBoundedPcmSamples() {
        GameSoundCue.entries.forEach { cue ->
            val notes = SoundWaveGenerator.notesForCue(cue)
            assertTrue(notes.isNotEmpty())
            val samples = SoundWaveGenerator.synthesizePcm16(notes)
            assertTrue(samples.isNotEmpty())
            assertEquals(0, samples.first().toInt())
        }
    }
}
