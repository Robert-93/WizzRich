package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.model.DatiOnboarding
import it.wizzrich.finanze.domain.repository.OnboardingRepository
import javax.inject.Inject

class CompletaOnboarding @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) {
    suspend operator fun invoke(dati: DatiOnboarding) {
        onboardingRepository.completa(dati.copy(completato = true))
    }
}
