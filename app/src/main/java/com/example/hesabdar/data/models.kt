package com.example.hesabdar.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "companies")
data class Company(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "entries",
    foreignKeys = [ForeignKey(
        entity = Company::class,
        parentColumns = ["id"],
        childColumns = ["companyId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("companyId")]
)
data class AccountingEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyId: Long,
    val type: String,
    val title: String,
    val description: String = "",
    val amount: Long = 0,
    val dateJalali: String,
    val status: String = "تسویه‌شده",
    val dueDateJalali: String = ""
)

val RecordTypes = listOf(
    "ورود جنس",
    "خروج جنس",
    "درآمد",
    "هزینه",
    "خرید نسیه",
    "فروش نسیه",
    "دریافت",
    "پرداخت"
)

val Statuses = listOf("تسویه‌شده", "نسیه", "در انتظار")

/** +1 = دریافتی، -1 = پرداختی */
fun signOf(type: String): Int = when (type) {
    "درآمد", "فروش نسیه", "دریافت", "ورود جنس" -> 1
    else -> -1
}