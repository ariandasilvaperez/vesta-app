package com.vesta.app.data.sample

import com.vesta.app.data.dao.InvoiceDao
import com.vesta.app.data.dao.InvoiceProductDao
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.entity.InvoiceProduct
import java.time.YearMonth

/**
 * Mete datos de demo solo si la BD está vacía.
 * Sirve para probar listas, búsqueda y el gráfico sin tener que crear 20 gastos a mano.
 */
object SampleDataSeeder {

    suspend fun seedIfEmpty(invoiceDao: InvoiceDao, productDao: InvoiceProductDao) {
        if (invoiceDao.getAll().isNotEmpty()) return

        val ym = YearMonth.now()
        val lastDay = ym.lengthOfMonth()
        val rows = mutableListOf<Pair<Invoice, List<Triple<String, Double, Double>>>>()
        var seq = 0L

        // Helper local para no repetir el mismo boilerplate en cada add
        fun add(
            day: Int,
            amount: Double,
            client: String,
            description: String?,
            products: List<Triple<String, Double, Double>> = emptyList()
        ) {
            val d = day.coerceIn(1, lastDay) // por si el mes tiene 28/30 días
            val due = ym.atDay(d)
            seq += 1
            val inv = Invoice(
                id = 0,
                amount = amount,
                clientName = client,
                dueDate = due.toString(),
                description = description,
                createdAt = System.currentTimeMillis() - seq * 3_600_000L // createdAt distinto para ordenar
            )
            rows.add(inv to products)
        }

        add(1, 120.0, "Central Supermarket", "Weekly groceries", products = listOf(
            Triple("Pantry", 1.0, 72.0),
            Triple("Fresh produce", 1.0, 28.0),
            Triple("Beverages", 4.0, 5.0)
        ))
        add(2, 34.0, "BP Gas Station", "Fuel refill", products = listOf(Triple("Premium 95", 1.0, 34.0)))
        add(2, 18.50, "Mirlo Cafe", "Coffee and snack", products = listOf(Triple("Coffee + croissant", 1.0, 18.50)))
        add(5, 89.90, "Electricity", "Monthly bill")
        add(7, 45.0, "Pharmacy", "Vitamins", products = listOf(
            Triple("Vitamin C", 1.0, 12.0),
            Triple("Sunscreen", 1.0, 33.0)
        ))
        add(10, 120.0, "Luna Restaurant", "Team dinner")
        add(10, 22.0, "Parking", "Downtown parking")
        add(12, 250.0, "Internet + mobile", "Monthly fee")
        add(15, 67.40, "Amazon", "Office accessories")
        add(15, 15.99, "Netflix", "Streaming")
        add(18, 190.0, "Car insurance", "Policy premium")
        add(20, 55.0, "Gym", "Membership")
        add(22, 40.0, "Bookstore", "Books")
        add(24, 130.0, "Workshop supplies", "Materials")
        add(25, 28.75, "Uber", "Meeting trips")
        if (lastDay >= 28) {
            add(28, 95.0, "Express Hotel", "Work night stay")
        }

        // Una del mes anterior para probar navegación en el chart
        val prev = ym.minusMonths(1)
        val prevLast = prev.lengthOfMonth()
        val prevDay = 12.coerceAtMost(prevLast)
        rows.add(
            Invoice(
                id = 0,
                amount = 200.0,
                clientName = "Previous month rent",
                dueDate = prev.atDay(prevDay).toString(),
                description = "Sample entry to test month navigation in the chart",
                createdAt = System.currentTimeMillis() - 80L * 3_600_000L
            ) to emptyList()
        )

        rows.forEach { (invoice, products) ->
            val id = invoiceDao.insert(invoice)
            if (products.isNotEmpty()) {
                productDao.insertAll(
                    products.mapIndexed { index, t ->
                        InvoiceProduct(
                            id = 0,
                            invoiceId = id,
                            name = t.first,
                            quantity = t.second,
                            unitPrice = t.third,
                            sortOrder = index
                        )
                    }
                )
            }
        }
    }
}
