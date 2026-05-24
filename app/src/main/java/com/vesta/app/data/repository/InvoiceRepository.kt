package com.vesta.app.data.repository

import com.vesta.app.data.chart.BarPoint
import com.vesta.app.data.chart.ChartGranularity
import com.vesta.app.data.chart.ExpenseChartAggregates
import com.vesta.app.data.dao.InvoiceDao
import com.vesta.app.data.dao.InvoiceProductDao
import com.vesta.app.data.dao.SettingsDao
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.entity.InvoiceProduct
import com.vesta.app.data.entity.Settings
import com.vesta.app.data.model.AppLanguage
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.model.InvoiceProductInput
import com.vesta.app.data.model.InvoiceWithProducts
import com.vesta.app.data.validation.InvoiceValidator
import com.vesta.app.data.validation.SearchSanitizer
import com.vesta.app.data.validation.SettingsValidator
import com.vesta.app.data.validation.ValidationResult
import android.graphics.Color as AndroidColor
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class InvoiceRepository(
    private val invoiceDao: InvoiceDao,
    private val settingsDao: SettingsDao,
    private val invoiceProductDao: InvoiceProductDao
) {

    companion object {
        private const val KEY_BRAND_COLOR = "brand_color"
        private const val KEY_DISPLAY_CURRENCY = "display_currency"
        private const val KEY_APP_LANGUAGE = "app_language"
        val DEFAULT_BRAND_ARGB: Int = AndroidColor.parseColor("#FF0D59F2")
    }

    fun getAllInvoices(): Flow<List<Invoice>> = invoiceDao.getAllFlow()

    fun getRecentInvoices(limit: Int = 5): Flow<List<Invoice>> =
        kotlinx.coroutines.flow.flow {
            emit(invoiceDao.getRecent(limit))
        }

    suspend fun getRecentList(limit: Int): List<Invoice> = invoiceDao.getRecent(limit)

    fun searchInvoices(query: String): Flow<List<Invoice>> {
        val sanitized = SearchSanitizer.sanitize(query)
        return if (sanitized.isBlank()) invoiceDao.getAllFlow() else invoiceDao.search(sanitized)
    }

    suspend fun getInvoiceById(id: Long): Invoice? = invoiceDao.getById(id)

    suspend fun getInvoiceWithProducts(id: Long): InvoiceWithProducts? {
        val inv = invoiceDao.getById(id) ?: return null
        val products = invoiceProductDao.getByInvoiceId(id)
        return InvoiceWithProducts(inv, products)
    }

    suspend fun insertInvoice(invoice: Invoice): Long = invoiceDao.insert(invoice)

    suspend fun insertInvoiceWithProducts(
        invoice: Invoice,
        products: List<InvoiceProductInput>
    ): Long {
        requireValidInvoice(invoice, products)
        val id = invoiceDao.insert(invoice)
        if (products.isNotEmpty()) {
            invoiceProductDao.insertAll(
                products.mapIndexed { index, p ->
                    InvoiceProduct(
                        id = 0,
                        invoiceId = id,
                        name = p.name,
                        quantity = p.quantity,
                        unitPrice = p.unitPrice,
                        sortOrder = index
                    )
                }
            )
        }
        return id
    }

    suspend fun updateInvoice(invoice: Invoice) = invoiceDao.update(invoice)

    suspend fun updateInvoiceWithProducts(
        invoice: Invoice,
        products: List<InvoiceProductInput>
    ) {
        requireValidInvoice(invoice, products)
        invoiceDao.update(invoice)
        val rows = products.mapIndexed { index, p ->
            InvoiceProduct(
                id = 0,
                invoiceId = invoice.id,
                name = p.name,
                quantity = p.quantity,
                unitPrice = p.unitPrice,
                sortOrder = index
            )
        }
        invoiceProductDao.replaceForInvoice(invoice.id, rows)
    }

    suspend fun deleteInvoice(id: Long) {
        if (id <= 0) throw IllegalArgumentException("Invalid invoice id")
        invoiceDao.deleteById(id)
    }

    suspend fun getMonthlyGoal(): Double {
        return settingsDao.get("monthly_goal")?.toDoubleOrNull() ?: 3000.0
    }

    suspend fun setMonthlyGoal(value: Double) {
        if (value <= 0 || value > SettingsValidator.MAX_MONTHLY_GOAL) {
            throw IllegalArgumentException("Invalid monthly goal")
        }
        settingsDao.insert(Settings("monthly_goal", value.toString()))
    }

    suspend fun getBrandArgb(): Int {
        val raw = settingsDao.get(KEY_BRAND_COLOR) ?: return DEFAULT_BRAND_ARGB
        return parseBrandArgbHex(raw) ?: DEFAULT_BRAND_ARGB
    }

    suspend fun setBrandArgb(argb: Int) {
        val hex = String.format(Locale.US, "#%08X", 0xFFFFFFFFL and argb.toLong())
        settingsDao.insert(Settings(KEY_BRAND_COLOR, hex))
    }

    suspend fun getChartGranularityStored(): ChartGranularity {
        return when (settingsDao.get("chart_granularity")) {
            ChartGranularity.BY_WEEK.name -> ChartGranularity.BY_WEEK
            else -> ChartGranularity.BY_DAY
        }
    }

    suspend fun setChartGranularityStored(granularity: ChartGranularity) {
        settingsDao.insert(Settings("chart_granularity", granularity.name))
    }

    suspend fun getChartSelectedMonthStored(): YearMonth {
        val raw = settingsDao.get("chart_selected_month") ?: return YearMonth.now(ZoneId.systemDefault())
        return runCatching { YearMonth.parse(raw.trim()) }.getOrElse { YearMonth.now(ZoneId.systemDefault()) }
    }

    suspend fun setChartSelectedMonthStored(month: YearMonth) {
        settingsDao.insert(Settings("chart_selected_month", month.toString()))
    }

    suspend fun getRecentInvoicesCount(): Int {
        return settingsDao.get("recent_invoices_count")?.toIntOrNull()?.coerceIn(1, 20) ?: 5
    }

    suspend fun setRecentInvoicesCount(count: Int) {
        settingsDao.insert(Settings("recent_invoices_count", count.coerceIn(1, 20).toString()))
    }

    suspend fun getDisplayCurrency(): DisplayCurrency =
        DisplayCurrency.fromStored(settingsDao.get(KEY_DISPLAY_CURRENCY))

    suspend fun setDisplayCurrency(currency: DisplayCurrency) {
        settingsDao.insert(Settings(KEY_DISPLAY_CURRENCY, currency.name))
    }

    suspend fun getAppLanguage(): AppLanguage =
        AppLanguage.fromStored(settingsDao.get(KEY_APP_LANGUAGE))

    suspend fun setAppLanguage(language: AppLanguage) {
        settingsDao.insert(Settings(KEY_APP_LANGUAGE, language.name))
    }

    fun getSpentThisMonth(): Flow<Double> = kotlinx.coroutines.flow.flow {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val start = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(cal.time)
        emit(invoiceDao.getSpentSince(start))
    }

    suspend fun getSpentThisMonthSync(): Double {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val start = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(cal.time)
        return invoiceDao.getSpentSince(start)
    }

    /** Total spent: sum of all expenses in the database. */
    suspend fun getTotalExpenses(): Double = invoiceDao.getTotalExpenses()

    private fun monthRangeIso(ym: YearMonth): Pair<String, String> {
        val start = ym.atDay(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val end = ym.atEndOfMonth().format(DateTimeFormatter.ISO_LOCAL_DATE)
        return start to end
    }

    suspend fun getExpenseChartPoints(ym: YearMonth, granularity: ChartGranularity): List<BarPoint> {
        val (start, end) = monthRangeIso(ym)
        val rows = invoiceDao.getDailyExpenseSums(start, end)
        val daily = ExpenseChartAggregates.dailySeriesWithZeros(rows, ym.lengthOfMonth())
        return ExpenseChartAggregates.buildBarPoints(ym, granularity, daily)
    }

    private fun requireValidInvoice(invoice: Invoice, products: List<InvoiceProductInput>) {
        when (val result = InvoiceValidator.validateForSave(invoice, products)) {
            is ValidationResult.Invalid -> throw IllegalArgumentException(result.reason.name)
            ValidationResult.Ok -> Unit
        }
    }

    private fun parseBrandArgbHex(raw: String): Int? {
        val t = raw.trim()
        return runCatching {
            if (t.startsWith("#")) AndroidColor.parseColor(t) else AndroidColor.parseColor("#$t")
        }.getOrNull()
    }
}
