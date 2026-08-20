package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.*
import kotlin.math.*

enum class BabySound(
    val title: String,
    val emoji: String,
    val description: String,
    val category: String
) {
    LAUGH("Fröhliches Lachen", "😆", "Lennards herzerwärmendes Kinderlachen", "Freude"),
    GIGGLE_TICKLE("Kitzeln & Glucksen", "🤭", "Niedliches Kichern beim Kitzeln", "Freude"),
    COO("Sanftes Gurren", "🍼", "Liebevolles 'Awoo' & Gurren", "Stimme"),
    BABBLE("Brabbeln 'Goo-Goo'", "👶", "Süßes Babybrabbeln & Plappern", "Stimme"),
    CRY("Weinen & Wimmern", "😢", "Trauriges Weinen bei Hunger oder Müdigkeit", "Bedürfnis"),
    EAT_DRINK("Schmatzen & Trinken", "🥣", "Niedliches Schmatzen & Schlucken", "Pflege"),
    YAWN("Müdes Gähnen", "🥱", "Herzhaftes Babygähnen vor dem Schlafen", "Schlaf"),
    LULLABY("Gute-Nacht Spieluhr", "🎶", "Sanfte Spieluhr-Melodie zum Einschlafen", "Schlaf"),
    WAKE_UP("Aufwach-Jubel", "☀️", "Fröhlicher Klang beim Aufwachen", "Freude"),
    BATH_SPLASH("Bade-Plätschern & Bläschen", "🛁", "Lustiges Wassergeplantsche mit Seifenblasen", "Pflege"),
    CHEER("Erfolgs-Fanfare", "🎉", "Feierlicher Jubel bei Meilensteinen", "Erfolg"),
    SNORE("Sanftes Schlummern", "💤", "Ruhiges Atmen & Schnarchen im Schlaf", "Schlaf")
}

class BabySoundManager {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val sampleRate = 44100
    
    var isMuted: Boolean = false
    var volume: Float = 0.85f

    private var currentPlayingJob: Job? = null

    fun playSound(sound: BabySound, onComplete: (() -> Unit)? = null) {
        if (isMuted) return

        currentPlayingJob?.cancel()
        currentPlayingJob = scope.launch {
            try {
                val samples = when (sound) {
                    BabySound.LAUGH -> generateBabyLaugh()
                    BabySound.GIGGLE_TICKLE -> generateTickleGiggle()
                    BabySound.COO -> generateBabyCoo()
                    BabySound.BABBLE -> generateBabyBabble()
                    BabySound.CRY -> generateBabyCry()
                    BabySound.EAT_DRINK -> generateEatingSound()
                    BabySound.YAWN -> generateYawnSound()
                    BabySound.LULLABY -> generateLullabyChime()
                    BabySound.WAKE_UP -> generateWakeUpFanfare()
                    BabySound.BATH_SPLASH -> generateBathSplash()
                    BabySound.CHEER -> generateCheerFanfare()
                    BabySound.SNORE -> generateSoftSnore()
                }

                playRawPcm(samples)
                withContext(Dispatchers.Main) {
                    onComplete?.invoke()
                }
            } catch (e: CancellationException) {
                // Expected when new sound interrupts
            } catch (e: Exception) {
                Log.e("BabySoundManager", "Error playing sound: ${sound.name}", e)
            }
        }
    }

    fun stopSound() {
        currentPlayingJob?.cancel()
    }

