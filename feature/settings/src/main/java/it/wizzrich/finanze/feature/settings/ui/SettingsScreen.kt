package it.wizzrich.finanze.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.model.TemaPreferenza
import it.wizzrich.finanze.feature.settings.viewmodel.SettingsUiState
import it.wizzrich.finanze.feature.settings.viewmodel.SettingsViewModel

@Composable
fun SettingsRoute(
    onRipetiOnboarding: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onSalvaPayday = viewModel::aggiornaPayday,
        onTema = viewModel::aggiornaTema,
        onRipetiOnboarding = {
            viewModel.ripetiOnboarding()
            onRipetiOnboarding()
        },
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onSalvaPayday: (Int) -> Unit,
    onTema: (TemaPreferenza) -> Unit,
    onRipetiOnboarding: () -> Unit,
) {
    var paydayTesto by remember(state.paydayDay) { mutableStateOf(state.paydayDay.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Impostazioni", style = MaterialTheme.typography.headlineMedium)

        Text("Ciclo finanziario", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = paydayTesto,
            onValueChange = { paydayTesto = it },
            label = { Text("Giorno accredito (1–28)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(
            onClick = { paydayTesto.toIntOrNull()?.let(onSalvaPayday) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Salva giorno accredito")
        }

        state.stipendioMedioCents?.let { cents ->
            Text(
                "Stipendio medio stimato: ${Money(cents).formatEuro()}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Text("Tema", style = MaterialTheme.typography.titleMedium)
        TemaPreferenza.entries.forEach { tema ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = state.tema == tema,
                        onClick = { onTema(tema) },
                        role = Role.RadioButton,
                    )
                    .padding(vertical = 4.dp),
            ) {
                RadioButton(selected = state.tema == tema, onClick = { onTema(tema) })
                Text(
                    when (tema) {
                        TemaPreferenza.SISTEMA -> "Sistema"
                        TemaPreferenza.CHIARO -> "Chiaro"
                        TemaPreferenza.SCURO -> "Scuro"
                    },
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onRipetiOnboarding, modifier = Modifier.fillMaxWidth()) {
            Text("Ripeti onboarding")
        }

        state.messaggio?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
    }
}
