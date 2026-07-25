package com.example.telegramkeyboard

import com.example.telegramkeyboard.media.VoiceEffectEngine
import com.example.telegramkeyboard.media.VoicePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class VoiceEffectEngineTest {

    private lateinit var voiceEngine: VoiceEffectEngine

    @Before
    fun setUp() {
        voiceEngine = VoiceEffectEngine()
    }

    @Test
    fun testAudioTransformationPcm() {
        val inputSamples = ShortArray(1024) { (it * 10).toShort() }
        val output = voiceEngine.processAudioFrame(inputSamples, VoicePreset.ROBOT)
        
        assertNotNull(output)
        assertEquals(inputSamples.size, output.size)
    }

    @Test
    fun testHeliumPitchShiftFactor() {
        val inputSamples = ShortArray(512) { 100 }
        val output = voiceEngine.processAudioFrame(inputSamples, VoicePreset.HELIUM)
        
        assertNotNull(output)
    }
}
