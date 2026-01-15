// dao/TravelAgencyDao.kt
package pnzgu.rmp.travelagencyapp.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pnzgu.rmp.travelagencyapp.model.TravelAgency

@Dao
interface TravelAgencyDao {
    @Query("SELECT * FROM travel_agency_table")
    fun getAllAgencies(): Flow<List<TravelAgency>>

    @Query("SELECT * FROM travel_agency_table WHERE id = :id LIMIT 1")
    fun getAgencyById(id: Long): Flow<TravelAgency?>

    @Query("SELECT * FROM travel_agency_table WHERE name LIKE '%' || :query || '%' OR country LIKE '%' || :query || '%'")
    fun searchAgencies(query: String): Flow<List<TravelAgency>>

    @Query("SELECT * FROM travel_agency_table WHERE rating >= :minRating")
    fun getAgenciesByMinRating(minRating: Double): Flow<List<TravelAgency>>

    @Query("SELECT * FROM travel_agency_table WHERE country = :country")
    fun getAgenciesByCountry(country: String): Flow<List<TravelAgency>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(agency: TravelAgency): Long

    @Update
    suspend fun update(agency: TravelAgency): Int

    @Delete
    suspend fun delete(agency: TravelAgency): Int

    @Delete
    suspend fun deleteMany(agencies: List<TravelAgency>): Int
}