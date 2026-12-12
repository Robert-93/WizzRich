package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.repository.CategoryRepository
import javax.inject.Inject

/** Crea una categoria personalizzata (non di sistema). */
class AggiungiCategoria @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(
        nome: String,
        parentId: Long? = null,
        perUscite: Boolean = true,
        perEntrate: Boolean = false,
    ): Long {
        val pulito = nome.trim()
        require(pulito.isNotEmpty()) { "Il nome categoria è obbligatorio" }
        return categoryRepository.inserisci(
            Categoria(
                nome = pulito,
                parentId = parentId,
                perUscite = perUscite,
                perEntrate = perEntrate,
                sistema = false,
            ),
        )
    }
}
