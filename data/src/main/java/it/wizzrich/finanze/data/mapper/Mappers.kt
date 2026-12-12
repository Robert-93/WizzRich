package it.wizzrich.finanze.data.mapper

import it.wizzrich.finanze.core.database.entity.AccountEntity
import it.wizzrich.finanze.core.database.entity.BudgetEntity
import it.wizzrich.finanze.core.database.entity.CategoryEntity
import it.wizzrich.finanze.core.database.entity.DebtEntity
import it.wizzrich.finanze.core.database.entity.IncomeEntity
import it.wizzrich.finanze.core.database.entity.SavingGoalEntity
import it.wizzrich.finanze.core.database.entity.SettingsEntity
import it.wizzrich.finanze.core.database.entity.TransactionEntity
import it.wizzrich.finanze.core.database.enums.AccountType
import it.wizzrich.finanze.core.database.enums.BudgetPeriod
import it.wizzrich.finanze.core.database.enums.DebtStatus
import it.wizzrich.finanze.core.database.enums.DebtType
import it.wizzrich.finanze.core.database.enums.ExpenseKind
import it.wizzrich.finanze.core.database.enums.IncomeType
import it.wizzrich.finanze.core.database.enums.SavingGoalKind
import it.wizzrich.finanze.core.database.enums.TransactionType
import it.wizzrich.finanze.domain.model.Budget
import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.model.Conto
import it.wizzrich.finanze.domain.model.Debito
import it.wizzrich.finanze.domain.model.Entrata
import it.wizzrich.finanze.domain.model.Impostazioni
import it.wizzrich.finanze.domain.model.Movimento
import it.wizzrich.finanze.domain.model.ObiettivoRisparmio
import it.wizzrich.finanze.domain.model.StatoDebito
import it.wizzrich.finanze.domain.model.TemaPreferenza
import it.wizzrich.finanze.domain.model.TipoConto
import it.wizzrich.finanze.domain.model.TipoDebito
import it.wizzrich.finanze.domain.model.TipoEntrata
import it.wizzrich.finanze.domain.model.TipoMovimento
import it.wizzrich.finanze.domain.model.TipoObiettivo
import it.wizzrich.finanze.domain.model.TipoSpesa
import java.time.Instant

fun SettingsEntity.toDomain(): Impostazioni = Impostazioni(
    paydayDay = paydayDay,
    stipendioMedioCents = stipendioMedioCents,
    valuta = valuta,
    onboardingCompletato = onboardingCompletato,
    tema = runCatching { TemaPreferenza.valueOf(tema) }.getOrDefault(TemaPreferenza.SISTEMA),
    biometriaAbilitata = biometriaAbilitata,
    notificheMaxAlGiorno = notificheMaxAlGiorno,
    budgetMetodo = budgetMetodo,
    nomeUtente = nomeUtente,
)

fun Impostazioni.toEntity(): SettingsEntity = SettingsEntity(
    id = 1,
    paydayDay = paydayDay,
    stipendioMedioCents = stipendioMedioCents,
    valuta = valuta,
    onboardingCompletato = onboardingCompletato,
    tema = tema.name,
    biometriaAbilitata = biometriaAbilitata,
    notificheMaxAlGiorno = notificheMaxAlGiorno,
    budgetMetodo = budgetMetodo,
    nomeUtente = nomeUtente,
)

fun AccountEntity.toDomain(): Conto = Conto(
    id = id,
    nome = nome,
    tipo = TipoConto.valueOf(tipo.name),
    saldoInizialeCents = saldoInizialeCents,
    coloreHex = coloreHex,
    icona = icona,
    inclusoInNetWorth = inclusoInNetWorth,
    archiviato = archiviato,
)

fun Conto.toEntity(now: Instant = Instant.now()): AccountEntity = AccountEntity(
    id = id,
    nome = nome,
    tipo = AccountType.valueOf(tipo.name),
    saldoInizialeCents = saldoInizialeCents,
    coloreHex = coloreHex,
    icona = icona,
    inclusoInNetWorth = inclusoInNetWorth,
    archiviato = archiviato,
    creatoIl = now,
    aggiornatoIl = now,
)

fun CategoryEntity.toDomain(): Categoria = Categoria(
    id = id,
    nome = nome,
    parentId = parentId,
    icona = icona,
    coloreHex = coloreHex,
    perUscite = perUscite,
    perEntrate = perEntrate,
    sistema = sistema,
    ordine = ordine,
)

fun Categoria.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    nome = nome,
    parentId = parentId,
    icona = icona,
    coloreHex = coloreHex,
    perUscite = perUscite,
    perEntrate = perEntrate,
    sistema = sistema,
    ordine = ordine,
)

