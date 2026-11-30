package com.example.tunningapp.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack

const val OUT_RATE = 44100

/** Mono float streaming output for generated sound (reference tone, metronome). */
fun streamingTrack(bufferFrames: Int): AudioTrack = AudioTrack.Builder()
    .setAudioAttributes(
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    )
    .setAudioFormat(
        AudioFormat.Builder()
            .setSampleRate(OUT_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
    )
    .setTransferMode(AudioTrack.MODE_STREAM)
    .setBufferSizeInBytes(bufferFrames * Float.SIZE_BYTES)
    .build()
