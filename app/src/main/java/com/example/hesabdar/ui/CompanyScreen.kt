package com.example.hesabdar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hesabdar.data.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyScreen(companyId: Long, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val dao = remember { AppDatabase.get(ctx).dao() }
    val scope = rememberCoroutineScope()

    val companies by dao.companies().collectAsState(initial = emptyList())
    val company = companies.firstOrNull { it.id == companyId }
    val entries by dao.entries(companyId).collectAsState(initial = emptyList())

    var filterType by remember { mutableStateOf<String?>(null) }
    var showAdd by remember { mutableStateOf(false) }

    val filtered = if (filterType == null) entries else entries.filter { it.type == filterType }

    val inSum = entries.filter { signOf(it.type) > 0 }.sumOf { it.amount }
    val outSum = entries.filter { signOf(it.type) < 0 }.sumOf { it.amount }
    val net = inSum - outSum

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(company?.name ?: "شرکت") },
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) { Icon(Icons.Default.Add, null) }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {

            // خلاصه مبالغ
            Card(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        SummaryItem("دریافتی", inSum)
                        SummaryItem("پرداختی", outSum)
                    }
                    HorizontalDivider()
                    Row {
                        Text("مانده:", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            money(net),
                            fontWeight = FontWeight.Bold,
                            color = if (net >= 0) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                        )
                    }
                }
            }

            // فیلتر نوع
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filterType == null,
                        onClick = { filterType = null },
                        label = { Text("همه") }
                    )
                }
                items(RecordTypes) { t ->
                    FilterChip(
                        selected = filterType == t,
                        onClick = { filterType = if (filterType == t) null else t },
                        label = { Text(t) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("کاری ثبت نشده")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { e ->
                        EntryCard(e) { scope.launch { dao.deleteEntry(e) } }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddEntryDialog(
            companyId = companyId,
            onDismiss = { showAdd = false },
            onSave = { entry ->
                scope.launch { dao.addEntry(entry) }
                showAdd = false
            }
        )
    }
}

@Composable
private fun SummaryItem(label: String, amount: Long) {
    Column {
        Text(label, fontSize = 12.sp)
        Text(money(amount), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EntryCard(e: AccountingEntry, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text(e.type, fontSize = 11.sp) })
                    AssistChip(onClick = {}, label = { Text(e.status, fontSize = 11.sp) })
                }
                Spacer(Modifier.height(4.dp))
                Text(e.title, fontWeight = FontWeight.Bold)
                if (e.description.isNotBlank()) Text(e.description, fontSize = 13.sp)
                Text("تاریخ: ${e.dateJalali}", fontSize = 12.sp)
                if (e.dueDateJalali.isNotBlank()) Text("سررسید: ${e.dueDateJalali}", fontSize = 12.sp)
                Text(
                    money(e.amount),
                    fontWeight = FontWeight.Bold,
                    color = if (signOf(e.type) > 0) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

fun money(v: Long): String {
    val s = v.toString()
    val neg = s.startsWith("-")
    val digits = if (neg) s.drop(1) else s
    val sb = StringBuilder()
    digits.reversed().forEachIndexed { i, c ->
        if (i > 0 && i % 3 == 0) sb.append(',')
        sb.append(c)
    }
    return (if (neg) "-" else "") + sb.reverse().toString() + " تومان"
}