package com.moneytracker.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneytracker.app.ui.theme.ExpenseRed
import com.moneytracker.app.ui.theme.IncomeGreen
import com.moneytracker.app.util.CurrencyFormatter
import com.moneytracker.app.util.DateUtils
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory)) {
    val state by viewModel.uiState.collectAsState()
    var showCustomRangeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
            FilterChip(
                selected = state.period == StatsPeriod.DAY,
                onClick = { viewModel.setPeriod(StatsPeriod.DAY) },
                label = { Text("Day") },
            )
            FilterChip(
                selected = state.period == StatsPeriod.WEEK,
                onClick = { viewModel.setPeriod(StatsPeriod.WEEK) },
                label = { Text("Week") },
            )
            FilterChip(
                selected = state.period == StatsPeriod.MONTH,
                onClick = { viewModel.setPeriod(StatsPeriod.MONTH) },
                label = { Text("Month") },
            )
            FilterChip(
                selected = state.period == StatsPeriod.CUSTOM,
                onClick = { showCustomRangeDialog = true },
                label = { Text("Custom") },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = viewModel::previous) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous period")
            }
            Text(state.rangeLabel, style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = viewModel::next) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Next period")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummaryCard(
                label = "Income",
                amountMillimes = state.totalIncomeMillimes,
                color = IncomeGreen,
                modifier = Modifier.weight(1f),
            )
            SummaryCard(
                label = "Expense",
                amountMillimes = state.totalExpenseMillimes,
                color = ExpenseRed,
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = "Spending by category",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 28.dp, bottom = 12.dp),
        )

        if (state.categorySlices.isEmpty()) {
            Text(
                text = "No expenses in this period.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryDonut(
                    slices = state.categorySlices,
                    totalMillimes = state.totalExpenseMillimes,
                    modifier = Modifier.size(140.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    state.categorySlices.forEachIndexed { index, slice ->
                        CategoryLegendRow(index = index, slice = slice)
                    }
                }
            }
        }

        if (state.dailyBars.size > 1) {
            Text(
                text = "Daily spending",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 28.dp, bottom = 12.dp),
            )

            if (state.dailyBars.all { it.expenseMillimes == 0L }) {
                Text(
                    text = "No expenses in this period.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                DailyTrendChart(bars = state.dailyBars, modifier = Modifier.fillMaxWidth().height(120.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = state.dailyBars.first().date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = state.dailyBars.last().date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (showCustomRangeDialog) {
        CustomRangeDialog(
            initialStart = state.rangeStart,
            initialEnd = state.rangeEnd,
            onDismiss = { showCustomRangeDialog = false },
            onApply = { start, end ->
                viewModel.setCustomRange(start, end)
                showCustomRangeDialog = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomRangeDialog(
    initialStart: LocalDate,
    initialEnd: LocalDate,
    onDismiss: () -> Unit,
    onApply: (LocalDate, LocalDate) -> Unit,
) {
    var start by remember { mutableStateOf(initialStart) }
    var end by remember { mutableStateOf(initialEnd) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom range") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = false,
                    onClick = { showStartPicker = true },
                    label = { Text("From: ${DateUtils.formatDayHeader(start)}") },
                )
                FilterChip(
                    selected = false,
                    onClick = { showEndPicker = true },
                    label = { Text("To: ${DateUtils.formatDayHeader(end)}") },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onApply(start, end) }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )

    if (showStartPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.toPickerMillis(start),
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        start = DateUtils.fromPickerMillis(it)
                    }
                    showStartPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("Cancel") } },
        ) {
            androidx.compose.material3.DatePicker(state = pickerState)
        }
    }

    if (showEndPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.toPickerMillis(end),
        )
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        end = DateUtils.fromPickerMillis(it)
                    }
                    showEndPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("Cancel") } },
        ) {
            androidx.compose.material3.DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun SummaryCard(label: String, amountMillimes: Long, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                CurrencyFormatter.format(amountMillimes),
                style = MaterialTheme.typography.titleLarge,
                color = color,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun CategoryDonut(slices: List<CategorySlice>, totalMillimes: Long, modifier: Modifier = Modifier) {
    val strokeWidth = with(androidx.compose.ui.platform.LocalDensity.current) { 20.dp.toPx() }
    val gapDegrees = 3f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            var startAngle = -90f
            slices.forEachIndexed { index, slice ->
                val sweep = (slice.fraction * 360f - gapDegrees).coerceAtLeast(0f)
                drawArc(
                    color = CategoryPalette.colorFor(index),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                    size = Size(size.width, size.height),
                )
                startAngle += slice.fraction * 360f
            }
        }
        Text(
            text = CurrencyFormatter.format(totalMillimes),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(8.dp),
        )
    }
}

@Composable
private fun CategoryLegendRow(index: Int, slice: CategorySlice) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(CategoryPalette.colorFor(index), CircleShape),
        )
        Text(
            text = slice.categoryName,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
        )
        Text(
            text = "${(slice.fraction * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp),
        )
        Text(
            text = CurrencyFormatter.format(slice.amountMillimes),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun DailyTrendChart(bars: List<DayAmount>, modifier: Modifier = Modifier) {
    val maxAmount = bars.maxOf { it.expenseMillimes }.coerceAtLeast(1)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        bars.forEach { day ->
            val heightFraction = day.expenseMillimes.toFloat() / maxAmount.toFloat()
            DailyBar(heightFraction = heightFraction, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun RowScope.DailyBar(heightFraction: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height((heightFraction * 110).dp.coerceAtLeast(2.dp))
            .background(CategoryPalette.sequential, RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)),
    )
}
