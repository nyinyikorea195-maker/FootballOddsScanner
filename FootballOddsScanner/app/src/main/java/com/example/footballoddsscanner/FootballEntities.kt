package com.example.footballoddsscanner

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "match_records")
data class MatchRecordEntity(
    @PrimaryKey val id: String,
    val competitionName: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeGoals: Int?,
    val awayGoals: Int?,
    val bodyHandicap: Double,
    val bodyJuice: Double,
    val ouLine: Double,
    val ruleModeName: String,
    val savedAtMillis: Long
)

@Dao
interface MatchRecordDao {
    @Query("SELECT * FROM match_records ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<MatchRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: MatchRecordEntity)
}
