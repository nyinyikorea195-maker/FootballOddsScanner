package com.example.footballoddsscanner

import kotlinx.coroutines.flow.Flow

class FootballRepository(private val dao: MatchRecordDao) {
    fun observeRecords(): Flow<List<MatchRecordEntity>> = dao.observeAll()

    suspend fun saveMatch(match: MatchOddsUiModel) {
        val entity = MatchRecordEntity(
            id = match.id,
            competitionName = match.competition.name,
            homeTeam = match.homeTeam,
            awayTeam = match.awayTeam,
            homeGoals = match.homeGoals,
            awayGoals = match.awayGoals,
            bodyHandicap = match.bodyHandicap,
            bodyJuice = match.bodyJuice,
            ouLine = match.ouLine,
            ruleModeName = match.ruleMode.name,
            savedAtMillis = System.currentTimeMillis()
        )
        dao.upsert(entity)
    }
}
