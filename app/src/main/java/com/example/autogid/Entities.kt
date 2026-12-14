package com.example.autogid

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "cars")
data class CarsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "date_of_maintenance")
    val date_of_maintenance: Date,

    @ColumnInfo(name = "mileage")
    val mileage: String,

    @ColumnInfo(name = "description")
    val description: String

)


@Entity(tableName = "service_points")
data class ServicePointEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "latitude")
    val latitude: Double,

    @ColumnInfo(name = "longitude")
    val longitude: Double,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "address")
    val address: String = ""
)
