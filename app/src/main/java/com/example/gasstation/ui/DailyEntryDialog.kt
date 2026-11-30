package com.example.gasstation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gasstation.data.AppDatabase
import com.example.gasstation.data.DailyRecord
import com.example.gasstation.data.FuelTypes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyEntryDialog(
    dateJalali: String,
    onDismiss: () -> Unit,
    onSave: (DailyRecord) -> Unit
) {
    val ctx = LocalContext.current
    val dao = remember { AppDatabase.get(ctx).dao() }

    var fuelType by remember { mutableStateOf(FuelTypes.first()) }
    var fuelExpanded by remember { mutableStateOf(false) }

    var openingStock by remember { mutableStateOf("") }
    var fuelIn by remember { mutableStateOf("") }
    var fuelOut by remember { mutableStateOf("") }
    var actualStock by remember { mutableStateOf("") }

    var buyPrice by remember { mutableStateOf("") }
    var sellPrice by remember { mutableStateOf("") }

    var paymentToNIOC by remember { mutableStateOf("") }
    var cashReceived by remember { mutableStateOf("") }
    var creditSales by remember { mutableStateOf("") }
    var checksReceived by remember { mutableStateOf("") }

    var salary by remember { mutableStateOf("") }
    var insurance by remember { mutableStateOf("") }
    var otherExpenses by remember { mutableStateOf("") }
    var expenseDescription by remember { mutableStateOf("") }

    // گرفتن اطلاعات قبلی اگر برای این روز و این سوخت ثبت شده باشه
    LaunchedEffect(dateJalali, fuelType) {
        val existing = dao.getRecord(dateJalali, fuelType)
        if (existing != null) {
            openingStock = existing.openingStock.toString()
            fuelIn = existing.fuelIn.toString()
            fuelOut = existing.fuelOut.toString()
            actualStock = existing.actualStock.toString()
            buyPrice = existing.buyPrice.toString()
            sellPrice = existing.sellPrice.toString()
            paymentToNIOC = existing.paymentToNIOC.toString()
            cashReceived = existing.cashReceived.toString()
            creditSales = existing.creditSales.toString()
            checksReceived = existing.checksReceived.toString()
            salary = existing.salary.toString()
            insurance = existing.insurance.toString()
            otherExpenses = existing.otherExpenses.toString()
            expenseDescription = existing.expenseDescription
        } else {
            // اگر نبود، فرم رو خالی کن
            openingStock = ""; fuelIn = ""; fuelOut = ""; actualStock = ""
            buyPrice = ""; sellPrice = ""
            paymentToNIOC = ""; cashReceived = ""; creditSales = ""; checksReceived = ""
            salary = ""; insurance = ""; otherExpenses = ""; expenseDescription = ""
        }
    }

    // محاسبه لحظه‌ای کسری برای نمایش در فرم
    val calcStock = (openingStock.toDoubleOrNull() ?: 0.0) + (fuelIn.toDoubleOrNull() ?: 0.0) - (fuelOut.toDoubleOrNull() ?: 0.0)
    val actStock = actualStock.toDoubleOrNull() ?: 0.0
    val shortage = calcStock - actStock

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت اطلاعات $dateJalali") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // انتخاب نوع سوخت
                ExposedDropdownMenuBox(
                    expanded = fuelExpanded,
                    onExpandedChange = { fuelExpanded = it }
                ) {
                    OutlinedTextField(
                        value = fuelType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("نوع سوخت") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(fuelExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = fuelExpanded,
                        onDismissRequest = { fuelExpanded = false }
                    ) {
                        FuelTypes.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t) },
                                onClick = { fuelType = t; fuelExpanded = false }
                            )
                        }
                    }
                }

                HorizontalDivider()
                Text("--- مقادیر سوخت (لیتر) ---", style = MaterialTheme.typography.titleSmall)
                InputField("موجودی اولیه", openingStock, { openingStock = it }, true)
                InputField("خرید از نفت (ورودی)", fuelIn, { fuelIn = it }, true)
                InputField("فروش (خروجی)", fuelOut, { fuelOut = it }, true)
                InputField("موجودی واقعی (دیپ)", actualStock, { actualStock = it }, true)

                // نمایش کسری
                Text(
                    text = "کسری محاسباتی: ${"%.2f".format(shortage)} لیتر",
                    color = if (shortage > 0) Color.Red else Color(0xFF1B5E20),
                    style = MaterialTheme.typography.bodyMedium
                )

                HorizontalDivider()
                Text("--- قیمت‌ها (تومان) ---", style = MaterialTheme.typography.titleSmall)
                InputField("قیمت خرید هر لیتر", buyPrice, { buyPrice = it }, true)
                InputField("قیمت فروش هر لیتر", sellPrice, { sellPrice = it }, true)

                HorizontalDivider()
                Text("--- بخش مالی (تومان) ---", style = MaterialTheme.typography.titleSmall)
                InputField("پرداختی به نفت", paymentToNIOC, { paymentToNIOC = it }, true)
                InputField("دریافتی نقدی", cashReceived, { cashReceived = it }, true)
                InputField("فروش نسیه", creditSales, { creditSales = it }, true)
                InputField("چک دریافتی", checksReceived, { checksReceived = it }, true)

                HorizontalDivider()
                Text("--- هزینه‌ها (تومان) ---", style = MaterialTheme.typography.titleSmall)
                InputField("حقوق پرسنل", salary, { salary = it }, true)
                InputField("حق بیمه", insurance, { insurance = it }, true)
                InputField("سایر هزینه‌ها", otherExpenses, { otherExpenses = it }, true)
                InputField("توضیحات هزینه", expenseDescription, { expenseDescription = it }, false)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        DailyRecord(
                            dateJalali = dateJalali,
                            fuelType = fuelType,
                            openingStock = openingStock.toDoubleOrNull() ?: 0.0,
                            fuelIn = fuelIn.toDoubleOrNull() ?: 0.0,
                            fuelOut = fuelOut.toDoubleOrNull() ?: 0.0,
                            actualStock = actualStock.toDoubleOrNull() ?: 0.0,
                            buyPrice = buyPrice.toLongOrNull() ?: 0L,
                            sellPrice = sellPrice.toLongOrNull() ?: 0L,
                            paymentToNIOC = paymentToNIOC.toLongOrNull() ?: 0L,
                            cashReceived = cashReceived.toLongOrNull() ?: 0L,
                            creditSales = creditSales.toLongOrNull() ?: 0L,
                            checksReceived = checksReceived.toLongOrNull() ?: 0L,
                            salary = salary.toLongOrNull() ?: 0L,
                            insurance = insurance.toLongOrNull() ?: 0L,
                            otherExpenses = otherExpenses.toLongOrNull() ?: 0L,
                            expenseDescription = expenseDescription
                        )
                    )
                }
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

// یه تابع کمکی برای اینکه کدها تکراری نشه
@Composable
fun InputField(label: String, value: String, onValueChange: (String) -> Unit, isNumber: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = { 
            if (!isNumber || it.isEmpty() || it.toDoubleOrNull() != null) {
                onValueChange(it) 
            }
        },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = if (isNumber) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default
    )
}
