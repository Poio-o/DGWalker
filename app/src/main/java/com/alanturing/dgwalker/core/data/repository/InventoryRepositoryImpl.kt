package com.alanturing.dgwalker.core.data.repository

import com.alanturing.dgwalker.core.data.local.db.dao.ItemDao
import com.alanturing.dgwalker.core.data.local.db.dao.PendingWalkSyncDao
import com.alanturing.dgwalker.core.data.mapper.toDomain
import com.alanturing.dgwalker.core.data.mapper.toEntity
import com.alanturing.dgwalker.core.data.remote.InventoryApiService
import com.alanturing.dgwalker.core.domain.model.InventoryItem
import com.alanturing.dgwalker.core.domain.repository.InventoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventoryRepositoryImpl @Inject constructor(
    private val itemDao: ItemDao,
    private val apiService: InventoryApiService,
    private val pendingWalkSyncDao: PendingWalkSyncDao
) : InventoryRepository {

    //traer datos


    override fun getAllAvailableItems(): Flow<List<InventoryItem>> =
        itemDao.getAllAvailableItems().map { list -> list.map { it.toDomain() } }

    override fun getItemsByCategory(category: String): Flow<List<InventoryItem>> =
        itemDao.getItemsByCategory(category).map { list -> list.map { it.toDomain() } }

    override fun getItemsAssignedToDigimon(digimonId: String): Flow<List<InventoryItem>> =
        itemDao.getItemsAssignedToDigimon(digimonId).map { list -> list.map { it.toDomain() } }

    //operaciones locales

    override suspend fun addItem(item: InventoryItem): Long =
        itemDao.insertItem(item.toEntity())

    override suspend fun updateQuantity(itemId: String, quantity: Int): Boolean =
        itemDao.updateQuantity(itemId, quantity) > 0

    override suspend fun assignItemToDigimon(itemId: String, digimonId: String?): Boolean =
        itemDao.assignItemToDigimon(itemId, digimonId) > 0

    override suspend fun consumeItem(itemId: String): Boolean {
        val item = itemDao.getItemById(itemId) ?: return false
        return if (item.quantity > 1) {
            itemDao.updateQuantity(itemId, item.quantity - 1) > 0
        } else {
            itemDao.updateQuantity(itemId, 0) > 0
        }
    }

    override suspend fun deleteItem(itemId: String): Boolean =
        itemDao.deleteItemById(itemId) > 0

    override suspend fun addOrIncrementItem(item: InventoryItem): Boolean {
        itemDao.upsertIncrementItem(item.toEntity())
        return true
    }

    //sincronizacion

    override suspend fun syncInventoryFromRemote(): Result<Unit> = runCatching {
        if (pendingWalkSyncDao.countPending() > 0) return@runCatching

        val response = apiService.getInventory()
        check(response.isSuccessful) { "Error al sincronizar inventario: ${response.code()}" }

        val apiResponse = response.body()
        val remoteList = apiResponse?.data.orEmpty()
        val remoteEntities = remoteList.map { it.toEntity() }

        val localMap = itemDao.getAllLocalItems().associateBy { it.itemId }

        val mergedEntities = remoteEntities.map { remoteEntity ->
            val localEntity = localMap[remoteEntity.itemId]
            if (localEntity != null) {
                if (localEntity.quantity <= 0) {
                    localEntity
                } else {
                    remoteEntity.copy(
                        quantity = minOf(remoteEntity.quantity, localEntity.quantity),
                        assignedDigimonId = localEntity.assignedDigimonId ?: remoteEntity.assignedDigimonId
                    )
                }
            } else {
                remoteEntity
            }
        }.toMutableList()

        val remoteItemIds = remoteEntities.map { it.itemId }.toSet()
        for ((itemId, localEntity) in localMap) {
            if (localEntity.quantity <= 0 && itemId !in remoteItemIds) {
                mergedEntities.add(localEntity)
            }
        }

        itemDao.replaceAll(mergedEntities)
    }
}
