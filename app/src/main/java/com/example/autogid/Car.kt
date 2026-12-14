package com.example.autogid

import android.os.Parcelable
import java.io.Serializable


import java.util.Date

data class Car(
    val id: Int = 0,
    val name: String,
    val mileage: String,
    val date_of_maintenance: Date? = null,
    val description: String? = null
): Serializable
