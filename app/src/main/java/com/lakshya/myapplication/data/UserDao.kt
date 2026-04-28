package com.lakshya.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: RoomUser)

    @Query("SELECT * FROM user_table LIMIT 1")
    fun getUser(): Flow<RoomUser?>
}
