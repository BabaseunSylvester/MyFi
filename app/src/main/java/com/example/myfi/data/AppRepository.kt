package com.example.myfi.data

import kotlinx.coroutines.flow.Flow

interface MyFiRepository {
    // Profile
    fun getProfileByEmail(email: String): Flow<Profile?>
    fun getCurrentLoggedInProfile(): Flow<Profile?>
    suspend fun addNewProfile(profile: Profile)
    suspend fun updateProfile(profile: Profile)

    // Ledger
    fun getAllLedgers(): Flow<List<Ledger>>
    suspend fun insertLedger(ledger: Ledger)

    // BudgetAllocation
    fun getAllBudgetAllocations(): Flow<List<BudgetAllocation>>
    suspend fun insertBudgetAllocation(budgetAllocation: BudgetAllocation)
    suspend fun updateBudgetAllocation(budgetAllocation: BudgetAllocation)
}

class AppRepository(private val dao: AppDao) : MyFiRepository {
    override fun getProfileByEmail(email: String): Flow<Profile?> = dao.getProfileByEmail(email)
    override fun getCurrentLoggedInProfile(): Flow<Profile?> = dao.getCurrentLoggedInProfile()
    override suspend fun addNewProfile(profile: Profile) = dao.addNewProfile(profile)
    override suspend fun updateProfile(profile: Profile) = dao.updateProfile(profile)

    override fun getAllLedgers(): Flow<List<Ledger>> = dao.getAllLedgers()
    override suspend fun insertLedger(ledger: Ledger) = dao.insertLedger(ledger)

    override fun getAllBudgetAllocations(): Flow<List<BudgetAllocation>> = dao.getAllBudgetAllocations()
    override suspend fun insertBudgetAllocation(budgetAllocation: BudgetAllocation) = dao.insertBudgetAllocation(budgetAllocation)
    override suspend fun updateBudgetAllocation(budgetAllocation: BudgetAllocation) = dao.updateBudgetAllocation(budgetAllocation)
}
