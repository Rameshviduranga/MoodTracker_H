package com.example.moodtracker_h.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.barchart.BarChart
import co.yml.charts.ui.barchart.models.BarChartData
import co.yml.charts.ui.barchart.models.BarData
import co.yml.charts.ui.barchart.models.BarStyle
import com.example.moodtracker_h.ui.viewmodel.MoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyReportScreen(
    viewModel: MoodViewModel,
    onNavigateBack: () -> Unit
) {
    val weeklyEntries by viewModel.moodEntries.collectAsState()
    val moodCounts = viewModel.availableMoods.associateWith { mood ->
        weeklyEntries.count { it.mood == mood }.toFloat()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weekly Report") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (weeklyEntries.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No mood data for this week.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Mood Frequency",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        val primaryColor = MaterialTheme.colorScheme.primary
                        val barDataList = viewModel.availableMoods.mapIndexed { index, mood ->
                            BarData(
                                point = Point(
                                    x = index.toFloat(),
                                    y = moodCounts[mood] ?: 0f
                                ),
                                label = mood,
                                color = primaryColor.copy(alpha = 0.8f)
                            )
                        }

                        val maxYValue = (moodCounts.values.maxOrNull() ?: 0f) + 1

                        val xAxisData = AxisData.Builder()
                            .axisStepSize(40.dp)
                            .steps(barDataList.size - 1)
                            .labelData { index -> barDataList[index].label.split(" ")[0] }
                            .axisLineColor(MaterialTheme.colorScheme.onSurface)
                            .axisLabelColor(MaterialTheme.colorScheme.onSurface)
                            .build()

                        val yAxisData = AxisData.Builder()
                            .steps(5)
                            .labelAndAxisLinePadding(20.dp)
                            .labelData { index -> (index * (maxYValue / 5)).toInt().toString() }
                            .axisLineColor(MaterialTheme.colorScheme.onSurface)
                            .axisLabelColor(MaterialTheme.colorScheme.onSurface)
                            .build()

                        val barChartData = BarChartData(
                            chartData = barDataList,
                            xAxisData = xAxisData,
                            yAxisData = yAxisData,
                            barStyle = BarStyle(
                                paddingBetweenBars = 20.dp,
                                barWidth = 35.dp
                            ),
                            showYAxis = true,
                            showXAxis = true
                        )

                        BarChart(
                            modifier = Modifier.fillMaxSize(),
                            barChartData = barChartData
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Summary",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        val mostFrequentMood = moodCounts.maxByOrNull { it.value }?.key
                        Text("Total entries: ${weeklyEntries.size}", style = MaterialTheme.typography.bodyLarge)
                        if (mostFrequentMood != null) {
                            Text("Most frequent mood: $mostFrequentMood", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}