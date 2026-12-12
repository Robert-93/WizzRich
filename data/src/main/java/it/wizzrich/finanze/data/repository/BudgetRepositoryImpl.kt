package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.database.dao.BudgetDao
import it.wizzrich.finanze.data.mapper.toDomain
import it.wizzrich.finanze.data.mapper.toEntity
import it.wizzrich.finanze.domain.model.Budget
import it.wizzrich.finanze.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
) : BudgetRepository {
    override fun osservaNelCiclo(cicloInizio: LocalDate): Flow<List<Budget>> =
        budgetDao.osservaNelCiclo(cicloInizio).map { list -> list.map { it.toDomain() } }

    override suspend fun getPerCategoriaNelCiclo(categoryId: Long, cicloInizio: LocalDate): Budget? =
        budgetDao.getPerCategoriaNelCiclo(categoryId, cicloInizio)?.toDomain()

    override suspend fun upsert(budget: Budget): Long {
        val now = Instant.now()
        val categoryId = budget.categoryId
        if (categoryId != null) {
            val esistente = budgetDao.getPerCategoriaNelCiclo(categoryId, budget.cicloInizio)
            if (esistente != null) {
                budgetDao.update(
                    budget.toEntity(
                        id = esistente.id,
                        creatoIl = esistente.creatoIl,
                        aggiornatoIl = now,
                    ),
                )
                return esistente.id
            }
        }
        return budgetDao.insert(budget.toEntity(aggiornatoIl = now))
    }

    override suspend fun elimina(id: Long) {
        budgetDao.deleteById(id)
    }
}
