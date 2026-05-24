package com.vesta.app.data.sample

import com.vesta.app.data.dao.InvoiceDao
import com.vesta.app.data.dao.InvoiceProductDao
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.entity.InvoiceProduct
import java.time.YearMonth

/**
 * Rellena facturas de demostración solo cuando la BD no tiene ninguna.
 * Pensado para probar listas, búsqueda y gráfico de gastos sin crear datos a mano.
 */
object SampleDataSeeder {

    suspend fun seedIfEmpty(invoiceDao: InvoiceDao, productDao: InvoiceProductDao) {
        if (invoiceDao.getAll().isNotEmpty()) return

        val ym = YearMonth.now()
        val lastDay = ym.lengthOfMonth()
        val rows = mutableListOf<Pair<Invoice, List<Triple<String, Double, Double>>>>()
        var seq = 0L

        fun add(
            day: Int,
            amount: Double,
            client: String,
            description: String?,
            type: String = "expense",
            category: String? = "General",
            products: List<Triple<String, Double, Double>> = emptyList()
        ) {
            val d = day.coerceIn(1, lastDay)
            val due = ym.atDay(d)
            seq += 1
            val inv = Invoice(
                id = 0,
                amount = amount,
                clientName = client,
                dueDate = due.toString(),
                category = category,
                description = description,
                type = type,
                createdAt = System.currentTimeMillis() - seq * 3_600_000L
            )
            rows.add(inv to products)
        }

        add(1, 120.0, "Supermercado Central", "Compra semanal", products = listOf(
            Triple("Despensa", 1.0, 72.0),
            Triple("Frescos", 1.0, 28.0),
            Triple("Bebidas", 4.0, 5.0)
        ))
        add(2, 34.0, "Gasolinera BP", "Repostaje", products = listOf(Triple("Gasolina 95", 1.0, 34.0)))
        add(2, 18.50, "Café Mirlo", "Café y snack", products = listOf(Triple("Café + croissant", 1.0, 18.50)))
        add(5, 89.90, "Electricidad", "Factura mes", category = "Servicios")
        add(7, 45.0, "Farmacia", "Vitaminas", category = "Salud", products = listOf(
            Triple("Vitamina C", 1.0, 12.0),
            Triple("Protector solar", 1.0, 33.0)
        ))
        add(10, 120.0, "Restaurante Luna", "Cena equipo")
        add(10, 22.0, "Parking", "Parking centro")
        add(12, 250.0, "Internet + móvil", "Cuota mensual", category = "Servicios")
        add(15, 67.40, "Amazon", "Accesorios oficina")
        add(15, 15.99, "Netflix", "Streaming")
        add(18, 190.0, "Seguro coche", "Póliza", category = "Servicios")
        add(20, 55.0, "Gimnasio", "Mensualidad")
        add(22, 40.0, "Librería", "Libros")
        add(24, 130.0, "Suministros taller", "Material")
        add(25, 28.75, "Uber", "Viajes reuniones")
        if (lastDay >= 28) {
            add(28, 95.0, "Hotel Express", "Noche trabajo")
        }

        if (lastDay >= 5) {
            add(5, 800.0, "Cliente ABC S.L.", "Anticipo proyecto", type = "income", category = "Ventas")
        }
        if (lastDay >= 20) {
            add(20, 450.0, "Freelance ACME", "Revisión informe", type = "income", category = "Ventas")
        }

        val prev = ym.minusMonths(1)
        val prevLast = prev.lengthOfMonth()
        val prevDay = 12.coerceAtMost(prevLast)
        rows.add(
            Invoice(
                id = 0,
                amount = 200.0,
                clientName = "Alquiler mes anterior",
                dueDate = prev.atDay(prevDay).toString(),
                category = "Vivienda",
                description = "Para probar cambio de mes en el gráfico",
                type = "expense",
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
