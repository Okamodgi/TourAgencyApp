package pnzgu.rmp.travelagencyapp.travelagencylist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import pnzgu.rmp.travelagencyapp.R
import pnzgu.rmp.travelagencyapp.adapter.TravelAgencyAdapter
import pnzgu.rmp.travelagencyapp.viewmodel.TravelAgencyViewModel
import pnzgu.rmp.travelagencyapp.viewmodel.FilterType

class TravelAgencyListFragment : Fragment() {

    private lateinit var fragmentLayout: View
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAdd: Button
    private lateinit var btnDelete: Button
    private lateinit var searchEditText: EditText
    private lateinit var spinnerFilter: Spinner
    private lateinit var adapter: TravelAgencyAdapter

    private val travelAgencyViewModel: TravelAgencyViewModel by navGraphViewModels(R.id.nav_graph)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        fragmentLayout = inflater.inflate(R.layout.fragment_travel_agency_list, container, false)

        // Инициализация элементов UI
        recyclerView = fragmentLayout.findViewById(R.id.recyclerAgencies)
        btnAdd = fragmentLayout.findViewById(R.id.btnAdd)
        btnDelete = fragmentLayout.findViewById(R.id.btnDelete)
        searchEditText = fragmentLayout.findViewById(R.id.searchAgency)
        spinnerFilter = fragmentLayout.findViewById(R.id.spinnerFilter)

        // Настройка RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = TravelAgencyAdapter { agencyId ->
            val action = TravelAgencyListFragmentDirections
                .actionAgencyListToAgencyInfo(agencyId)
            findNavController().navigate(action)
        }
        recyclerView.adapter = adapter

        // Настройка Spinner для фильтров
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.filter_options,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerFilter.adapter = adapter
        }

        setupObservers()
        setupListeners()

        return fragmentLayout
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Наблюдаем за отфильтрованным списком агентств
                launch {
                    travelAgencyViewModel.filteredAgencies.collect { agencies ->
                        adapter.setList(agencies)
                        // Показываем/скрываем текст "список пуст"
                        val emptyText = fragmentLayout.findViewById<TextView>(R.id.tvEmptyList)
                        emptyText.visibility = if (agencies.isEmpty()) View.VISIBLE else View.GONE
                    }
                }

                // Наблюдаем за поисковым запросом
                launch {
                    travelAgencyViewModel.searchQuery.collect { query ->
                        if (searchEditText.text.toString() != query) {
                            searchEditText.setText(query)
                            searchEditText.setSelection(query.length)
                        }
                    }
                }
            }
        }
    }

    private fun setupListeners() {
        // Кнопка добавления нового агентства
        btnAdd.setOnClickListener {
            val action = TravelAgencyListFragmentDirections
                .actionAgencyListToAgencyInfo(0L)
            findNavController().navigate(action)
        }

        // Кнопка удаления выбранных агентств
        btnDelete.setOnClickListener {
            val selectedAgencies = adapter.getSelectedAgencies()
            if (selectedAgencies.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Выделите элементы для удаления",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }
            travelAgencyViewModel.deleteMany(selectedAgencies)
            adapter.clearSelection()
        }

        // Поиск с задержкой
        searchEditText.addTextChangedListener { text ->
            travelAgencyViewModel.setSearchQuery(text.toString())
        }

        // Выбор фильтра
        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> travelAgencyViewModel.setFilterType(FilterType.ALL)
                    1 -> travelAgencyViewModel.setFilterType(FilterType.HIGH_RATING)
                    2 -> travelAgencyViewModel.setFilterType(FilterType.BY_COUNTRY)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Ничего не делаем
            }
        }
    }

    // Очистка выделения при возвращении на фрагмент
    override fun onResume() {
        super.onResume()
        adapter.clearSelection()
    }
}