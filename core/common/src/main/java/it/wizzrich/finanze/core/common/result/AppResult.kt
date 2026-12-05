package it.wizzrich.finanze.core.common.result

/** Risultato generico per operazioni di dominio/dati. */
sealed class AppResult<out T> {
    data class Ok<T>(val value: T) : AppResult<T>()
    data class Err(val messaggio: String, val causa: Throwable? = null) : AppResult<Nothing>()

    val isOk: Boolean get() = this is Ok
    val isErr: Boolean get() = this is Err

    fun getOrNull(): T? = (this as? Ok)?.value
}

inline fun <T> runCatchingApp(blocco: () -> T): AppResult<T> =
    try {
        AppResult.Ok(blocco())
    } catch (t: Throwable) {
        AppResult.Err(t.message ?: "Errore sconosciuto", t)
    }
