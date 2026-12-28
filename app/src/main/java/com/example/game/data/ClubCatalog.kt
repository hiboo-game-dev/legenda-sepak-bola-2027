package com.example.game.data

import androidx.compose.ui.graphics.Color
import com.example.data.local.PlayerUpgradeEntity
import com.example.game.model.Club
import com.example.game.model.KitColors
import com.example.game.model.PlayerProfile
import com.example.game.model.PositionGroup
import com.example.game.model.Stadium

/**
 * 100% original fictional clubs, stadiums, and athletes created exclusively
 * for Legenda Sepak Bola 2027. No third-party trademarks or real player likenesses.
 */
object ClubCatalog {

    val stadiums: List<Stadium> = listOf(
        Stadium(
            id = "gelora",
            name = "Stadion Nusantara Raya",
            city = "Jakarta",
            capacity = "88.000",
            grassLight = Color(0xFF1F8F45),
            grassDark = Color(0xFF197A39),
            trackColor = Color(0xFF8C2D2D),
            ledPrimary = Color(0xFFE63946),
            ledSecondary = Color(0xFFF6C344),
            floodlightColor = Color(0xFFFFF4D2),
            moodOverlay = Color(0x22071426),
            timeLabel = "Malam Tropis"
        ),
        Stadium(
            id = "dorado",
            name = "Arena Suria Emas",
            city = "Sevilla",
            capacity = "85.000",
            grassLight = Color(0xFF289643),
            grassDark = Color(0xFF217F37),
            trackColor = Color(0xFF20304A),
            ledPrimary = Color(0xFFF59E0B),
            ledSecondary = Color(0xFFFEF08A),
            floodlightColor = Color(0xFFFFD8A8),
            moodOverlay = Color(0x243A1C0A),
            timeLabel = "Senja Emas"
        ),
        Stadium(
            id = "metropoli",
            name = "Taman Utara Arena",
            city = "Bristol",
            capacity = "68.000",
            grassLight = Color(0xFF2EA44F),
            grassDark = Color(0xFF258C42),
            trackColor = Color(0xFF1E3A5F),
            ledPrimary = Color(0xFF38BDF8),
            ledSecondary = Color(0xFFFFFFFF),
            floodlightColor = Color(0xFFFFFFFF),
            moodOverlay = Color(0x0DFFFFFF),
            timeLabel = "Siang Cerah"
        ),
        Stadium(
            id = "imperial",
            name = "Kubah Bintang Timur",
            city = "Osaka",
            capacity = "72.000",
            grassLight = Color(0xFF18824A),
            grassDark = Color(0xFF136B3C),
            trackColor = Color(0xFF141E38),
            ledPrimary = Color(0xFF38BDF8),
            ledSecondary = Color(0xFFA855F7),
            floodlightColor = Color(0xFFCDEEFF),
            moodOverlay = Color(0x2C090E29),
            timeLabel = "Malam Kejuaraan"
        )
    )

    private fun buildSquad(
        clubId: String,
        baseRating: Int,
        names: List<String>
    ): List<PlayerProfile> {
        val specs = listOf(
            Triple(1, PositionGroup.GK, listOf(64, 40, 72, 54, 72, baseRating + 2)),
            Triple(2, PositionGroup.DEF, listOf(baseRating + 2, 52, 72, 68, baseRating, baseRating)),
            Triple(4, PositionGroup.DEF, listOf(baseRating - 5, 48, 70, 62, baseRating - 2, baseRating + 3)),
            Triple(5, PositionGroup.DEF, listOf(baseRating - 4, 46, 68, 60, baseRating - 1, baseRating + 2)),
            Triple(3, PositionGroup.DEF, listOf(baseRating + 3, 55, 73, 70, baseRating + 1, baseRating - 1)),
            Triple(6, PositionGroup.MID, listOf(baseRating - 2, 66, baseRating + 2, baseRating - 2, baseRating + 3, baseRating + 1)),
            Triple(8, PositionGroup.MID, listOf(baseRating, 72, baseRating + 3, baseRating + 1, baseRating + 2, baseRating - 4)),
            Triple(10, PositionGroup.MID, listOf(baseRating + 2, baseRating, baseRating + 4, baseRating + 4, baseRating, 58)),
            Triple(11, PositionGroup.FWD, listOf(baseRating + 5, baseRating + 1, 76, baseRating + 4, baseRating + 1, 48)),
            Triple(9, PositionGroup.FWD, listOf(baseRating + 2, baseRating + 5, 74, baseRating + 2, baseRating - 1, 46)),
            Triple(7, PositionGroup.FWD, listOf(baseRating + 4, baseRating + 2, 78, baseRating + 3, baseRating, 52)),
            Triple(14, PositionGroup.DEF, listOf(baseRating - 1, 50, 68, 64, baseRating + 1, baseRating - 1)),
            Triple(16, PositionGroup.MID, listOf(baseRating - 1, 70, baseRating, baseRating - 1, baseRating + 3, baseRating - 2)),
            Triple(19, PositionGroup.FWD, listOf(baseRating + 3, baseRating + 1, 70, baseRating + 1, baseRating + 2, 44))
        )
        return specs.mapIndexed { idx, (number, pos, stats) ->
            PlayerProfile(
                id = "${clubId}_p$number",
                name = names.getOrElse(idx) { "Pemain $number" },
                number = number,
                position = pos,
                speed = stats[0].coerceIn(40, 96),
                shooting = stats[1].coerceIn(38, 96),
                passing = stats[2].coerceIn(50, 96),
                dribbling = stats[3].coerceIn(48, 96),
                stamina = stats[4].coerceIn(60, 96),
                defending = stats[5].coerceIn(38, 96)
            )
        }
    }

