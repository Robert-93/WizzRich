package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.database.dao.CategoryDao
import it.wizzrich.finanze.data.mapper.toDomain
import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {
    override fun osservaCategorie(): Flow<List<Categoria>> =
        categoryDao.osservaTutte().map { list -> list.map { it.toDomain() } }

    override suspend fun countSistema(): Int = categoryDao.countSistema()
}
