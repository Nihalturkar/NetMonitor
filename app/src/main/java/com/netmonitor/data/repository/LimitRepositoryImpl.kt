package com.netmonitor.data.repository

import com.netmonitor.data.local.dao.UserLimitDao
import com.netmonitor.data.local.entity.UserLimitEntity
import com.netmonitor.domain.model.UserLimit
import com.netmonitor.domain.repository.LimitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LimitRepositoryImpl @Inject constructor(
    private val userLimitDao: UserLimitDao
) : LimitRepository {

    override fun observeGlobalLimit(): Flow<UserLimit?> =
        userLimitDao.getGlobalLimit().map { it?.toDomain() }

    override fun observeAppLimit(packageName: String): Flow<UserLimit?> =
        userLimitDao.getAppLimit(packageName).map { it?.toDomain() }

    override fun observeAllAppLimits(): Flow<List<UserLimit>> =
        userLimitDao.getAllAppLimits().map { list -> list.map { it.toDomain() } }

    override fun observeAllLimits(): Flow<List<UserLimit>> =
        userLimitDao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun setLimit(limit: UserLimit) {
        userLimitDao.upsert(limit.toEntity())
    }

    override suspend fun deleteLimit(id: Long) {
        userLimitDao.delete(id)
    }

    private fun UserLimitEntity.toDomain() = UserLimit(
        id = id,
        packageName = packageName,
        limitBytes = limitBytes,
        isEnabled = isEnabled
    )

    private fun UserLimit.toEntity() = UserLimitEntity(
        id = id,
        packageName = packageName,
        limitBytes = limitBytes,
        isEnabled = isEnabled
    )
}
