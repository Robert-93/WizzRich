package it.wizzrich.finanze.feature.transactions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.repository.CategoryRepository
import it.wizzrich.finanze.domain.usecase.AggiungiCategoria
import it.wizzrich.finanze.domain.usecase.EliminaCategoria
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategorieUiState(
    val categorie: List<Categoria> = emptyList(),
    val nuovoNome: String = "",
    val messaggio: String? = null,
)

@HiltViewModel
class CategorieViewModel @Inject constructor(
    categoryRepository: CategoryRepository,
    private val aggiungiCategoria: AggiungiCategoria,
    private val eliminaCategoria: EliminaCategoria,
) : ViewModel() {

    private val form = MutableStateFlow(Pair("", null as String?))

    val state: StateFlow<CategorieUiState> = combine(
        categoryRepository.osservaCategorie(),
        form,
    ) { categorie, (nome, msg) ->
        CategorieUiState(
            categorie = categorie.filter { it.parentId == null },
            nuovoNome = nome,
            messaggio = msg,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        CategorieUiState(),
    )

    fun aggiornaNome(testo: String) {
        form.update { testo to null }
    }

    fun aggiungi() {
        val nome = form.value.first
        viewModelScope.launch {
            runCatching { aggiungiCategoria(nome = nome, perUscite = true) }
                .onSuccess { form.update { "" to "Categoria aggiunta" } }
                .onFailure { e -> form.update { nome to (e.message ?: "Errore") } }
        }
    }

    fun elimina(id: Long) {
        viewModelScope.launch {
            val ok = eliminaCategoria(id)
            form.update { it.first to if (ok) "Categoria eliminata" else "Non eliminabile (sistema)" }
        }
    }
}
