package com.example.gasstation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gasstation.data.AppDatabase
import com.example.gasstation.data.DailyRecord
import com.example.gasstation.util.Jalali

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyTableScreen(year: Int, month: Int, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val dao = remember { AppDatabase.get(ctx).dao() }
    
    // ساخت پیش‌وند ماه برای جستجو در دیتابیس (مثلاً "1403/05/")
    val monthPrefix = "%04d/%02d".format(year, month)
    val records by dao.getRecordsForMonth(monthPrefix).collectAsState(initial = emptyList())

    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )
    val monthName = monthNames.getOrNull(month - 1) ?: ""

    // تعداد روزهای ماه رو از تقویم جادویی می‌گیریم (حل مشکل 30 و 31 روزه)
    val daysInMonth = Jalali.daysInMonth(year, month)

    var selectedDate by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$monthName $year", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowForward, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            // هدر جدول
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("تاریخ روز", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("وضعیت ثبت", fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f), textAlign = TextAlign.Center)
            }

            // لیست روزهای ماه
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items((1..daysInMonth).toList()) { day ->
                    val dayString = day.toString().padStart(2, '0')
                    val dateString = "$monthPrefix/$dayString"
                    
                    // چک می‌کنیم ببینیم برای این روز اطلاعاتی ثبت شده یا نه
                    val hasData = records.any { it.dateJalali == dateString }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedDate = dateString }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dateString,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        
                        if (hasData) {
                            Text(
                                text = "ثبت شده ✔️",
                                color = Color(0xFF1B5E20),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(2f),
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = "ثبت نشده",
                                color = Color.Gray,
                                modifier = Modifier.weight(2f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                }
            }
        }
    }

    // اگر کاربر روی یه روز کلیک کرد، فرم ثبت باز میشه
    if (selectedDate != null) {
        DailyEntryDialog(
            dateJalali = selectedDate!!,
            onDismiss = { selectedDate = null },
            onSave = { record ->
                // ثبت در دیتابیس
                kotlinx.coroutines.GlobalScope.launch {
                    dao.insertOrUpdate(record)
                }
                selectedDate = null
            }
        )
    }
}
