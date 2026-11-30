package com.example.gasstation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gasstation.util.Jalali

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthSelectionScreen(onMonthSelected: (Int, Int) -> Unit) {
    // گرفتن سال جاری شمسی به صورت پیش‌فرض
    val currentYearStr = Jalali.today().take(4)
    var selectedYear by remember { mutableStateOf(currentYearStr.toIntOrNull() ?: 1403) }

    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("انتخاب ماه و سال", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().padding(pad).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // بخش انتخاب سال
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                IconButton(onClick = { selectedYear-- }) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "سال قبل", tint = MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = "$selectedYear",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = { selectedYear++ }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "سال بعد", tint = MaterialTheme.colorScheme.primary)
                }
            }

            // گرید ماه‌ها
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(monthNames) { monthName ->
                    val monthIndex = monthNames.indexOf(monthName) + 1
                    Card(
                        onClick = { onMonthSelected(selectedYear, monthIndex) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.height(80.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = monthName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