    private fun playRawPcm(samples: ShortArray) {
        if (samples.isEmpty() || isMuted) return

        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            audioTrack.setVolume(volume.coerceIn(0f, 1f))
            audioTrack.write(samples, 0, samples.size)
            audioTrack.play()

            val durationMs = (samples.size.toDouble() / sampleRate * 1000).toLong()
            Thread.sleep(durationMs.coerceAtLeast(50))
        } finally {
            try {
                audioTrack.stop()
                audioTrack.release()
            } catch (ignored: Exception) { }
        }
    }

    // --- PROCEDURAL ACOUSTIC SYNTHESIS ENGINES FOR CUTE BABY SOUNDS ---

    // 1. Baby Laugh: Rhythmic burst of high-pitched playful harmonic chuckles
    private fun generateBabyLaugh(): ShortArray {
        val totalDuration = 1.4
        val totalSamples = (sampleRate * totalDuration).toInt()
        val buffer = ShortArray(totalSamples)

        val burstCount = 6
        val burstDur = 0.16
        val gapDur = 0.05
        val pitches = listOf(580.0, 640.0, 720.0, 780.0, 680.0, 590.0)

        var sampleIndex = 0
        for (b in 0 until burstCount) {
            val baseFreq = pitches[b % pitches.size]
            val burstLen = (burstDur * sampleRate).toInt()

            for (i in 0 until burstLen) {
                if (sampleIndex >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val normT = t / burstDur

                // Quick attack, bouncy decay envelope
                val env = sin(normT * PI).pow(1.5)

                // Vibrato & formants (F1 + F2 harmonics for cute baby vocal timbre)
                val vibrato = sin(2 * PI * 12.0 * t) * 18.0
                val freq = baseFreq + vibrato + (normT * 40.0)

                val val1 = sin(2 * PI * freq * t)
                val val2 = 0.5 * sin(2 * PI * freq * 2.0 * t)
                val val3 = 0.25 * sin(2 * PI * freq * 3.0 * t)
                val sample = ((val1 + val2 + val3) / 1.75 * env * 28000).toInt().coerceIn(-32767, 32767)

                buffer[sampleIndex++] = sample.toShort()
            }

            // Gap between chuckles
            val gapLen = (gapDur * sampleRate).toInt()
            for (g in 0 until gapLen) {
                if (sampleIndex >= totalSamples) break
                buffer[sampleIndex++] = 0
            }
        }
        return buffer
    }

    // 2. Tickle Giggle: Rapid cheerful high-pitched giggle bursts
    private fun generateTickleGiggle(): ShortArray {
        val duration = 0.9
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        val notes = listOf(680.0, 790.0, 920.0, 840.0, 960.0, 740.0)
        val chuckles = notes.size
        val chuckDur = 0.11
        var idx = 0

        for (n in 0 until chuckles) {
            val freqBase = notes[n]
            val len = (chuckDur * sampleRate).toInt()
            for (i in 0 until len) {
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = t / chuckDur
                val env = sin(p * PI)
                val freq = freqBase + sin(2 * PI * 16.0 * t) * 25.0
                val signal = (sin(2 * PI * freq * t) + 0.4 * sin(2 * PI * freq * 2.0 * t)) * env
                buffer[idx++] = (signal * 26000).toInt().coerceIn(-32767, 32767).toShort()
            }
            // slight pause
            val pLen = (0.025 * sampleRate).toInt()
            for (p in 0 until pLen) {
                if (idx >= totalSamples) break
                buffer[idx++] = 0
            }
        }
        return buffer
    }

    // 3. Baby Coo: Soft warm vowel formant glide (e.g. "Awooo" / "Goo")
    private fun generateBabyCoo(): ShortArray {
        val duration = 1.3
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val norm = t / duration

            // Smooth bell-shaped envelope
            val env = sin(norm * PI).pow(1.8)

            // Formant pitch glide: begins at 420Hz, rises gently to 620Hz, then eases down to 500Hz
            val currentFreq = if (norm < 0.5) {
                420.0 + (norm / 0.5) * 200.0
            } else {
                620.0 - ((norm - 0.5) / 0.5) * 120.0
            }

            // Warm breathy harmonics with soft tremolo
            val tremolo = 1.0 + 0.08 * sin(2 * PI * 5.0 * t)
            val fund = sin(2 * PI * currentFreq * t)
            val formant = 0.45 * sin(2 * PI * currentFreq * 2.0 * t + 0.3)
            val warmth = 0.2 * sin(2 * PI * currentFreq * 3.0 * t + 0.6)

            val sample = ((fund + formant + warmth) / 1.65 * env * tremolo * 27000).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    // 4. Baby Babble: "Goo-Goo Gaa-Gaa" syllable bursts
    private fun generateBabyBabble(): ShortArray {
        val duration = 1.2
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        val syllables = listOf(Pair(480.0, 0.2), Pair(560.0, 0.25), Pair(620.0, 0.2), Pair(520.0, 0.3))
        var idx = 0

        for ((fBase, sylDur) in syllables) {
            val len = (sylDur * sampleRate).toInt()
            for (i in 0 until len) {
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = t / sylDur
                val env = sin(p * PI).pow(1.3)
                val f = fBase + (1.0 - p) * 60.0 + sin(2 * PI * 9.0 * t) * 15.0
                val sound = (sin(2 * PI * f * t) + 0.5 * sin(2 * PI * f * 2.0 * t) + 0.2 * sin(2 * PI * f * 3.0 * t)) * env
                buffer[idx++] = (sound / 1.7 * 27000).toInt().coerceIn(-32767, 32767).toShort()
            }
            val rest = (0.05 * sampleRate).toInt()
            for (r in 0 until rest) {
                if (idx >= totalSamples) break
                buffer[idx++] = 0
            }
        }
        return buffer
    }

    // 5. Baby Cry: Descending pitch wavers with crying sob tremolo ("Waaah!")
    private fun generateBabyCry(): ShortArray {
        val duration = 1.6
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        val wails = listOf(
            Triple(680.0, 480.0, 0.65), // 1st sob
            Triple(760.0, 520.0, 0.8)   // 2nd louder wail
        )
        var idx = 0

        for ((fStart, fEnd, wailDur) in wails) {
            val len = (wailDur * sampleRate).toInt()
            for (i in 0 until len) {
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = t / wailDur

                // Sob envelope: fast attack, shaking sustained sob, slight release
                val env = (sin(p * PI).pow(1.2)) * (0.85 + 0.15 * sin(2 * PI * 6.5 * t))
                val freq = fStart + (fEnd - fStart) * (p * p) + sin(2 * PI * 7.0 * t) * 22.0

                // Cry nasal harmonics
                val h1 = sin(2 * PI * freq * t)
                val h2 = 0.6 * sin(2 * PI * freq * 2.0 * t)
                val h3 = 0.35 * sin(2 * PI * freq * 3.0 * t)
                val h4 = 0.2 * sin(2 * PI * freq * 4.0 * t)

                val sample = ((h1 + h2 + h3 + h4) / 2.15 * env * 29000).toInt().coerceIn(-32767, 32767)
                buffer[idx++] = sample.toShort()
            }
            val pause = (0.06 * sampleRate).toInt()
            for (p in 0 until pause) {
                if (idx >= totalSamples) break
                buffer[idx++] = 0
            }
        }
        return buffer
    }

    // 6. Eating Sound: Cute gulping, slurping & smacking pops
    private fun generateEatingSound(): ShortArray {
        val duration = 1.0
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        val chews = 4
        var idx = 0
        for (c in 0 until chews) {
            val chewLen = (0.16 * sampleRate).toInt()
            for (i in 0 until chewLen) {
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = t / 0.16
                val env = sin(p * PI).pow(2.0)
                // Downward gulp pitch drop
                val freq = 450.0 - (p * 220.0)
                val pop = sin(2 * PI * freq * t) + 0.3 * (Math.random() * 2.0 - 1.0)
                buffer[idx++] = (pop * env * 24000).toInt().coerceIn(-32767, 32767).toShort()
            }
            val gap = (0.07 * sampleRate).toInt()
            for (g in 0 until gap) {
                if (idx >= totalSamples) break
                buffer[idx++] = 0
            }
        }
        return buffer
    }

    // 7. Yawn Sound: Smooth descending warm vocal sigh
    private fun generateYawnSound(): ShortArray {
        val duration = 1.4
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val p = t / duration
            val env = sin(p * PI).pow(1.6)
            val freq = 540.0 - (p * 260.0) + sin(2 * PI * 4.0 * t) * 8.0
            val sound = (sin(2 * PI * freq * t) + 0.4 * sin(2 * PI * freq * 2.0 * t) + 0.2 * (Math.random() * 2 - 1) * 0.1) * env
            buffer[i] = (sound / 1.5 * 24000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return buffer
    }

    // 8. Lullaby Chime: Sweet music box pentatonic bells (C5, E5, G5, A5, C6, G5)
    private fun generateLullabyChime(): ShortArray {
        val notes = listOf(523.25, 659.25, 783.99, 880.00, 1046.50, 783.99)
        val noteDur = 0.28
        val totalDuration = notes.size * noteDur + 0.4
        val totalSamples = (sampleRate * totalDuration).toInt()
        val buffer = ShortArray(totalSamples)

        var idx = 0
        for (freq in notes) {
            val len = (noteDur * sampleRate).toInt()
            for (i in 0 until len) {
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = t / noteDur
                // Bell envelope (instant attack, exponential metallic decay)
                val env = exp(-p * 3.5)
                val bell = sin(2 * PI * freq * t) + 0.45 * sin(2 * PI * freq * 2.76 * t) * exp(-p * 4.5)
                buffer[idx++] = (bell * env * 23000).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return buffer
    }

    // 9. Wake Up Fanfare: Joyful ascending morning melody
    private fun generateWakeUpFanfare(): ShortArray {
        val notes = listOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
        val noteDur = 0.18
        val totalDuration = notes.size * noteDur + 0.3
        val totalSamples = (sampleRate * totalDuration).toInt()
        val buffer = ShortArray(totalSamples)

        var idx = 0
        for ((nIndex, freq) in notes.withIndex()) {
            val curDur = if (nIndex == notes.size - 1) 0.35 else noteDur
            val len = (curDur * sampleRate).toInt()
            for (i in 0 until len) {
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val p = t / curDur
                val env = sin(p * PI).pow(1.1)
                val signal = sin(2 * PI * freq * t) + 0.3 * sin(2 * PI * freq * 2.0 * t)
                buffer[idx++] = (signal * env * 26000).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return buffer
    }

    // 10. Bath Splash: Water splash with bubbly drops
    private fun generateBathSplash(): ShortArray {
        val duration = 1.1
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val p = t / duration

            // Water noise wash
            val noise = (Math.random() * 2.0 - 1.0) * exp(-p * 4.0)
            
            // Pop bubbles dropping at intervals
            val b1 = if (t in 0.1..0.25) sin(2 * PI * (900.0 - (t - 0.1) * 3000.0) * t) * sin((t - 0.1) / 0.15 * PI) else 0.0
            val b2 = if (t in 0.3..0.48) sin(2 * PI * (1200.0 - (t - 0.3) * 3500.0) * t) * sin((t - 0.3) / 0.18 * PI) else 0.0
            val b3 = if (t in 0.55..0.75) sin(2 * PI * (800.0 - (t - 0.55) * 2500.0) * t) * sin((t - 0.55) / 0.2 * PI) else 0.0

            val sample = ((noise * 0.4 + (b1 + b2 + b3) * 0.6) * 27000).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    // 11. Cheer Fanfare: Celebratory chords and sparkles
    private fun generateCheerFanfare(): ShortArray {
        val notes = listOf(587.33, 739.99, 880.0, 1174.66) // D5, F#5, A5, D6
        val totalDuration = 0.9
        val totalSamples = (sampleRate * totalDuration).toInt()
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val p = t / totalDuration
            val env = (1.0 - p).pow(1.5)

            var chord = 0.0
            for (freq in notes) {
                chord += sin(2 * PI * freq * t)
            }
            // Sparkle high frequency
            val sparkle = 0.4 * sin(2 * PI * 2349.32 * t) * sin(2 * PI * 18.0 * t)
            val sample = ((chord / notes.size * 0.8 + sparkle * 0.2) * env * 28000).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    // 12. Soft Snore / Breathing: Warm soft sleep rhythm
    private fun generateSoftSnore(): ShortArray {
        val duration = 1.6
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val p = t / duration
            val env = sin(p * PI).pow(2.0)
            val freq = 120.0 + sin(2 * PI * 25.0 * t) * 15.0
            val breath = (sin(2 * PI * freq * t) + 0.3 * (Math.random() * 2.0 - 1.0)) * env
            buffer[i] = (breath * 19000).toInt().coerceIn(-32767, 32767).toShort()
        }
        return buffer
    }
}
