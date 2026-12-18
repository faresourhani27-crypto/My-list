package app.mylist

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * The short "hologram" tick played when a to-do is ticked off. It follows the phone's
 * system-sounds volume, so silent mode keeps it quiet.
 */
class DoneSound(context: Context) {
    /** How many times it has been asked to play (the screen tests read this). */
    var plays = 0
        private set

    private val pool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val sound = pool.load(context, R.raw.done_hologram, 1)

    fun play() {
        plays++
        pool.play(sound, 0.8f, 0.8f, 1, 0, 1f)
    }

    fun release() = pool.release()
}
