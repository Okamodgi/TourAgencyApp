// viewmodel/TravelAgencyViewModel.kt
package pnzgu.rmp.travelagencyapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import pnzgu.rmp.travelagencyapp.database.TravelAgencyRoomDatabase
import pnzgu.rmp.travelagencyapp.model.TravelAgency
import pnzgu.rmp.travelagencyapp.repository.TravelAgencyRepository

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class TravelAgencyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TravelAgencyRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val filteredAgencies: StateFlow<List<TravelAgency>>

    private val _filterType = MutableStateFlow(FilterType.ALL)
    val filterType: StateFlow<FilterType> = _filterType

    init {
        val db = TravelAgencyRoomDatabase.getInstance(application)
        repository = TravelAgencyRepository(db.travelAgencyDao())

        filteredAgencies = _searchQuery
            .debounce(300)
            .flatMapLatest { query ->
                when (_filterType.value) {
                    FilterType.ALL -> {
                        if (query.isBlank()) repository.getAllAgencies()
                        else repository.searchAgencies(query)
                    }
                    FilterType.HIGH_RATING -> {
                        repository.getAgenciesByMinRating(4.0)
                    }
                    FilterType.BY_COUNTRY -> {
                        if (query.isBlank()) repository.getAllAgencies()
                        else repository.getAgenciesByCountry(query)
                    }
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.Lazily,
                emptyList()
            )
    }

    fun getAgencyById(id: Long): Flow<TravelAgency?> = repository.getAgencyById(id)

    fun insert(agency: TravelAgency, onResult: (Long) -> Unit = {}) {
        viewModelScope.launch {
            onResult(repository.insert(agency))
        }
    }

    fun update(agency: TravelAgency, onResult: (Int) -> Unit = {}) {
        viewModelScope.launch {
            onResult(repository.update(agency))
        }
    }

    fun delete(agency: TravelAgency, onResult: (Int) -> Unit = {}) {
        viewModelScope.launch {
            onResult(repository.delete(agency))
        }
    }

    fun deleteMany(agencies: List<TravelAgency>, onResult: (Int) -> Unit = {}) {
        viewModelScope.launch {
            onResult(repository.deleteMany(agencies))
        }
    }

    fun saveAgency(
        id: Long,
        name: String,
        country: String,
        yearFounded: Int,
        rating: Double,
        website: String,
        description: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            if (id == 0L) {
                val agency = TravelAgency(
                    name = name,
                    country = country,
                    yearFounded = yearFounded,
                    rating = rating,
                    website = website,
                    description = description
                )
                repository.insert(agency)
            } else {
                repository.getAgencyById(id).first()?.let { existing ->
                    val updated = existing.copy(
                        name = name,
                        country = country,
                        yearFounded = yearFounded,
                        rating = rating,
                        website = website,
                        description = description
                    )
                    repository.update(updated)
                }
            }
            onDone()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterType(type: FilterType) {
        _filterType.value = type
    }

    fun processAgencies(action: (TravelAgency) -> Unit) {
        viewModelScope.launch {
            filteredAgencies.value.forEach(action)
        }
    }
}

enum class FilterType {
    ALL, HIGH_RATING, BY_COUNTRY
}