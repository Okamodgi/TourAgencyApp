package pnzgu.rmp.travelagencyapp.travelagencyinfo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import pnzgu.rmp.travelagencyapp.R
import pnzgu.rmp.travelagencyapp.viewmodel.TravelAgencyViewModel

class TravelAgencyInfoFragment : Fragment() {

    private lateinit var fragmentLayout: View

    // Поля для ввода данных (замените старые названия)
    private lateinit var agencyNameEditText: EditText
    private lateinit var countryEditText: EditText
    private lateinit var yearFoundedEditText: EditText
    private lateinit var ratingEditText: EditText
    private lateinit var websiteEditText: EditText
    private lateinit var descriptionEditText: EditText

    private lateinit var ageTextView: TextView
    private lateinit var btnSave: Button

    // Используем ViewModel для турагентств
    private val travelAgencyViewModel: TravelAgencyViewModel by navGraphViewModels(R.id.nav_graph)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        fragmentLayout = inflater.inflate(R.layout.fragment_travel_agency_info, container, false)


        // Инициализация полей (замените ID на свои)
        agencyNameEditText = fragmentLayout.findViewById(R.id.agencyName)
        countryEditText = fragmentLayout.findViewById(R.id.country)
        yearFoundedEditText = fragmentLayout.findViewById(R.id.yearFounded)
        ratingEditText = fragmentLayout.findViewById(R.id.rating)
        websiteEditText = fragmentLayout.findViewById(R.id.website)
        descriptionEditText = fragmentLayout.findViewById(R.id.description)


        ageTextView = fragmentLayout.findViewById(R.id.ageTextView)
        btnSave = fragmentLayout.findViewById(R.id.btnSave)

        // Получаем ID агентства из аргументов навигации
        val args = TravelAgencyInfoFragmentArgs.fromBundle(requireArguments())
        val agencyId = args.agencyId

        // Динамический расчет возраста при изменении года
        yearFoundedEditText.addTextChangedListener {
            updateAge()
        }

        // Если передан ID > 0, значит редактируем существующее агентство
        if (agencyId != 0L) { // [!code ++]
//        if (votingID != 0L) { // [!code --]
            viewLifecycleOwner.lifecycleScope.launch {
                // Получаем данные агентства из ViewModel
                val agency = travelAgencyViewModel.getAgencyById(agencyId).first() // [!code ++]
//                val voting = votingViewModel.getVotingByID(votingID).first() // [!code --]
                agency?.let {
                    // Заполняем поля данными
                    agencyNameEditText.setText(it.name)
                    countryEditText.setText(it.country)
                    yearFoundedEditText.setText(it.yearFounded.toString())
                    ratingEditText.setText(it.rating.toString())
                    websiteEditText.setText(it.website)
                    descriptionEditText.setText(it.description)
                    updateAge() // Рассчитываем и показываем возраст
                }
            }
        }

        // Обработчик кнопки сохранения
        btnSave.setOnClickListener {
            if (validateInput()) {
                val name = agencyNameEditText.text.toString()
                val country = countryEditText.text.toString()
                val yearFounded = yearFoundedEditText.text.toString().toIntOrNull() ?: 0
                val rating = ratingEditText.text.toString().toDoubleOrNull() ?: 0.0
                val website = websiteEditText.text.toString()
                val description = descriptionEditText.text.toString()

                // Проверка рейтинга (должен быть от 0 до 5)
                if (rating < 0 || rating > 5) {
                    Toast.makeText(
                        requireContext(),
                        "Рейтинг должен быть от 0 до 5",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                // Сохраняем через ViewModel
                travelAgencyViewModel.saveAgency(
                    id = agencyId, // [!code ++]
//                    id = votingID, // [!code --]
                    name = name,
                    country = country,
                    yearFounded = yearFounded,
                    rating = rating,
                    website = website,
                    description = description
                ) {
                    // После сохранения возвращаемся к списку
                    findNavController().navigate(R.id.travelAgencyList) // [!code ++]
                }
            }
        }

        return fragmentLayout
    }

    // Функция проверки заполненности полей
    private fun validateInput(): Boolean {
        return when {
            agencyNameEditText.text.isNullOrBlank() -> {
                showError("Введите название агентства")
                false
            }
            countryEditText.text.isNullOrBlank() -> {
                showError("Введите страну")
                false
            }
            yearFoundedEditText.text.isNullOrBlank() -> {
                showError("Введите год основания")
                false
            }
            ratingEditText.text.isNullOrBlank() -> {
                showError("Введите рейтинг")
                false
            }
            else -> true
        }
    }

    // Функция показа ошибки
    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    // Функция расчета и отображения возраста агентства
    private fun updateAge() {
        val yearText = yearFoundedEditText.text.toString()
        if (yearText.isNotBlank()) {
            val year = yearText.toIntOrNull()
            year?.let {
                val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                val age = currentYear - it
                ageTextView.text = getString(R.string.age_format, age)

                // Подсветка в зависимости от возраста
                val ageColor = when {
                    age < 5 -> R.color.green // Новые
                    age < 15 -> R.color.orange // Опытные
                    else -> R.color.red // Старейшие
                }
                ageTextView.setTextColor(resources.getColor(ageColor))
            }
        } else {
            ageTextView.text = getString(R.string.age_format, 0)
        }
    }
}