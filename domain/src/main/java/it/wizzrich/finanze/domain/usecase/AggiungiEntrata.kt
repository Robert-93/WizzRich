package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.domain.model.Entrata
import it.wizzrich.finanze.domain.model.Movimento
import it.wizzrich.finanze.domain.model.TipoEntrata
import it.wizzrich.finanze.domain.model.TipoMovimento
import it.wizzrich.finanze.domain.repository.AccountRepository
import it.wizzrich.finanze.domain.repository.IncomeRepository
import it.wizzrich.finanze.domain.repository.SettingsRepository
import it.wizzrich.finanze.domain.repository.TransactionRepository
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * Registra un'entrata (stipendio/extra) e il relativo movimento ENTRATA.
 */
class AggiungiEntrata @Inject constructor(
    private val incomeRepository: IncomeRepository,
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(
        importoCents: Long,
        tipo: TipoEntrata,
        dataAccredito: LocalDate = LocalDate.now(),
        nota: String? = null,
        accountId: Long? = null,
        categoryId: Long? = null,
    ): Long {
        require(importoCents > 0) { "L'importo deve essere positivo" }
        val contoId = accountId ?: accountRepository.assicuratiContoDefault().id
        val payday = settingsRepository.getImpostazioni().paydayDay
        val ciclo = FinancialCycle.of(dataAccredito, payday)
        val ora = Instant.now()

        val transactionId = transactionRepository.inserisci(
            Movimento(
                accountId = contoId,
                categoryId = categoryId,
                tipo = TipoMovimento.ENTRATA,
                importoCents = importoCents,
                data = dataAccredito,
                nota = nota?.trim()?.takeIf { it.isNotEmpty() },
                creatoIl = ora,
                aggiornatoIl = ora,
            ),
        )

        return incomeRepository.inserisci(
            Entrata(
                accountId = contoId,
                tipo = tipo,
                importoCents = importoCents,
                dataAccredito = dataAccredito,
                cicloInizio = ciclo.inizio,
                nota = nota?.trim()?.takeIf { it.isNotEmpty() },
                transactionId = transactionId,
                creatoIl = ora,
                aggiornatoIl = ora,
            ),
        )
    }
}
