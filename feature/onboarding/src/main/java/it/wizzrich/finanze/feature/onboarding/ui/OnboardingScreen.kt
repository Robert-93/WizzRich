package it.wizzrich.finanze.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.wizzrich.finanze.domain.model.TipoConto
import it.wizzrich.finanze.domain.model.TipoDebito
import it.wizzrich.finanze.feature.onboarding.viewmodel.OnboardingUiState
import it.wizzrich.finanze.feature.onboarding.viewmodel.OnboardingViewModel

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.terminato) {
        if (state.terminato) onFinished()
    }
    OnboardingScreen(
        state = state,
        onPayday = viewModel::aggiornaPayday,
        onStipendio = viewModel::aggiornaStipendio,
        onNomeConto = viewModel::aggiornaNomeConto,
        onTipoConto = viewModel::aggiornaTipoConto,
        onAggiungiConto = viewModel::aggiungiConto,
        onNomeDebito = viewModel::aggiornaNomeDebito,
        onTipoDebito = viewModel::aggiornaTipoDebito,
        onResiduo = viewModel::aggiornaResiduo,
        onRata = viewModel::aggiornaRata,
        onGiornoAddebito = viewModel::aggiornaGiornoAddebito,
        onAggiungiDebito = viewModel::aggiungiDebito,
        onNomeObiettivo = viewModel::aggiornaNomeObiettivo,
        onObiettivoImporto = viewModel::aggiornaObiettivoImporto,
        onAvanti = viewModel::avanti,
        onIndietro = viewModel::indietro,
        onSalta = viewModel::salta,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onPayday: (String) -> Unit,
    onStipendio: (String) -> Unit,
    onNomeConto: (String) -> Unit,
    onTipoConto: (TipoConto) -> Unit,
    onAggiungiConto: () -> Unit,
    onNomeDebito: (String) -> Unit,
    onTipoDebito: (TipoDebito) -> Unit,
    onResiduo: (String) -> Unit,
    onRata: (String) -> Unit,
    onGiornoAddebito: (String) -> Unit,
    onAggiungiDebito: () -> Unit,
    onNomeObiettivo: (String) -> Unit,
    onObiettivoImporto: (String) -> Unit,
    onAvanti: () -> Unit,
    onIndietro: () -> Unit,
    onSalta: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Benvenuto in WizzRich", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Configurazione rapida (circa 2 minuti). Puoi saltare e completare dopo.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinearProgressIndicator(
            progress = { (state.step + 1) / 4f },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Passo ${state.step + 1} di 4", style = MaterialTheme.typography.labelLarge)

        when (state.step) {
            0 -> {
                Text("Giorno di accredito stipendio", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = state.paydayTesto,
                    onValueChange = onPayday,
                    label = { Text("Giorno (1–28)") },
                    supportingText = { Text("Solo giorni 1–28, per evitare mesi corti") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.stipendioTesto,
                    onValueChange = onStipendio,
                    label = { Text("Stipendio medio stimato (€)") },
                    supportingText = { Text("Solo stima in Impostazioni, niente entrata fittizia") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            1 -> {
                Text("I tuoi conti e carte", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = state.nomeConto,
                    onValueChange = onNomeConto,
                    label = { Text("Nome conto") },
                    modifier = Modifier.fillMaxWidth(),
                )
                TipoContoDropdown(state.tipoConto, onTipoConto)
                OutlinedButton(onClick = onAggiungiConto, modifier = Modifier.fillMaxWidth()) {
                    Text("Aggiungi conto")
                }
                state.conti.forEach { c ->
                    Text("• ${c.nome} (${c.tipo.name.lowercase().replace('_', ' ')})")
                }
            }
            2 -> {
                Text("Mutuo e finanziamenti (opzionale)", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = state.nomeDebito,
                    onValueChange = onNomeDebito,
                    label = { Text("Nome") },
                    modifier = Modifier.fillMaxWidth(),
                )
                TipoDebitoDropdown(state.tipoDebito, onTipoDebito)
                OutlinedTextField(
                    value = state.residuoTesto,
                    onValueChange = onResiduo,
                    label = { Text("Residuo (€)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.rataTesto,
                    onValueChange = onRata,
                    label = { Text("Rata (€)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.giornoAddebitoTesto,
                    onValueChange = onGiornoAddebito,
                    label = { Text("Giorno addebito (1–28)") },
                    supportingText = { Text("Giorno del mese in cui viene addebitata la rata") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(onClick = onAggiungiDebito, modifier = Modifier.fillMaxWidth()) {
                    Text("Aggiungi debito")
                }
                state.debiti.forEach { d ->
                    Text("• ${d.nome}")
                }
            }
            3 -> {
                Text("Obiettivo principale", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = state.nomeObiettivo,
                    onValueChange = onNomeObiettivo,
                    label = { Text("Nome obiettivo") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.obiettivoTesto,
                    onValueChange = onObiettivoImporto,
                    label = { Text("Importo target (€, opzionale)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        state.errore?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (state.step > 0) {
                TextButton(onClick = onIndietro, enabled = !state.salvando) { Text("Indietro") }
            } else {
                TextButton(onClick = onSalta, enabled = !state.salvando) { Text("Salta") }
            }
            Button(onClick = onAvanti, enabled = !state.salvando) {
                Text(if (state.step == 3) "Completa" else "Avanti")
            }
        }
        if (state.step > 0) {
            TextButton(onClick = onSalta, enabled = !state.salvando, modifier = Modifier.fillMaxWidth()) {
                Text("Salta e vai alla Home")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TipoContoDropdown(selected: TipoConto, onSelect: (TipoConto) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.name.lowercase().replace('_', ' '),
            onValueChange = {},
            readOnly = true,
            label = { Text("Tipo") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            TipoConto.entries.forEach { tipo ->
                DropdownMenuItem(
                    text = { Text(tipo.name.lowercase().replace('_', ' ')) },
                    onClick = {
                        onSelect(tipo)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TipoDebitoDropdown(selected: TipoDebito, onSelect: (TipoDebito) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.name.lowercase().replace('_', ' '),
            onValueChange = {},
            readOnly = true,
            label = { Text("Tipo debito") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            TipoDebito.entries.forEach { tipo ->
                DropdownMenuItem(
                    text = { Text(tipo.name.lowercase().replace('_', ' ')) },
                    onClick = {
                        onSelect(tipo)
                        expanded = false
                    },
                )
            }
        }
    }
}
