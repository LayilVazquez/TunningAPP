package com.example.tunningapp.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tunningapp.R
import com.example.tunningapp.model.Instrument
import com.example.tunningapp.model.TUNINGS

/** Instrument → number of strings → tuning. [selected] and [onSelect] use indexes into [TUNINGS]. */
@Composable
fun TuningPicker(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val current = TUNINGS[selected]
    val firstOf = { instrument: Instrument, strings: Int? ->
        TUNINGS.indexOfFirst { it.instrument == instrument && (strings == null || it.strings.size == strings) }
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            Instrument.entries.forEachIndexed { i, instrument ->
                SegmentedButton(
                    selected = current.instrument == instrument,
                    onClick = { if (current.instrument != instrument) onSelect(firstOf(instrument, null)) },
                    shape = SegmentedButtonDefaults.itemShape(i, Instrument.entries.size),
                ) {
                    Text(stringResource(if (instrument == Instrument.GUITAR) R.string.guitar else R.string.bass))
                }
            }
        }

        val counts = TUNINGS.filter { it.instrument == current.instrument }.map { it.strings.size }.distinct()
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            counts.forEachIndexed { i, n ->
                SegmentedButton(
                    selected = current.strings.size == n,
                    onClick = { if (current.strings.size != n) onSelect(firstOf(current.instrument, n)) },
                    shape = SegmentedButtonDefaults.itemShape(i, counts.size),
                ) {
                    Text(pluralStringResource(R.plurals.n_strings, n, n))
                }
            }
        }

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TUNINGS.forEachIndexed { i, t ->
                if (t.instrument == current.instrument && t.strings.size == current.strings.size) {
                    FilterChip(selected = i == selected, onClick = { onSelect(i) }, label = { Text(t.name) })
                }
            }
        }
    }
}
