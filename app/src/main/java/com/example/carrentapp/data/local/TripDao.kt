package com.example.carrentapp.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TripDao {

    @Query("SELECT * FROM trips WHERE userId = :userId ORDER BY startedAt DESC")
    abstract fun observeByUser(userId: String): Flow<List<TripEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(trip: TripEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(trips: List<TripEntity>)

    @Query("DELETE FROM trips WHERE userId = :userId")
    abstract suspend fun deleteByUser(userId: String)

    @Transaction
    open suspend fun replaceForUser(userId: String, trips: List<TripEntity>) {
        deleteByUser(userId)
        insertAll(trips)
    }
}
