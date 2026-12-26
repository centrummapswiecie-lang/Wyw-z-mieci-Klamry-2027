package pl.klamry.smieci

import java.time.LocalDate

enum class Fraction(val label: String, val colorHex: Long) {
    ZMIESZANE("Zmieszane", 0xFF333333),
    TWORZYWA("Tworzywa", 0xFFFBC02D),
    PAPIER_SZKLO("Papier/Szkło", 0xFF1976D2),
    BIO("Bio", 0xFF6D4C41)
}

data class WasteEvent(
    val date: LocalDate,
    val fraction: Fraction
)

data class LocationGroup(
    val id: String,
    val name: String,
    val locations: List<String>,
    val schedule: Map<Fraction, Map<Int, List<Int>>>
)

object ScheduleData {
    private const val YEAR = 2027

    private val group1 = LocationGroup(
        id = "g1",
        name = "Dolne Wymiary, Klamry, Małe Łunawy, Nowawieś Chełmińska, Podwiesk, Wielkie Łunawy",
        locations = listOf(
            "Dolne Wymiary",
            "Klamry",
            "Małe Łunawy",
            "Nowawieś Chełmińska",
            "Podwiesk",
            "Wielkie Łunawy"
        ),
        schedule = mapOf(
            Fraction.ZMIESZANE to mapOf(
                1 to listOf(7, 20), 2 to listOf(3, 17), 3 to listOf(3, 17),
                4 to listOf(1, 14, 28), 5 to listOf(12, 26), 6 to listOf(9, 23),
                7 to listOf(7, 21), 8 to listOf(4, 18), 9 to listOf(1, 15, 29),
                10 to listOf(13, 27), 11 to listOf(10, 24), 12 to listOf(8, 21)
            ),
            Fraction.TWORZYWA to mapOf(
                1 to listOf(11), 2 to listOf(8), 3 to listOf(8),
                4 to listOf(5), 5 to listOf(4, 31), 6 to listOf(28),
                7 to listOf(26), 8 to listOf(23), 9 to listOf(20),
                10 to listOf(18), 11 to listOf(15), 12 to listOf(13)
            ),
            Fraction.PAPIER_SZKLO to mapOf(
                1 to listOf(9), 2 to listOf(5), 3 to listOf(5),
                4 to listOf(3, 30), 5 to listOf(29), 6 to listOf(25),
                7 to listOf(23), 8 to listOf(20), 9 to listOf(17),
                10 to listOf(15), 11 to listOf(13), 12 to listOf(10)
            ),
            Fraction.BIO to mapOf(
                1 to listOf(15), 2 to listOf(12), 3 to listOf(12),
                4 to listOf(9), 5 to listOf(8), 6 to listOf(4, 18),
                7 to listOf(2, 16, 30), 8 to listOf(13, 27), 9 to listOf(24),
                10 to listOf(22), 11 to listOf(19), 12 to listOf(17)
            )
        )
    )

    private val group2 = LocationGroup(
        id = "g2",
        name = "Dorposz Chełmiński, Łęg, Ostrów Świecki",
        locations = listOf(
            "Dorposz Chełmiński",
            "Łęg",
            "Ostrów Świecki"
        ),
        schedule = mapOf(
            Fraction.ZMIESZANE to mapOf(
                1 to listOf(12, 26), 2 to listOf(9, 23), 3 to listOf(9, 23),
                4 to listOf(6, 20), 5 to listOf(5, 18), 6 to listOf(1, 15, 29),
                7 to listOf(13, 27), 8 to listOf(10, 24), 9 to listOf(7, 21),
                10 to listOf(5, 19), 11 to listOf(3, 16, 30), 12 to listOf(14, 28)
            ),
            Fraction.TWORZYWA to mapOf(
                1 to listOf(12), 2 to listOf(9), 3 to listOf(9),
                4 to listOf(6), 5 to listOf(5), 6 to listOf(1, 29),
                7 to listOf(27), 8 to listOf(24), 9 to listOf(21),
                10 to listOf(19), 11 to listOf(16), 12 to listOf(14)
            ),
            Fraction.PAPIER_SZKLO to mapOf(
                1 to listOf(9), 2 to listOf(5), 3 to listOf(5),
                4 to listOf(3, 30), 5 to listOf(29), 6 to listOf(25),
                7 to listOf(23), 8 to listOf(20), 9 to listOf(17),
                10 to listOf(15), 11 to listOf(13), 12 to listOf(10)
            ),
            Fraction.BIO to mapOf(
                1 to listOf(15), 2 to listOf(12), 3 to listOf(12),
                4 to listOf(9), 5 to listOf(8), 6 to listOf(4, 18),
                7 to listOf(2, 16, 30), 8 to listOf(13, 27), 9 to listOf(24),
                10 to listOf(22), 11 to listOf(19), 12 to listOf(17)
            )
        )
    )

