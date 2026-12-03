package com.nexmedia.keyboard.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Low-latency synthesized sound engine for tactile key feedback.
 * Produces genuinely distinct audio profiles for "soft", "click", "type", and "bubble".
 */
object KeySoundEngine {

    private var soundPool: SoundPool? = null
    private val soundIds = HashMap<String, Int>()
    private val loadedSet = HashSet<Int>()
    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized && soundPool != null) return
        synchronized(this) {
            if (initialized && soundPool != null) return
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build()
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) loadedSet.add(sampleId)
            }
            soundPool = pool

            val dir = File(context.applicationContext.cacheDir, "nex_sounds").apply { mkdirs() }
            val profiles = listOf("soft", "click", "type", "bubble")
            profiles.forEach { effect ->
                val wavFile = File(dir, "key_$effect.wav")
                writeWav(wavFile, synthesizeProfile(effect))
                val sid = pool.load(wavFile.absolutePath, 1)
                soundIds[effect] = sid
            }
            initialized = true
        }
    }

    fun play(context: Context, effect: String, volumePct: Int) {
        val vol = (volumePct.coerceIn(0, 100) / 100f)
        if (vol <= 0f) return
        init(context)
        val pool = soundPool ?: return
        val key = if (soundIds.containsKey(effect)) effect else "soft"
        val sid = soundIds[key] ?: return
        if (loadedSet.contains(sid)) {
            pool.play(sid, vol, vol, 1, 0, 1.0f)
        }
    }

    private fun synthesizeProfile(effect: String): ShortArray {
        val sampleRate = 22050
        return when (effect) {
            "click" -> {
                // Sharp mechanical tactile switch click (dual impulse + crisp body)
                val n = (sampleRate * 0.026).toInt()
                val rng = Random(42)
                ShortArray(n) { i ->
                    val t = i.toDouble() / sampleRate
                    val env1 = exp(-t * 360.0)
                    val snap = sin(2.0 * PI * 2150.0 * t) * exp(-t * 480.0)
                    val body = sin(2.0 * PI * 540.0 * t) * env1
                    val click2 = if (i in (sampleRate * 0.009).toInt()..(sampleRate * 0.015).toInt()) {
                        sin(2.0 * PI * 1450.0 * t) * 0.55
                    } else 0.0
                    val grit = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 520.0) * 0.35
                    ((snap * 0.55 + body * 0.40 + click2 + grit) * 28000.0).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            "type" -> {
                // Classic typewriter strike: punchy noise burst + resonant clack
                val n = (sampleRate * 0.042).toInt()
                val rng = Random(99)
                var phase = 0.0
                ShortArray(n) { i ->
                    val t = i.toDouble() / sampleRate
                    val freq = 820.0 - 590.0 * (i.toDouble() / n)
                    phase += 2.0 * PI * freq / sampleRate
                    val clack = sin(phase) * exp(-t * 145.0)
                    val strike = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 240.0)
                    ((clack * 0.58 + strike * 0.52) * 29000.0).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            "bubble" -> {
                // Upward water-drop / bubbly pop
                val n = (sampleRate * 0.036).toInt()
                var phase = 0.0
                ShortArray(n) { i ->
                    val t = i.toDouble() / sampleRate
                    val prog = i.toDouble() / n
                    val freq = 360.0 + 620.0 * prog * prog
                    phase += 2.0 * PI * freq / sampleRate
                    val attack = (i / (sampleRate * 0.002)).coerceAtMost(1.0)
                    val env = attack * exp(-t * 115.0)
                    (sin(phase) * env * 27000.0).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            else -> {
                // "soft" -> Warm damped thock
                val n = (sampleRate * 0.032).toInt()
                var phase = 0.0
                ShortArray(n) { i ->
                    val t = i.toDouble() / sampleRate
                    val freq = 240.0 - 145.0 * (i.toDouble() / n)
                    phase += 2.0 * PI * freq / sampleRate
                    val attack = (i / (sampleRate * 0.0025)).coerceAtMost(1.0)
                    val env = attack * exp(-t * 135.0)
                    val thock = sin(phase) + 0.25 * sin(phase * 2.0)
                    (thock * env * 24000.0).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
        }
    }

    private fun writeWav(file: File, pcm: ShortArray) {
        val sampleRate = 22050
        val dataSize = pcm.size * 2
        val totalSize = 36 + dataSize
        val header = ByteArray(44)
        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte(); header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        writeIntLE(header, 4, totalSize)
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte(); header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte(); header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        writeIntLE(header, 16, 16) // PCM chunk size
        writeShortLE(header, 20, 1) // PCM format
        writeShortLE(header, 22, 1) // Mono
        writeIntLE(header, 24, sampleRate)
        writeIntLE(header, 28, sampleRate * 2)
        writeShortLE(header, 32, 2)
        writeShortLE(header, 34, 16)
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte(); header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        writeIntLE(header, 40, dataSize)

        val pcmBytes = ByteArray(dataSize)
        for (i in pcm.indices) {
            val s = pcm[i].toInt()
            pcmBytes[i * 2] = (s and 0xFF).toByte()
            pcmBytes[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
        }
        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes)
        }
    }

    private fun writeIntLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value shr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value shr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }
}
