package it.wizzrich.finanze.core.database.enums

enum class AccountType { CONTO_CORRENTE, CARTA, CONTANTI, RISPARMIO, ALTRO }

enum class TransactionType { USCITA, ENTRATA, TRASFERIMENTO }

enum class ExpenseKind { FISSA, VARIABILE, IMPULSIVA }

enum class RecurringFrequency { GIORNALIERA, SETTIMANALE, MENSILE, ANNUALE }

enum class BudgetPeriod { CICLO_FINANZIARIO }

enum class IncomeType { STIPENDIO, EXTRA, ALTRO }

enum class DebtType { MUTUO, FINANZIAMENTO, PRESTITO_PICCOLO, CARTA_RATEALE, ALTRO }

enum class DebtStatus { ATTIVO, ESTINTO, SOSPESO }

enum class AssetType { CONTO, RISPARMIO, INVESTIMENTO, IMMOBILE, ALTRO }

enum class HoldingKind { AZIONE, ETF, FONDO, OBBLIGAZIONE, CRYPTO, ALTRO }

enum class SavingGoalKind { FONDO_EMERGENZA, VACANZA, AUTO, ALTRO }

enum class CoachRole { UTENTE, ASSISTENTE, SISTEMA }
