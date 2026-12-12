package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.repository.CategoryRepository
import javax.inject.Inject

/** Elimina una categoria personalizzata; le categorie di sistema restano intoccabili. */
class EliminaCategoria @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(id: Long): Boolean =
        categoryRepository.eliminaNonSistema(id)
}
