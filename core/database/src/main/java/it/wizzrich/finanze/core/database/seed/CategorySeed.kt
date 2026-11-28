package it.wizzrich.finanze.core.database.seed

import it.wizzrich.finanze.core.database.entity.CategoryEntity

/**
 * Categorie sistema seedate alla creazione del DB.
 * Gli id sono fissati per consentire parentId nelle sottocategorie.
 */
object CategorySeed {
    fun categorieSistema(): List<CategoryEntity> {
        // Parent (id 1..13), children dopo
        val parents = listOf(
            CategoryEntity(id = 1, nome = "Casa", perUscite = true, perEntrate = false, sistema = true, ordine = 1, icona = "home"),
            CategoryEntity(id = 2, nome = "Bollette", perUscite = true, perEntrate = false, sistema = true, ordine = 2, icona = "bolt"),
            CategoryEntity(id = 3, nome = "Auto/Trasporti", perUscite = true, perEntrate = false, sistema = true, ordine = 3, icona = "directions_car"),
            CategoryEntity(id = 4, nome = "Cibo", perUscite = true, perEntrate = false, sistema = true, ordine = 4, icona = "restaurant"),
            CategoryEntity(id = 5, nome = "Spesa", perUscite = true, perEntrate = false, sistema = true, ordine = 5, icona = "shopping_cart"),
            CategoryEntity(id = 6, nome = "Ristoranti", perUscite = true, perEntrate = false, sistema = true, ordine = 6, icona = "local_dining"),
            CategoryEntity(id = 7, nome = "Svago", perUscite = true, perEntrate = false, sistema = true, ordine = 7, icona = "sports_esports"),
            CategoryEntity(id = 8, nome = "Abbonamenti", perUscite = true, perEntrate = false, sistema = true, ordine = 8, icona = "subscriptions"),
            CategoryEntity(id = 9, nome = "Salute", perUscite = true, perEntrate = false, sistema = true, ordine = 9, icona = "health_and_safety"),
            CategoryEntity(id = 10, nome = "Famiglia", perUscite = true, perEntrate = false, sistema = true, ordine = 10, icona = "family_restroom"),
            CategoryEntity(id = 11, nome = "Risparmio", perUscite = true, perEntrate = false, sistema = true, ordine = 11, icona = "savings"),
            CategoryEntity(id = 12, nome = "Stipendio", perUscite = false, perEntrate = true, sistema = true, ordine = 12, icona = "payments"),
            CategoryEntity(id = 13, nome = "Extra", perUscite = false, perEntrate = true, sistema = true, ordine = 13, icona = "add_card"),
        )
        val children = listOf(
            CategoryEntity(id = 101, nome = "Affitto/Mutuo", parentId = 1, perUscite = true, sistema = true, ordine = 1, icona = "apartment"),
            CategoryEntity(id = 102, nome = "Manutenzione", parentId = 1, perUscite = true, sistema = true, ordine = 2, icona = "build"),
            CategoryEntity(id = 103, nome = "Carburante", parentId = 3, perUscite = true, sistema = true, ordine = 1, icona = "local_gas_station"),
            CategoryEntity(id = 104, nome = "Mezzi pubblici", parentId = 3, perUscite = true, sistema = true, ordine = 2, icona = "directions_bus"),
            CategoryEntity(id = 105, nome = "Supermercato", parentId = 4, perUscite = true, sistema = true, ordine = 1, icona = "store"),
            CategoryEntity(id = 106, nome = "Bar/Caffè", parentId = 4, perUscite = true, sistema = true, ordine = 2, icona = "coffee"),
        )
        return parents + children
    }
}
