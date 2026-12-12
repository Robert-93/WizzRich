package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.database.dao.AccountDao
import it.wizzrich.finanze.domain.model.Conto
import it.wizzrich.finanze.domain.model.TipoConto
import it.wizzrich.finanze.data.mapper.toDomain
import it.wizzrich.finanze.data.mapper.toEntity
import it.wizzrich.finanze.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
) : AccountRepository {
    override fun osservaContiAttivi(): Flow<List<Conto>> =
        accountDao.osservaAttivi().map { list -> list.map { it.toDomain() } }

    override suspend fun getPrimoAttivo(): Conto? =
        accountDao.getPrimoAttivo()?.toDomain()

    override suspend fun inserisci(conto: Conto): Long =
        accountDao.insert(conto.toEntity())

    override suspend fun inserisciTutti(conti: List<Conto>): List<Long> =
        accountDao.insertAll(conti.map { it.toEntity() })

    override suspend fun assicuratiContoDefault(): Conto {
        getPrimoAttivo()?.let { return it }
        val id = inserisci(
            Conto(
                nome = "Contanti",
                tipo = TipoConto.CONTANTI,
                saldoInizialeCents = 0,
            ),
        )
        return accountDao.getById(id)?.toDomain()
            ?: Conto(id = id, nome = "Contanti", tipo = TipoConto.CONTANTI)
    }
}