    private val group3 = LocationGroup(
        id = "g3",
        name = "Górne Wymiary, Kolno, Nowe Dobra",
        locations = listOf(
            "Górne Wymiary",
            "Kolno",
            "Nowe Dobra"
        ),
        schedule = mapOf(
            Fraction.ZMIESZANE to mapOf(
                1 to listOf(12, 26), 2 to listOf(9, 23), 3 to listOf(9, 23),
                4 to listOf(6, 20), 5 to listOf(5, 18), 6 to listOf(1, 15, 29),
                7 to listOf(13, 27), 8 to listOf(10, 24), 9 to listOf(7, 21),
                10 to listOf(5, 19), 11 to listOf(3, 16, 30), 12 to listOf(14, 28)
            ),
            Fraction.TWORZYWA to mapOf(
                1 to listOf(12), 2 to listOf(9), 3 to listOf(9),
                4 to listOf(6), 5 to listOf(5), 6 to listOf(1, 29),
                7 to listOf(27), 8 to listOf(24), 9 to listOf(21),
                10 to listOf(19), 11 to listOf(16), 12 to listOf(14)
            ),
            Fraction.PAPIER_SZKLO to mapOf(
                1 to listOf(22), 2 to listOf(19), 3 to listOf(19),
                4 to listOf(16), 5 to listOf(14), 6 to listOf(11),
                7 to listOf(9), 8 to listOf(6), 9 to listOf(3),
                10 to listOf(1, 29), 11 to listOf(26), 12 to listOf(23)
            ),
            Fraction.BIO to mapOf(
                1 to listOf(29), 2 to listOf(26), 3 to listOf(26),
                4 to listOf(23), 5 to listOf(21), 6 to listOf(11, 25),
                7 to listOf(9, 23), 8 to listOf(6, 20), 9 to listOf(10),
                10 to listOf(8), 11 to listOf(6), 12 to listOf(3, 31)
            )
        )
    )

    private val group4 = LocationGroup(
        id = "g4",
        name = "Bieńkówka, Borówno, Kałdus, Osnowo, Różnowo, Starogród, Starogród Dolny",
        locations = listOf(
            "Bieńkówka",
            "Borówno",
            "Kałdus",
            "Osnowo",
            "Różnowo",
            "Starogród",
            "Starogród Dolny"
        ),
        schedule = mapOf(
            Fraction.ZMIESZANE to mapOf(
                1 to listOf(13, 27), 2 to listOf(10, 24), 3 to listOf(10, 24),
                4 to listOf(7, 21), 5 to listOf(6, 19), 6 to listOf(2, 16, 30),
                7 to listOf(14, 28), 8 to listOf(11, 25), 9 to listOf(8, 22),
                10 to listOf(6, 20), 11 to listOf(4, 17), 12 to listOf(1, 15, 29)
            ),
            Fraction.TWORZYWA to mapOf(
                1 to listOf(25), 2 to listOf(22), 3 to listOf(22),
                4 to listOf(19), 5 to listOf(17), 6 to listOf(14),
                7 to listOf(12), 8 to listOf(9), 9 to listOf(6),
                10 to listOf(4), 11 to listOf(2, 29), 12 to listOf(27)
            ),
            Fraction.PAPIER_SZKLO to mapOf(
                1 to listOf(22), 2 to listOf(19), 3 to listOf(19),
                4 to listOf(16), 5 to listOf(14), 6 to listOf(11),
                7 to listOf(9), 8 to listOf(6), 9 to listOf(3),
                10 to listOf(1, 29), 11 to listOf(26), 12 to listOf(23)
            ),
            Fraction.BIO to mapOf(
                1 to listOf(29), 2 to listOf(26), 3 to listOf(26),
                4 to listOf(23), 5 to listOf(21), 6 to listOf(11, 25),
                7 to listOf(9, 23), 8 to listOf(6, 20), 9 to listOf(10),
                10 to listOf(8), 11 to listOf(6), 12 to listOf(3, 31)
            )
        )
    )

    val groups: List<LocationGroup> = listOf(group1, group2, group3, group4)

    val allLocations: List<String> = groups.flatMap { it.locations }.sorted()

    const val DEFAULT_LOCATION = "Klamry"

    fun getEventsForLocation(location: String): List<WasteEvent> {
        val group = groups.find { location in it.locations } ?: group1
        val events = mutableListOf<WasteEvent>()
        group.schedule.forEach { (fraction, months) ->
            months.forEach { (month, days) ->
                days.forEach { day ->
                    events.add(WasteEvent(LocalDate.of(YEAR, month, day), fraction))
                }
            }
        }
        return events.sortedWith(compareBy({ it.date }, { it.fraction.ordinal }))
    }

    fun getNextEvent(location: String, fromDate: LocalDate = LocalDate.now()): WasteEvent? {
        return getEventsForLocation(location).firstOrNull { !it.date.isBefore(fromDate) }
    }
}
```[cite: 1]

Kliknij **Commit changes...** → **Commit changes** i daj znać, jak zapiszesz — przejdziemy do **`ReminderScheduler.kt`** i plików pod widget.
