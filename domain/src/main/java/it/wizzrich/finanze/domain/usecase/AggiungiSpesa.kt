package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.model.Movimento
import it.wizzrich.finanze.domain.model.TipoMovimento
import it.wizzrich.finanze.domain.model.TipoSpesa
import it.wizzrich.finanze.domain.repository.AccountRepository
import it.wizzrich.finanze.domain.repository.TransactionRepository
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * Registra un'uscita. Se [accountId] è null usa (o crea) il conto di default.
 */
class AggiungiSpesa @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(
        importoCents: Long,
        categoryId: Long?,
        data: LocalDate = LocalDate.now(),
        nota: String? = null,
        tipoSpesa: TipoSpesa = TipoSpesa.VARIABILE,
        accountId: Long? = null,
    ): Long {
        require(importoCents > 0) { "L'importo deve essere positivo" }
        val contoId = accountId ?: accountRepository.assicuratiContoDefault().id
        val ora = Instant.now()
        return transactionRepository.inserisci(
            Movimento(
                accountId = contoId,
                categoryId = categoryId,
                tipo = TipoMovimento.USCITA,
                importoCents = importoCents,
                data = data,
                nota = nota?.trim()?.takeIf { it.isNotEmpty() },
                tipoSpesa = tipoSpesa,
                creatoIl = ora,
                aggiornatoIl = ora,
            ),
        )
    }
}
