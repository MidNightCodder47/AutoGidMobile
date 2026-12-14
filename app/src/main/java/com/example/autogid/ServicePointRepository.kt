package com.example.autogid

import ServicePointDao

class ServicePointRepository(
    private val dao: ServicePointDao
) {

    fun getAllPoints() = dao.getAllPoints()

    fun getPointsByType(type: String) =
        dao.getPointsByType(type)

    suspend fun addPoint(point: ServicePointEntity) {
        dao.insertPoint(point)
    }

    suspend fun deletePoint(point: ServicePointEntity) {
        dao.deletePoint(point)
    }
}