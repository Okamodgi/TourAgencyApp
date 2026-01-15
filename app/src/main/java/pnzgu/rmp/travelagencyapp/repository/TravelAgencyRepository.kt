// repository/TravelAgencyRepository.kt
package pnzgu.rmp.travelagencyapp.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import pnzgu.rmp.travelagencyapp.dao.TravelAgencyDao
import pnzgu.rmp.travelagencyapp.model.TravelAgency

class TravelAgencyRepository(private val dao: TravelAgencyDao) {
    fun getAllAgencies(): Flow<List<TravelAgency>> = dao.getAllAgencies()

    fun getAgencyById(id: Long): Flow<TravelAgency?> = dao.getAgencyById(id)

    fun searchAgencies(query: String): Flow<List<TravelAgency>> = dao.searchAgencies(query)

    fun getAgenciesByMinRating(minRating: Double): Flow<List<TravelAgency>> =
        dao.getAgenciesByMinRating(minRating)

    fun getAgenciesByCountry(country: String): Flow<List<TravelAgency>> =
        dao.getAgenciesByCountry(country)

    suspend fun insert(agency: TravelAgency): Long = withContext(Dispatchers.IO) {
        dao.insert(agency)
    }

    suspend fun update(agency: TravelAgency): Int = withContext(Dispatchers.IO) {
        dao.update(agency)
    }

    suspend fun delete(agency: TravelAgency): Int = withContext(Dispatchers.IO) {
        dao.delete(agency)
    }

    suspend fun deleteMany(agencies: List<TravelAgency>): Int = withContext(Dispatchers.IO) {
        dao.deleteMany(agencies)
    }
}