package com.example.f1project.ui

import androidx.annotation.StringRes
import com.example.f1project.R
import com.example.f1project.domain.SessionKind

@get:StringRes
val SessionKind.label: Int get() = when (this) {
    SessionKind.PRACTICE_1 -> R.string.practice_1
    SessionKind.PRACTICE_2 -> R.string.practice_2
    SessionKind.PRACTICE_3 -> R.string.practice_3
    SessionKind.SPRINT_QUALIFYING -> R.string.sprint_qualifying
    SessionKind.SPRINT -> R.string.sprint
    SessionKind.QUALIFYING -> R.string.qualifying
    SessionKind.RACE -> R.string.race
}
