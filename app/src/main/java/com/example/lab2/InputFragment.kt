package com.example.lab2

import android.content.Context
import android.content.Intent
import android.widget.Toast
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class InputFragment : Fragment() {

    private val viewModel: ShapeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_input, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ініціалізація елементів інтерфейсу
        val cbArea       = view.findViewById<CheckBox>(R.id.cbArea)
        val cbPerimeter  = view.findViewById<CheckBox>(R.id.cbPerimeter)
        val rgShape      = view.findViewById<RadioGroup>(R.id.rgShape)
        val rbCircle     = view.findViewById<RadioButton>(R.id.rbCircle)
        val rbRectangle  = view.findViewById<RadioButton>(R.id.rbRectangle)
        val rbTriangle   = view.findViewById<RadioButton>(R.id.rbTriangle)
        val tvError      = view.findViewById<TextView>(R.id.tvError)
        val btnOk        = view.findViewById<Button>(R.id.btnOk)
        val btnOpen      = view.findViewById<Button>(R.id.btnOpen)

        // Відновлення стану
        val initial = viewModel.uiState.value
        cbArea.isChecked      = initial.showArea
        cbPerimeter.isChecked = initial.showPerimeter
        when (initial.selectedShape) {
            Shape.CIRCLE    -> rbCircle.isChecked    = true
            Shape.RECTANGLE -> rbRectangle.isChecked = true
            Shape.TRIANGLE  -> rbTriangle.isChecked  = true
        }

        // Слухачі змін
        cbArea.setOnCheckedChangeListener      { _, checked -> viewModel.onAreaChecked(checked) }
        cbPerimeter.setOnCheckedChangeListener { _, checked -> viewModel.onPerimeterChecked(checked) }

        rgShape.setOnCheckedChangeListener { _, checkedId ->
            val shape = when (checkedId) {
                R.id.rbCircle    -> Shape.CIRCLE
                R.id.rbRectangle -> Shape.RECTANGLE
                R.id.rbTriangle  -> Shape.TRIANGLE
                else             -> Shape.CIRCLE
            }
            viewModel.onShapeSelected(shape)
        }

        // Логіка кнопки OK: Збереження та перехід
        btnOk.setOnClickListener {
            val selectedId = rgShape.checkedRadioButtonId
            val shapeName = view.findViewById<RadioButton>(selectedId)?.text.toString()
            val info = "Фігура: $shapeName, Площа: ${cbArea.isChecked}, Периметр: ${cbPerimeter.isChecked}"

            // Запис у файл
            saveDataToFile(info)

            viewModel.confirm()
            val state = viewModel.uiState.value
            if (state.showResult) {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, ResultFragment())
                    .addToBackStack("input")
                    .commit()
            }
        }

        // Логіка кнопки Відкрити
        btnOpen.setOnClickListener {
            val intent = Intent(requireContext(), ViewActivity::class.java)
            startActivity(intent)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                tvError.text       = state.error ?: ""
                tvError.visibility = if (state.error != null) View.VISIBLE else View.GONE
            }
        }
    }

    // Допоміжний метод для запису
    private fun saveDataToFile(dataToSave: String) {
        try {
            val fileOutputStream = requireContext().openFileOutput("lab3_data.txt", Context.MODE_APPEND)
            fileOutputStream.write("$dataToSave\n".toByteArray())
            fileOutputStream.close()
            Toast.makeText(requireContext(), "Дані збережено успішно!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Помилка збереження", Toast.LENGTH_SHORT).show()
        }
    }
}