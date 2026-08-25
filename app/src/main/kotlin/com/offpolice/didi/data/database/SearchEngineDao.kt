package com.offpolice.didi.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchEngineDao {
    @Query("SELECT * FROM search_engines")
    fun getAllSearchEngines(): Flow<List<SearchEngineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchEngine(engine: SearchEngineEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSearchEngines(engines: List<SearchEngineEntity>)

    @Delete
    suspend fun deleteSearchEngine(engine: SearchEngineEntity)

    @Query("DELETE FROM search_engines WHERE id = :id")
    suspend fun deleteSearchEngineById(id: String)
}
