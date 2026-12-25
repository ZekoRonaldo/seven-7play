package com.seven.play7.playback

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * One place for anything that goes wrong while playing or scanning, so the UI can
 * say it in plain words instead of failing silently. Nothing here throws or logs a
 * stack trace at the user.
 */
@Singleton
class PlaybackErrors @Inject constructor() {

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages

    fun post(message: String) {
        _messages.tryEmit(message)
    }

    /** A track that will not play, said the way a person would say it. */
    fun cannotPlay(title: String) {
        post("Can't play \"$title\". The file may be damaged or no longer on the phone.")
    }
}
