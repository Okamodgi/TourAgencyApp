// database/TravelAgencyRoomDatabase.kt
package pnzgu.rmp.travelagencyapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import pnzgu.rmp.travelagencyapp.dao.TravelAgencyDao
import pnzgu.rmp.travelagencyapp.model.TravelAgency

@Database(entities = [TravelAgency::class], version = 1, exportSchema = false)
abstract class TravelAgencyRoomDatabase : RoomDatabase() {
    abstract fun travelAgencyDao(): TravelAgencyDao

    companion object {
        @Volatile
        private var INSTANCE: TravelAgencyRoomDatabase? = null

        fun getInstance(context: Context): TravelAgencyRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TravelAgencyRoomDatabase::class.java,
                    "TravelAgency_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}