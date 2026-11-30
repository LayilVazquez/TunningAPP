package com.example.tunningapp.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.tunningapp.R
import com.example.tunningapp.ui.components.ThemeSelector
import com.example.tunningapp.ui.theme.AppTheme

private val TABS = listOf(R.string.tab_tuner, R.string.tab_metronome)

/** Tuner and metronome tabs. Only the visible tab is composed, so the mic runs only on the tuner. */
@Composable
fun MainScreen(theme: AppTheme, onThemeChange: (AppTheme) -> Unit, modifier: Modifier = Modifier) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PrimaryTabRow(selectedTabIndex = tab, modifier = Modifier.weight(1f)) {
                TABS.forEachIndexed { i, label ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(stringResource(label)) })
                }
            }
            ThemeSelector(theme, onThemeChange)
        }
        when (tab) {
            0 -> TunerScreen()
            else -> MetronomeScreen()
        }
    }
}
