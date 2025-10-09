package com.deathunter.sudoku

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

class SoundEffects {
    private lateinit var soundPool: SoundPool

    fun initSoundPool(context: Context) {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(audioAttributes)
            .build()

        initSoundEffects(soundPool, context)
    }

    fun play(
        effect: Int,
        leftVolume: Float = 1f,
        rightVolume: Float = 1f,
        priority: Int = 1,
        loop: Int = 0,
        rate: Float = 1f
    ) {
        soundPool.play(effect, leftVolume, rightVolume, priority, loop, rate)
    }

    companion object {
        var SLOT_CLICK_SFX: Int = 0
            private set
        var NEW_GAME_SFX: Int = 0
            private set
        var GAME_WON_SFX: Int = 0
            private set

        private fun initSoundEffects(soundPool: SoundPool, context: Context) {
            SLOT_CLICK_SFX = soundPool.load(context, R.raw.fill_slot_1, 1)
            NEW_GAME_SFX = soundPool.load(context, R.raw.new_game, 1)
            GAME_WON_SFX = soundPool.load(context, R.raw.game_won, 1)
        }
    }
}
