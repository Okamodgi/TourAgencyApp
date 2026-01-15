// model/TravelAgency.kt
package pnzgu.rmp.travelagencyapp.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "travel_agency_table",
    indices = [Index(value = ["name"], unique = true)]
)
data class TravelAgency(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,          // Название агентства
    val country: String,       // Страна
    val yearFounded: Int,      // Год основания
    val rating: Double,        // Рейтинг
    val website: String = "",  // Веб-сайт
    val description: String = "" // Описание
) {
    // Рассчитанный возраст агентства
    val age: Int
        get() = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - yearFounded

    // Категория по возрасту
    val category: String
        get() = when (age) {
            in 0..5 -> "Новое"
            in 6..15 -> "Опытное"
            else -> "Старейшее"
        }
}