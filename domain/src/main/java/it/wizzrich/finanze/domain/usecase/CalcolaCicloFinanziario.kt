package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import java.time.LocalDate
import javax.inject.Inject

class CalcolaCicloFinanziario @Inject constructor() {
    operator fun invoke(
        paydayDay: Int,
        riferimento: LocalDate = LocalDate.now(),
    ): FinancialCycle = FinancialCycle.of(riferimento, paydayDay)
}
