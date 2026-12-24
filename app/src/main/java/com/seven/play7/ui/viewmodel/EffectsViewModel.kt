package com.seven.play7.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.seven.play7.playback.EffectsController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EffectsViewModel @Inject constructor(
    val effects: EffectsController,
) : ViewModel()
