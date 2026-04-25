package com.example.myfi.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val email: String,
    val password: String = "",
    val proMember: Boolean = false,
    val loggedIn: Boolean = false
)

@Entity(tableName = "ledgers")
data class Ledger(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val categoryId: Int,
    val note: String,
    val date: Long,
    val type: String // "Income" or "Expense"
)

@Entity(tableName = "budget_allocations")
data class BudgetAllocation(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val iconName: String,
    val color: Int,
    val limitAmount: Double,
    val period: String,
    val amount: Double,
    val targetDate: Long
)
