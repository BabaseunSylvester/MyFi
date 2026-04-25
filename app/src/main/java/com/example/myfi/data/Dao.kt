package com.example.myfi.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Profile Queries
    @Query("SELECT * FROM profiles WHERE email = :email")
    fun getProfileByEmail(email: String): Flow<Profile?>

    @Query("SELECT * FROM profiles WHERE loggedIn = 1 LIMIT 1")
    fun getCurrentLoggedInProfile(): Flow<Profile?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addNewProfile(profile: Profile)

    @Update
    suspend fun updateProfile(profile: Profile)

    // Ledger Queries
    @Query("SELECT * FROM ledgers ORDER BY date DESC")
    fun getAllLedgers(): Flow<List<Ledger>>

    @Insert
    suspend fun insertLedger(ledger: Ledger)

    // BudgetAllocation Queries
    @Query("SELECT * FROM budget_allocations")
    fun getAllBudgetAllocations(): Flow<List<BudgetAllocation>>

    @Insert
    suspend fun insertBudgetAllocation(budgetAllocation: BudgetAllocation)

    @Update
    suspend fun updateBudgetAllocation(budgetAllocation: BudgetAllocation)
}
