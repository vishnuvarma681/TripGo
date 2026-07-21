package com.traveloop.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startDate: Long,
    val endDate: Long,
    val description: String,
    val coverGradientIndex: Int = 0
)

@Entity(
    tableName = "stops",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tripId"])]
)
data class Stop(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val cityName: String,
    val country: String,
    val startDate: Long,
    val endDate: Long,
    val orderIndex: Int
)

@Entity(
    tableName = "activities",
    foreignKeys = [
        ForeignKey(
            entity = Stop::class,
            parentColumns = ["id"],
            childColumns = ["stopId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["stopId"])]
)
data class ActivityItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stopId: Long,
    val name: String,
    val category: String, // e.g., "Sightseeing", "Food", "Adventure", "Shopping"
    val cost: Double,
    val durationMinutes: Int,
    val isSelected: Boolean = true
)

@Entity(
    tableName = "packing_items",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tripId"])]
)
data class PackingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val itemName: String,
    val category: String, // e.g., "Clothing", "Electronics", "Documents", "Toiletries"
    val isPacked: Boolean = false
)
