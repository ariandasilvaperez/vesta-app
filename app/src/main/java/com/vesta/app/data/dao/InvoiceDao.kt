package com.vesta.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.model.DayExpenseSum
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {

    @Query("SELECT * FROM invoices ORDER BY createdAt DESC")
    fun getAllFlow(): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<Invoice>

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getById(id: Long): Invoice?

    // Busca en cliente, descripción y nombres de producto; query ya viene escapada del SearchSanitizer
    @Query(
        """
        SELECT DISTINCT i.*
        FROM invoices AS i
        LEFT JOIN invoice_products AS p ON p.invoiceId = i.id
        WHERE i.clientName LIKE '%' || :query || '%' ESCAPE '\'
           OR IFNULL(i.description, '') LIKE '%' || :query || '%' ESCAPE '\'
           OR p.name LIKE '%' || :query || '%' ESCAPE '\'
        ORDER BY i.createdAt DESC
        """
    )
    fun search(query: String): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices ORDER BY createdAt DESC")
    suspend fun getAll(): List<Invoice>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(invoice: Invoice): Long

    @Update
    suspend fun update(invoice: Invoice)

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM invoices WHERE dueDate >= :startOfMonth")
    suspend fun getSpentSince(startOfMonth: String): Double

    /* Suma por rango de dueDate; el GLOB filtra fechas mal formateadas que había en datos viejos */
    @Query(
        """
        SELECT COALESCE(SUM(amount), 0.0) FROM invoices
        WHERE dueDate >= :startInclusive
        AND dueDate <= :endInclusive
        AND length(dueDate) = 10
        AND dueDate GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'
        """
    )
    suspend fun getSpentInDueDateRange(startInclusive: String, endInclusive: String): Double

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM invoices")
    suspend fun getTotalExpenses(): Double

    /**
     * Totales diarios para el gráfico de un mes (dueDate entre start y end).
     * Excluimos filas con dueDate raro (length + GLOB) para que el chart no pete.
     */
    @Query(
        """
        SELECT CAST(strftime('%d', dueDate) AS INTEGER) AS dayOfMonth, SUM(amount) AS total
        FROM invoices
        WHERE dueDate >= :startInclusive
        AND dueDate <= :endInclusive
        AND length(dueDate) = 10
        AND dueDate GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'
        GROUP BY CAST(strftime('%d', dueDate) AS INTEGER)
        """
    )
    suspend fun getDailyExpenseSums(startInclusive: String, endInclusive: String): List<DayExpenseSum>
}
