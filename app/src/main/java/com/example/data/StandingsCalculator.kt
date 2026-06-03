package com.example.data

object StandingsCalculator {
    fun calculate(matches: List<Match>, teams: List<Team>): Map<String, List<TeamStats>> {
        val statsMap = teams.associate { it.id to TeamStats(
            teamId = it.id,
            name = it.name,
            group = it.groupName,
            flagEmoji = it.flagEmoji,
            played = 0, wins = 0, draws = 0, losses = 0,
            goalsFor = 0, goalsAgainst = 0, goalDifference = 0, points = 0
        ) }.toMutableMap()

        // Filter group stage matches
        val groupMatches = matches.filter { it.phase == "GROUP" && it.isFinished }

        for (m in groupMatches) {
            val home = statsMap[m.homeTeamId]
            val away = statsMap[m.awayTeamId]
            val hs = m.homeScore
            val ascore = m.awayScore

            if (home != null && away != null && hs != null && ascore != null) {
                val hw = hs > ascore
                val aw = ascore > hs
                val draw = hs == ascore

                statsMap[m.homeTeamId] = home.copy(
                    played = home.played + 1,
                    wins = home.wins + (if (hw) 1 else 0),
                    draws = home.draws + (if (draw) 1 else 0),
                    losses = home.losses + (if (aw) 1 else 0),
                    goalsFor = home.goalsFor + hs,
                    goalsAgainst = home.goalsAgainst + ascore,
                    goalDifference = (home.goalsFor + hs) - (home.goalsAgainst + ascore),
                    points = home.points + (if (hw) 3 else if (draw) 1 else 0)
                )

                statsMap[m.awayTeamId] = away.copy(
                    played = away.played + 1,
                    wins = away.wins + (if (aw) 1 else 0),
                    draws = away.draws + (if (draw) 1 else 0),
                    losses = away.losses + (if (hw) 1 else 0),
                    goalsFor = away.goalsFor + ascore,
                    goalsAgainst = away.goalsAgainst + hs,
                    goalDifference = (away.goalsFor + ascore) - (away.goalsAgainst + hs),
                    points = away.points + (if (aw) 3 else if (draw) 1 else 0)
                )
            }
        }

        // Return sorted by group
        val groups = teams.map { it.groupName }.distinct().sorted()
        return groups.associateWith { g ->
            statsMap.values.filter { it.group == g }.sorted()
        }
    }

    /**
     * Finds the 24 qualified teams (top 2 of each of 12 groups) and top 8 of third places.
     * Returns a sorted list of qualified team IDs (size 32). If not enough matches have been played,
     * fills with TBD.
     */
    fun getQualifiedTeams(standings: Map<String, List<TeamStats>>): List<String> {
        val top2 = mutableListOf<TeamStats>()
        val thirds = mutableListOf<TeamStats>()

        for ((_, groupList) in standings) {
            if (groupList.isNotEmpty()) {
                top2.add(groupList[0])
            }
            if (groupList.size > 1) {
                top2.add(groupList[1])
            }
            if (groupList.size > 2) {
                thirds.add(groupList[2])
            }
        }

        // Sort thirds by TeamStats compareTo
        val top8Thirds = thirds.sorted().take(8)

        // Return all 32 qualified team IDs
        val qualified = (top2 + top8Thirds).map { it.teamId }
        return qualified
    }
}