fun TransactionEntity.toDomain(): Movimento = Movimento(
    id = id,
    accountId = accountId,
    categoryId = categoryId,
    tipo = TipoMovimento.valueOf(tipo.name),
    importoCents = importoCents,
    data = data,
    nota = nota,
    tipoSpesa = expenseKind?.let { TipoSpesa.valueOf(it.name) },
    recurringRuleId = recurringRuleId,
    transferPeerId = transferPeerId,
    creatoIl = creatoIl,
    aggiornatoIl = aggiornatoIl,
)

fun Movimento.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    accountId = accountId,
    categoryId = categoryId,
    tipo = TransactionType.valueOf(tipo.name),
    importoCents = importoCents,
    data = data,
    nota = nota,
    expenseKind = tipoSpesa?.let { ExpenseKind.valueOf(it.name) },
    recurringRuleId = recurringRuleId,
    transferPeerId = transferPeerId,
    creatoIl = creatoIl,
    aggiornatoIl = aggiornatoIl,
)

fun IncomeEntity.toDomain(): Entrata = Entrata(
    id = id,
    accountId = accountId,
    tipo = TipoEntrata.valueOf(tipo.name),
    importoCents = importoCents,
    dataAccredito = dataAccredito,
    cicloInizio = cicloInizio,
    nota = nota,
    transactionId = transactionId,
    creatoIl = creatoIl,
    aggiornatoIl = aggiornatoIl,
)

fun Entrata.toEntity(): IncomeEntity = IncomeEntity(
    id = id,
    accountId = accountId,
    tipo = IncomeType.valueOf(tipo.name),
    importoCents = importoCents,
    dataAccredito = dataAccredito,
    cicloInizio = cicloInizio,
    nota = nota,
    transactionId = transactionId,
    creatoIl = creatoIl,
    aggiornatoIl = aggiornatoIl,
)

fun DebtEntity.toDomain(): Debito = Debito(
    id = id,
    nome = nome,
    tipo = TipoDebito.valueOf(tipo.name),
    banca = banca,
    importoInizialeCents = importoInizialeCents,
    residuoCents = residuoCents,
    tanBps = tanBps,
    taegBps = taegBps,
    rataCents = rataCents,
    dataInizio = dataInizio,
    dataFinePrevista = dataFinePrevista,
    giornoAddebito = giornoAddebito,
    accountAddebitoId = accountAddebitoId,
    stato = StatoDebito.valueOf(stato.name),
    note = note,
)

fun Debito.toEntity(now: Instant = Instant.now()): DebtEntity = DebtEntity(
    id = id,
    nome = nome,
    tipo = DebtType.valueOf(tipo.name),
    banca = banca,
    importoInizialeCents = importoInizialeCents,
    residuoCents = residuoCents,
    tanBps = tanBps,
    taegBps = taegBps,
    rataCents = rataCents,
    dataInizio = dataInizio,
    dataFinePrevista = dataFinePrevista,
    giornoAddebito = giornoAddebito,
    accountAddebitoId = accountAddebitoId,
    stato = DebtStatus.valueOf(stato.name),
    note = note,
    creatoIl = now,
    aggiornatoIl = now,
)

fun SavingGoalEntity.toDomain(): ObiettivoRisparmio = ObiettivoRisparmio(
    id = id,
    nome = nome,
    tipo = TipoObiettivo.valueOf(tipo.name),
    obiettivoCents = obiettivoCents,
    accumulatoCents = accumulatoCents,
    dataObiettivo = dataObiettivo,
    priorita = priorita,
    accountId = accountId,
    completato = completato,
)

fun ObiettivoRisparmio.toEntity(now: Instant = Instant.now()): SavingGoalEntity = SavingGoalEntity(
    id = id,
    nome = nome,
    tipo = SavingGoalKind.valueOf(tipo.name),
    obiettivoCents = obiettivoCents,
    accumulatoCents = accumulatoCents,
    dataObiettivo = dataObiettivo,
    priorita = priorita,
    accountId = accountId,
    completato = completato,
    creatoIl = now,
    aggiornatoIl = now,
)

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    categoryId = categoryId,
    cicloInizio = cicloInizio,
    cicloFine = cicloFine,
    limiteCents = limiteCents,
    creatoIl = creatoIl,
    aggiornatoIl = aggiornatoIl,
)

fun Budget.toEntity(
    id: Long = this.id,
    creatoIl: Instant = this.creatoIl,
    aggiornatoIl: Instant = this.aggiornatoIl,
): BudgetEntity = BudgetEntity(
    id = id,
    categoryId = categoryId,
    cicloInizio = cicloInizio,
    cicloFine = cicloFine,
    limiteCents = limiteCents,
    periodo = BudgetPeriod.CICLO_FINANZIARIO,
    creatoIl = creatoIl,
    aggiornatoIl = aggiornatoIl,
)
