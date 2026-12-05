package com.moneymate.app.ui.screens.analytics

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.Periods
import com.moneymate.app.domain.StatsPeriod
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.transactionTypeOf
import com.moneymate.app.ui.components.BarPoint
import com.moneymate.app.ui.components.DonutSlice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CategoryBreakdownItem(
    val name: String,
    val emoji: String,
    val amountMinor: Long,
    val percent: Int,
    val color: Color
)

data class CurrencyHolding(
    val currencyCode: String,
    val nativeMinor: Long,
    val baseMinor: Long
)

data class AnalyticsUiState(
    val periodLabel: String = "",
    val incomeMinor: Long = 0L,
    val expenseMinor: Long = 0L,
    val savingsRatePercent: Int = 0,
    val slices: List<DonutSlice> = emptyList(),
    val breakdown: List<CategoryBreakdownItem> = emptyList(),
    val trendValues: List<Double> = emptyList(),
    val cashFlowBars: List<BarPoint> = emptyList(),
    val holdings: List<CurrencyHolding> = emptyList()
)

class AnalyticsViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val _period = MutableStateFlow(StatsPeriod.MONTH)
    val period = _period.asStateFlow()

    private val _offset = MutableStateFlow(0)

    val baseCurrency = repository.prefs.baseCurrency
    val hideBalances = repository.prefs.hideBalances

    val uiState = combine(
        repository.transactions,
        repository.accounts,
        _period,
        _offset,
        repository.prefs.baseCurrency,
        repository.ratesMap
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val txns = arr[0] as List<com.moneymate.app.data.local.TransactionRow>
        @Suppress("UNCHECKED_CAST")
        val accounts = arr[1] as List<com.moneymate.app.data.local.AccountWithBalance>
        val period = arr[2] as StatsPeriod
        val offset = arr[3] as Int
        val base = arr[4] as String
        @Suppress("UNCHECKED_CAST")
        val rates = arr[5] as Map<String, Double>

        val range = Periods.range(period, offset)
        var inc = 0L
        var exp = 0L
        val catMap = mutableMapOf<String, Triple<Long, Long, String>>() // name -> (minor, color, emoji)

        txns.asSequence()
            .filter { !it.isPlanned && it.dateUtc in range }
            .forEach { row ->
                val converted = Money.convert(row.amountMinor, row.currencyCode, base, rates)
                when (transactionTypeOf(row.type)) {
                    TransactionType.INCOME -> inc += converted
                    TransactionType.EXPENSE -> {
                        exp += converted
                        val catName = row.categoryName ?: "Uncategorized"
                        val col = row.categoryColorHex ?: 0xFF64748B
                        val emoji = row.categoryEmoji ?: "🏷️"
                        val prev = catMap[catName]?.first ?: 0L
                        catMap[catName] = Triple(prev + converted, col, emoji)
                    }
                    else -> Unit
                }
            }

        val sortedCats = catMap.entries.sortedByDescending { it.value.first }
        val slices = sortedCats.map { (name, triple) ->
            val pct = if (exp > 0) ((triple.first * 100) / exp).toInt() else 0
            DonutSlice(
                label = name,
                value = triple.first.toDouble(),
                formattedValue = Money.format(triple.first, base),
                percent = pct,
                color = Color(triple.second)
            )
        }
        val breakdown = sortedCats.map { (name, triple) ->
            val pct = if (exp > 0) ((triple.first * 100) / exp).toInt() else 0
            CategoryBreakdownItem(name, triple.third, triple.first, pct, Color(triple.second))
        }

        val savingsRate = if (inc > 0) (((inc - exp) * 100) / inc).toInt() else 0

        // Trend buckets within current range
        val buckets = Periods.buckets(period, range)
        val trendValues = buckets.mapIndexed { idx, (bStart, _) ->
            val bEnd = buckets.getOrNull(idx + 1)?.first?.minus(1) ?: range.end
            txns.asSequence()
                .filter { !it.isPlanned && it.dateUtc in bStart..bEnd && transactionTypeOf(it.type) == TransactionType.EXPENSE }
                .sumOf { Money.convert(it.amountMinor, it.currencyCode, base, rates) }
                .toDouble()
        }

        // 6-period cash flow bars
        val bars = (-5..0).map { shift ->
            val r = Periods.range(period, offset + shift)
            var mInc = 0L
            var mExp = 0L
            txns.asSequence()
                .filter { !it.isPlanned && it.dateUtc in r }
                .forEach { row ->
                    val c = Money.convert(row.amountMinor, row.currencyCode, base, rates)
                    when (transactionTypeOf(row.type)) {
                        TransactionType.INCOME -> mInc += c
                        TransactionType.EXPENSE -> mExp += c
                        else -> Unit
                    }
                }
            val shortLabel = when (period) {
                StatsPeriod.WEEK -> r.label.take(6)
                StatsPeriod.MONTH -> r.label.take(3)
                StatsPeriod.YEAR -> r.label
            }
            BarPoint(shortLabel, mInc.toDouble(), mExp.toDouble())
        }

        val holdings = accounts.groupBy { it.account.currencyCode }
            .map { (code, list) ->
                val nativeSum = list.sumOf { it.balanceMinor }
                val baseSum = Money.convert(nativeSum, code, base, rates)
                CurrencyHolding(code, nativeSum, baseSum)
            }
            .sortedByDescending { it.baseMinor }

        AnalyticsUiState(
            periodLabel = range.label,
            incomeMinor = inc,
            expenseMinor = exp,
            savingsRatePercent = savingsRate,
            slices = slices,
            breakdown = breakdown,
            trendValues = trendValues,
            cashFlowBars = bars,
            holdings = holdings
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsUiState())

    fun setPeriod(p: StatsPeriod) {
        _period.value = p
        _offset.value = 0
    }

    fun shift(delta: Int) {
        _offset.value += delta
    }
}
