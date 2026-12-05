package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.domain.repository.OnboardingRepository
import javax.inject.Inject

class SaltaOnboarding @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) {
    suspend operator fun invoke(paydayDay: Int = FinancialCycle.PAYDAY_DEFAULT) {
        onboardingRepository.salta(paydayDay)
    }
}
