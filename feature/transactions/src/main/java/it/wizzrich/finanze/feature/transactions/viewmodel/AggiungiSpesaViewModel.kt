package it.wizzrich.finanze.feature.transactions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.model.TipoSpesa
import it.wizzrich.finanze.domain.repository.CategoryRepository
import it.wizzrich.finanze.domain.usecase.AggiungiSpesa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AggiungiSpesaFormState(
    val importoTesto: String = "",
    val categoriaId: Long? = null,
    val tipoSpesa: TipoSpesa = TipoSpesa.VARIABILE,
    val nota: String = "",
    val errore: String? = null,
    val salvato: Boolean = false,
    val inSalvataggio: Boolean = false,
)

data class AggiungiSpesaUiState(
    val form: AggiungiSpesaFormState = AggiungiSpesaFormState(),
    val categorieUscita: List<Categoria> = emptyList(),
)

@HiltViewModel
class AggiungiSpesaViewModel @Inject constructor(
    private val aggiungiSpesa: AggiungiSpesa,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    private val form = MutableStateFlow(AggiungiSpesaFormState())

    val state: StateFlow<AggiungiSpesaUiState> = combine(
        form,
        categoryRepository.osservaCategorie(),
    ) { formState, categorie ->
        AggiungiSpesaUiState(
            form = formState,
            // Solo parent di uscita per selezione rapida (max 1 livello in UI)
            categorieUscita = categorie.filter { it.perUscite && it.parentId == null },
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        AggiungiSpesaUiState(),
    )

    fun aggiornaImporto(testo: String) {
        form.update { it.copy(importoTesto = testo, errore = null) }
    }

    fun selezionaCategoria(id: Long) {
        form.update { it.copy(categoriaId = id, errore = null) }
    }

    fun selezionaTipo(tipo: TipoSpesa) {
        form.update { it.copy(tipoSpesa = tipo) }
    }

    fun aggiornaNota(testo: String) {
        form.update { it.copy(nota = testo) }
    }

    fun salva() {
        val corrente = form.value
        if (corrente.inSalvataggio) return
        val money = Money.parseItaliano(corrente.importoTesto)
        if (money == null || money.cents <= 0) {
            form.update { it.copy(errore = "Inserisci un importo valido") }
            return
        }
        if (corrente.categoriaId == null) {
            form.update { it.copy(errore = "Scegli una categoria") }
            return
        }
        viewModelScope.launch {
            form.update { it.copy(inSalvataggio = true, errore = null) }
            runCatching {
                aggiungiSpesa(
                    importoCents = money.cents,
                    categoryId = corrente.categoriaId,
                    nota = corrente.nota,
                    tipoSpesa = corrente.tipoSpesa,
                )
            }.onSuccess {
                form.update { it.copy(inSalvataggio = false, salvato = true) }
            }.onFailure { e ->
                form.update {
                    it.copy(
                        inSalvataggio = false,
                        errore = e.message ?: "Salvataggio non riuscito",
                    )
                }
            }
        }
    }
}
