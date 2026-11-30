package com.example.zereiodia.view

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zereiodia.R
import com.example.zereiodia.adapter.TaskAdapter
import com.example.zereiodia.data.AppDatabase
import com.example.zereiodia.data.TaskRepository
import com.example.zereiodia.data.UserPreferencesRepository
import com.example.zereiodia.data.dataStore
import com.example.zereiodia.databinding.ActivityMainBinding
import com.example.zereiodia.model.Task
import com.example.zereiodia.viewmodel.TodoViewModel
import com.example.zereiodia.viewmodel.TodoViewModelFactory
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter
    private var selectedDueDate: String? = null

    private val viewModel: TodoViewModel by viewModels {
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao())
        val preferencesRepository = UserPreferencesRepository(applicationContext.dataStore)
        TodoViewModelFactory(repository, preferencesRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Infla o layout usando View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {

        // Inicializa o adapter passando a task que ele deve repassar para o ViewModel
        adapter = TaskAdapter (
            onTaskChecked = {task -> viewModel.toggleTask(task)},
            onTaskDeleted = {task -> showDeleteConfirmationDialog(task)}
        )

        // Define que a lista deve ser na vertical
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun setupListeners() {

        // Abre o seletor de data
        binding.tilTaskInput.setEndIconOnClickListener {
            showDatePicker()
        }

        // Ação de clique do botão Adicionar
        binding.btnAddTask.setOnClickListener {
            val text = binding.etTaskTitle.text?.toString().orEmpty()
            if (text.isNotBlank()) {
                viewModel.addTask(text, selectedDueDate)
                binding.etTaskTitle.text?.clear() // limpa o campo depois de digitar

                // Reseta a data selecionada e a mensagem de apoio para a próxima tarefa
                selectedDueDate = null
                binding.tilTaskInput.helperText = null
            }
        }

        // Ação de clique do botão flutuante para abrir as estatísticas
        binding.btnOpenStatistics.setOnClickListener {
            openStatisticsFragment()
        }

        // Ação de clique do botão de ordenação/filtro
        binding.btnSort.setOnClickListener {
            showSortDialog()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.tasks.collect { tasks ->
                        adapter.submitList(tasks)
                    }
                }

                launch {
                    viewModel.sortOrder.collect { order ->
                        binding.btnSort.text = when (order) {
                            "TITLE" -> getString(R.string.sort_btn_title)
                            "DUE_DATE" -> getString(R.string.sort_btn_due_date)
                            else -> getString(R.string.sort_btn_default)
                        }
                    }
                }
            }
        }
    }

    private fun setupEdgeToEdge() {

        val initialPaddingLeft = binding.main.paddingLeft
        val initialPaddingTop = binding.main.paddingTop
        val initialPaddingRight = binding.main.paddingRight
        val initialPaddingBottom = binding.main.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars())
            view.setPadding (
                initialPaddingLeft + systemBars.left,
                initialPaddingTop + systemBars.top,
                initialPaddingRight + systemBars.right,
                initialPaddingBottom + systemBars.bottom
            )
            insets
        }
    }

    private fun showDeleteConfirmationDialog(task: Task) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(getString(R.string.dialog_delete_message, task.title))
            .setPositiveButton(R.string.dialog_confirm) {_, _ -> viewModel.deleteTask(task)} // só exclui se o usuário confimar
            .setNegativeButton(R.string.dialog_cancel, null) // fecha o diálogo se o usuário cancelar
            .show()
    }

    private fun showDatePicker() {
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.from(MaterialDatePicker.todayInUtcMilliseconds()))
            .build()

        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.date_picker_title))
            .setCalendarConstraints(constraints)
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }

            val formattedDate = formatter.format(Date(selection))
            selectedDueDate = formattedDate
            binding.tilTaskInput.helperText = getString(R.string.task_due_date, formattedDate)
        }

        datePicker.show(supportFragmentManager, "DATE_PICKER")
    }

    private fun openStatisticsFragment() {
        supportFragmentManager.beginTransaction()
            .replace(android.R.id.content, StatisticsFragment())
            .addToBackStack(null) // permite que o botão "Voltar" retorne para a lista de tarefas
            .commit()
    }

    private fun showSortDialog() {
        val options = arrayOf(
            getString(R.string.sort_option_default),
            getString(R.string.sort_option_title),
            getString(R.string.sort_option_due_date)
        )

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.sort_dialog_title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> viewModel.updateSortOrder("DEFAULT")
                    1 -> viewModel.updateSortOrder("TITLE")
                    2 -> viewModel.updateSortOrder("DUE_DATE")
                }
            }

            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }
}