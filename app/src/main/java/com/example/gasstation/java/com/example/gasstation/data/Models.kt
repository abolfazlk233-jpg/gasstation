package com.example.gasstation.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_records")
data class DailyRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    
    // --- مشخصات پایه ---
    val dateJalali: String,       // تاریخ (مثلاً 1403/05/20)
    val fuelType: String,         // بنزین یا گازوئیل
    
    // --- مقادیر سوخت (لیتر) ---
    val openingStock: Double = 0.0, // موجودی اولیه (از دیپ دیروز میاد)
    val fuelIn: Double = 0.0,       // خرید از نفت
    val fuelOut: Double = 0.0,      // فروش به مشتری
    val actualStock: Double = 0.0,  // موجودی واقعی (دیپ)
    
    // --- قیمت‌ها (تومان) ---
    val buyPrice: Long = 0,         // قیمت خرید هر لیتر
    val sellPrice: Long = 0,        // قیمت فروش هر لیتر
    
    // --- بخش مالی (تومان) ---
    val paymentToNIOC: Long = 0,    // پرداختی به نفت
    val cashReceived: Long = 0,     // دریافتی نقدی
    val creditSales: Long = 0,      // فروش نسیه
    val checksReceived: Long = 0,   // چک دریافتی
    
    // --- هزینه‌ها (تومان) ---
    val salary: Long = 0,           // حقوق
    val insurance: Long = 0,        // بیمه
    val otherExpenses: Long = 0,    // سایر هزینه‌ها
    val expenseDescription: String = "", // توضیح هزینه‌ها

    // --- وضعیت روز ---
    val isHoliday: Boolean = false  // آیا این روز تعطیل/بدون فعالیت بوده؟
) {
    // محاسبه موجودی دفتری (تئوری)
    val calculatedStock: Double
        get() = openingStock + fuelIn - fuelOut

    // محاسبه کسری (مثبت = کسری/دزدی، منفی = اضافه)
    val shortageLiters: Double
        get() = calculatedStock - actualStock

    // ارزش ریالی کسری (ضرر ناشی از کسری)
    val shortageValue: Long
        get() = (shortageLiters * sellPrice).toLong()

    // مجموع پول‌های دریافتی (نقد + نسیه + چک)
    val totalRevenue: Long
        get() = cashReceived + creditSales + checksReceived

    // مجموع هزینه‌های عملیاتی
    val totalOperationalExpenses: Long
        get() = salary + insurance + otherExpenses

    // سود خالص روز (درآمد - هزینه‌های عملیاتی - پرداختی به نفت)
    val dailyNetProfit: Long
        get() = totalRevenue - totalOperationalExpenses - paymentToNIOC
}

val FuelTypes = listOf("بنزین", "گازوئیل")