    val clubs: List<Club> = listOf(
        Club(
            id = "garuda",
            name = "Rajawali Nusantara",
            shortName = "RJW",
            country = "Indonesia",
            rating = 84,
            homeKit = KitColors(
                primary = Color(0xFFD92638),
                secondary = Color(0xFFFFFFFF),
                shorts = Color(0xFFFFFFFF),
                gkPrimary = Color(0xFF10B981),
                gkSecondary = Color(0xFF064E3B),
                numberColor = Color(0xFFFFFFFF)
            ),
            awayKit = KitColors(
                primary = Color(0xFFF8FAFC),
                secondary = Color(0xFFD92638),
                shorts = Color(0xFFD92638),
                gkPrimary = Color(0xFFF59E0B),
                gkSecondary = Color(0xFF78350F),
                numberColor = Color(0xFFD92638)
            ),
            crowdPrimary = Color(0xFFE63946),
            crowdSecondary = Color(0xFFF8FAFC),
            squad = buildSquad(
                "garuda", 83,
                listOf(
                    "R. Gunawan", "B. Saputra", "H. Prakoso", "D. Mahendra", "F. Ramadhan",
                    "T. Kurniawan", "A. Setiawan", "Y. Darmawan", "S. Nugroho", "R. Wibowo", "E. Suryanto",
                    "G. Santoso", "I. Hakim", "K. Purnama"
                )
            )
        ),
        Club(
            id = "solaris",
            name = "Solaria FC",
            shortName = "SOL",
            country = "Iberia",
            rating = 89,
            homeKit = KitColors(
                primary = Color(0xFFF8FAFC),
                secondary = Color(0xFFF6C344),
                shorts = Color(0xFFF8FAFC),
                gkPrimary = Color(0xFF22C55E),
                gkSecondary = Color(0xFF14532D),
                numberColor = Color(0xFF0F172A)
            ),
            awayKit = KitColors(
                primary = Color(0xFF1E293B),
                secondary = Color(0xFFF6C344),
                shorts = Color(0xFF0F172A),
                gkPrimary = Color(0xFFF97316),
                gkSecondary = Color(0xFF7C2D12),
                numberColor = Color(0xFFF6C344)
            ),
            crowdPrimary = Color(0xFFF8FAFC),
            crowdSecondary = Color(0xFFF6C344),
            squad = buildSquad(
                "solaris", 87,
                listOf(
                    "C. Mendoza", "D. Salgado", "L. Navarro", "A. Serrano", "M. Ortega",
                    "J. Castillo", "P. Cabrera", "R. Paredes", "N. Morales", "T. Fuentes", "V. Herrera",
                    "S. Delgado", "E. Reyes", "G. Molina"
                )
            )
        ),
        Club(
            id = "albion",
            name = "Harbor City",
            shortName = "HBC",
            country = "Albion",
            rating = 88,
            homeKit = KitColors(
                primary = Color(0xFF38BDF8),
                secondary = Color(0xFFFFFFFF),
                shorts = Color(0xFFFFFFFF),
                gkPrimary = Color(0xFFEC4899),
                gkSecondary = Color(0xFF831843),
                numberColor = Color(0xFF0B1628)
            ),
            awayKit = KitColors(
                primary = Color(0xFF0F172A),
                secondary = Color(0xFF38BDF8),
                shorts = Color(0xFF0F172A),
                gkPrimary = Color(0xFFEAB308),
                gkSecondary = Color(0xFF713F12),
                numberColor = Color(0xFF38BDF8)
            ),
            crowdPrimary = Color(0xFF38BDF8),
            crowdSecondary = Color(0xFFFFFFFF),
            squad = buildSquad(
                "albion", 86,
                listOf(
                    "E. Barrett", "K. Dawson", "R. Harper", "J. Carter", "O. Fletcher",
                    "H. Mercer", "L. Bennett", "P. Graham", "C. Turner", "M. Brooks", "D. Foster",
                    "N. Hughes", "A. Cooper", "T. Warren"
                )
            )
        ),
        Club(
            id = "rosso",
            name = "Veloce Calcio",
            shortName = "VEL",
            country = "Italia",
            rating = 85,
            homeKit = KitColors(
                primary = Color(0xFFB91C1C),
                secondary = Color(0xFF111827),
                shorts = Color(0xFF111827),
                gkPrimary = Color(0xFF3B82F6),
                gkSecondary = Color(0xFF1E3A8A),
                numberColor = Color(0xFFFFFFFF),
                striped = true
            ),
            awayKit = KitColors(
                primary = Color(0xFFFFFFFF),
                secondary = Color(0xFFB91C1C),
                shorts = Color(0xFFFFFFFF),
                gkPrimary = Color(0xFF10B981),
                gkSecondary = Color(0xFF065F46),
                numberColor = Color(0xFFB91C1C)
            ),
            crowdPrimary = Color(0xFFDC2626),
            crowdSecondary = Color(0xFF111827),
            squad = buildSquad(
                "rosso", 84,
                listOf(
                    "L. Ferretti", "D. Conti", "F. Lombardi", "M. Rinaldi", "A. Moretti",
                    "I. Bellini", "T. Greco", "R. Marini", "G. De Luca", "S. Barbieri", "C. Galli",
                    "E. Fontana", "V. Santini", "N. Villa"
                )
            )
        ),
        Club(
            id = "blau",
            name = "Mar Blau Club",
            shortName = "MBC",
            country = "Katalan",
            rating = 87,
            homeKit = KitColors(
                primary = Color(0xFF1D4ED8),
                secondary = Color(0xFF9F1239),
                shorts = Color(0xFF1E3A8A),
                gkPrimary = Color(0xFFF59E0B),
                gkSecondary = Color(0xFF78350F),
                numberColor = Color(0xFFF6C344),
                striped = true
            ),
            awayKit = KitColors(
                primary = Color(0xFFFACC15),
                secondary = Color(0xFF1D4ED8),
                shorts = Color(0xFF1D4ED8),
                gkPrimary = Color(0xFF06B6D4),
                gkSecondary = Color(0xFF164E63),
                numberColor = Color(0xFF1D4ED8)
            ),
            crowdPrimary = Color(0xFF1D4ED8),
            crowdSecondary = Color(0xFF9F1239),
            squad = buildSquad(
                "blau", 85,
                listOf(
                    "M. Vidal", "J. Soler", "R. Camps", "P. Serra", "A. Puig",
                    "F. Roura", "D. Ferrer", "G. Roca", "L. Prat", "B. Duran", "H. Costa",
                    "I. Mas", "O. Pla", "S. Marti"
                )
            )
        ),
        Club(
            id = "stern",
            name = "Nordstern SC",
            shortName = "NST",
            country = "Bavaria",
            rating = 87,
            homeKit = KitColors(
                primary = Color(0xFFDC2626),
                secondary = Color(0xFFFFFFFF),
                shorts = Color(0xFFDC2626),
                gkPrimary = Color(0xFF14B8A6),
                gkSecondary = Color(0xFF134E4A),
                numberColor = Color(0xFFFFFFFF)
            ),
            awayKit = KitColors(
                primary = Color(0xFF18181B),
                secondary = Color(0xFF22D3EE),
                shorts = Color(0xFF18181B),
                gkPrimary = Color(0xFFF97316),
                gkSecondary = Color(0xFF7C2D12),
                numberColor = Color(0xFF22D3EE)
            ),
            crowdPrimary = Color(0xFFDC2626),
            crowdSecondary = Color(0xFFFFFFFF),
            squad = buildSquad(
                "stern", 85,
                listOf(
                    "M. Kruger", "J. Baumann", "D. Richter", "K. Hartmann", "A. Seidel",
                    "L. Weber", "T. Brandt", "F. Ziegler", "S. Albrecht", "H. Wolf", "N. Kraus",
                    "R. Vogt", "E. Beck", "P. Lorenz"
                )
            )
        ),
        Club(
            id = "samba",
            name = "Atlético Verão",
            shortName = "VER",
            country = "Brasil",
            rating = 86,
            homeKit = KitColors(
                primary = Color(0xFFFACC15),
                secondary = Color(0xFF16A34A),
                shorts = Color(0xFF1D4ED8),
                gkPrimary = Color(0xFF9333EA),
                gkSecondary = Color(0xFF581C87),
                numberColor = Color(0xFF14532D)
            ),
            awayKit = KitColors(
                primary = Color(0xFF1D4ED8),
                secondary = Color(0xFFFACC15),
                shorts = Color(0xFFFFFFFF),
                gkPrimary = Color(0xFF22C55E),
                gkSecondary = Color(0xFF14532D),
                numberColor = Color(0xFFFFFFFF)
            ),
            crowdPrimary = Color(0xFFFACC15),
            crowdSecondary = Color(0xFF16A34A),
            squad = buildSquad(
                "samba", 84,
                listOf(
                    "A. Teixeira", "D. Freitas", "G. Soares", "M. Duarte", "W. Mendes",
                    "B. Ribeiro", "L. Azevedo", "C. Barros", "T. Campos", "R. Monteiro", "S. Nogueira",
                    "E. Moura", "F. Pinto", "V. Rocha"
                )
            )
        ),
        Club(
            id = "sakura",
            name = "Kaze United",
            shortName = "KAZ",
            country = "Jepang",
            rating = 83,
            homeKit = KitColors(
                primary = Color(0xFF1E40AF),
                secondary = Color(0xFFEC4899),
                shorts = Color(0xFF172554),
                gkPrimary = Color(0xFFEF4444),
                gkSecondary = Color(0xFF7F1D1D),
                numberColor = Color(0xFFFFFFFF)
            ),
            awayKit = KitColors(
                primary = Color(0xFFFFF1F2),
                secondary = Color(0xFF1E40AF),
                shorts = Color(0xFF1E40AF),
                gkPrimary = Color(0xFF10B981),
                gkSecondary = Color(0xFF065F46),
                numberColor = Color(0xFF1E40AF)
            ),
            crowdPrimary = Color(0xFF2563EB),
            crowdSecondary = Color(0xFFF472B6),
            squad = buildSquad(
                "sakura", 82,
                listOf(
                    "Z. Hayashi", "Y. Fujimoto", "K. Morimoto", "T. Sakurai", "H. Inoue",
                    "W. Ogawa", "S. Takeda", "R. Nishida", "M. Kimura", "A. Ueno", "J. Matsuda",
                    "D. Endo", "N. Kondo", "G. Saito"
                )
            )
        )
    )

    fun getClub(id: String): Club = clubs.firstOrNull { it.id == id } ?: clubs.first()

    fun getStadium(id: String): Stadium = stadiums.firstOrNull { it.id == id } ?: stadiums.first()

    fun applyUpgrades(club: Club, upgrades: List<PlayerUpgradeEntity>): Club {
        if (upgrades.isEmpty()) return club
        val map = upgrades.associateBy { it.playerId }
        val updatedSquad = club.squad.map { p ->
            val u = map[p.id] ?: return@map p
            p.copy(
                speed = (p.speed + u.speedBonus).coerceIn(40, 99),
                shooting = (p.shooting + u.shootingBonus).coerceIn(40, 99),
                passing = (p.passing + u.passingBonus).coerceIn(40, 99),
                dribbling = (p.dribbling + u.dribblingBonus).coerceIn(40, 99),
                stamina = (p.stamina + u.staminaBonus).coerceIn(50, 99),
                defending = (p.defending + u.defendingBonus).coerceIn(40, 99)
            )
        }
        val avgOverall = updatedSquad.take(11).map { it.overall }.average().toInt()
        return club.copy(squad = updatedSquad, rating = avgOverall)
    }
}
