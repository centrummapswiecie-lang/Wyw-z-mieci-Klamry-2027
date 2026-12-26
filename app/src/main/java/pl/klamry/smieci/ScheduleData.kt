package pl.klamry.smieci

import java.time.LocalDate

enum class WasteFraction(val label: String, val colorHex: Long) {
    MIXED("Zmieszane", 0xFF2B2B2B),
    PLASTIC("Tworzywa", 0xFFEAB308),
    PAPER_GLASS("Papier / szkło", 0xFF2563EB),
    BIO("Bio", 0xFF78350F)
}

data class PickupEvent(
    val date: LocalDate,
    val fraction: WasteFraction
)

object ScheduleData {
    private const val YEAR = 2027

    private val rawSchedule: Map<WasteFraction, Map<Int, List<Int>>> = mapOf(
        WasteFraction.MIXED to mapOf(
            1 to listOf(7, 20),
            2 to listOf(3, 17),
            3 to listOf(3, 17),
            4 to listOf(1, 14, 28),
            5 to listOf(12, 26),
            6 to listOf(9, 23),
            7 to listOf(7, 21),
            8 to listOf(4, 18),
            9 to listOf(1, 15, 29),
            10 to listOf(13, 27),
            11 to listOf(10, 24),
            12 to listOf(8, 21)
        ),
        WasteFraction.PLASTIC to mapOf(
            1 to listOf(11),
            2 to listOf(8),
            3 to listOf(8),
            4 to listOf(5),
            5 to listOf(4, 31),
            6 to listOf(28),
            7 to listOf(26),
            8 to listOf(23),
            9 to listOf(20),
            10 to listOf(18),
            11 to listOf(15),
            12 to listOf(13)
        ),
        WasteFraction.PAPER_GLASS to mapOf(
            1 to listOf(9),
            2 to listOf(5),
            3 to listOf(5),
            4 to listOf(3, 30),
            5 to listOf(29),
            6 to listOf(25),
            7 to listOf(23),
            8 to listOf(20),
            9 to listOf(17),
            10 to listOf(15),
            11 to listOf(13),
            12 to listOf(10)
        ),
        WasteFraction.BIO to mapOf(
            1 to listOf(15),
            2 to listOf(12),
            3 to listOf(12),
            4 to listOf(9),
            5 to listOf(8),
            6 to listOf(4, 18),
            7 to listOf(2, 16, 30),
            8 to listOf(13, 27),
            9 to listOf(24),
            10 to listOf(22),
            11 to listOf(19),
            12 to listOf(17)
        )
    )

    val allEvents: List<PickupEvent> by lazy {
        rawSchedule.flatMap { (fraction, months) ->
            months.flatMap { (month, days) ->
                days.map { day -> PickupEvent(LocalDate.of(YEAR, month, day), fraction) }
            }
        }.sortedBy { it.date }
    }
}
