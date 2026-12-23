package com.example.f1project.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

data class UiError(@param:StringRes val resource: Int, val first: String = "", val second: String = "") {
    @Composable fun text() = stringResource(resource, first, second)
}
