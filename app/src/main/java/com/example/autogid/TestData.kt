package com.example.autogid

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object TestData {

    suspend fun insertTestPoints(context: Context) {
        withContext(Dispatchers.IO) {

            val dao = AppDatabase
                .getDatabase(context)
                .servicePointDao()

            // Проверяем, есть ли уже записи
            if (dao.getPointsCount() > 0) return@withContext

            val points = listOf(

                // Автомойки
                ServicePointEntity(
                    name = "Автомойка №1",
                    latitude = 55.7558,
                    longitude = 37.6173,
                    type = "WASH",
                    address = "Москва, Красная площадь"
                ),

                ServicePointEntity(
                    name = "Автомойка №2",
                    latitude = 55.7615,
                    longitude = 37.6090,
                    type = "WASH",
                    address = "Москва, Арбат"
                ),

                ServicePointEntity(
                    name = "Автомойка №3",
                    latitude = 55.7400,
                    longitude = 37.6200,
                    type = "WASH",
                    address = "Москва, Замоскворечье"
                ),

                // Автосервисы
                ServicePointEntity(
                    name = "Автосервис №1",
                    latitude = 55.7500,
                    longitude = 37.6300,
                    type = "WORKSHOP",
                    address = "Москва, Таганский район"
                ),

                ServicePointEntity(
                    name = "Автосервис №2",
                    latitude = 55.7700,
                    longitude = 37.6000,
                    type = "WORKSHOP",
                    address = "Москва, Тверской район"
                ),

                ServicePointEntity(
                    name = "Автосервис №3",
                    latitude = 55.7350,
                    longitude = 37.6100,
                    type = "WORKSHOP",
                    address = "Москва, Якиманка"
                )
            )

            dao.insertPoints(points)
        }
    }
}