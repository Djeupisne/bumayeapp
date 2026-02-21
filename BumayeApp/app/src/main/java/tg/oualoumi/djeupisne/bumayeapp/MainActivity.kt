package tg.oualoumi.djeupisne.bumayeapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import tg.oualoumi.djeupisne.bumayeapp.adapters.ClientAdapter
import tg.oualoumi.djeupisne.bumayeapp.data.ClientRepository
import tg.oualoumi.djeupisne.bumayeapp.models.Client
import tg.oualoumi.djeupisne.bumayeapp.utils.Validator
import java.text.NumberFormat
import java.util.*
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var tvTotalClients: TextView
    private lateinit var tvTotalBalance: TextView
    private lateinit var tvTodayOrders: TextView
    private lateinit var etSearch: TextInputEditText
    private lateinit var btnFilter: MaterialButton
    private lateinit var tvEmptyList: TextView
    private lateinit var actionToolbar: View
    private lateinit var btnEdit: MaterialButton
    private lateinit var btnDelete: MaterialButton
    private lateinit var btnBack: MaterialButton

    private lateinit var clientRepository: ClientRepository

    private lateinit var clientAdapter: ClientAdapter
    private val allClients = mutableListOf<Client>()
    private val displayedClients = mutableListOf<Client>()

    private var currentFilter = FilterType.ALL
    private var currentSort = SortType.NAME_ASC
    private var selectedClient: Client? = null
    private var searchView: SearchView? = null

    private val currencyFormat = NumberFormat.getNumberInstance(Locale.FRANCE)

    enum class FilterType {
        ALL, PENDING, PAID, OVERDUE
    }

    enum class SortType {
        NAME_ASC, NAME_DESC, DATE_ASC, DATE_DESC, BALANCE_ASC, BALANCE_DESC
    }

    private val addClientLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadClients()
            Toast.makeText(this, getString(R.string.msg_client_added), Toast.LENGTH_SHORT).show()
        }
    }

    private val editClientLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadClients()
            clearSelection()
            Toast.makeText(this, getString(R.string.msg_client_updated), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        clientRepository = ClientRepository(this)

        initViews()
        setupRecyclerView()
        setupListeners()
        loadClients()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        val searchItem = menu.findItem(R.id.action_search)
        searchView = searchItem.actionView as SearchView
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterAndSortClients(newText ?: "")
                return true
            }
        })
        updateFilterMenuItems(menu)
        return true
    }

    private fun updateFilterMenuItems(menu: Menu) {
        val filterMenu = menu.findItem(R.id.action_filter)
        filterMenu.subMenu?.let { subMenu ->
            for (i in 0 until subMenu.size()) {
                subMenu.getItem(i).isChecked = false
            }
            when (currentFilter) {
                FilterType.ALL -> subMenu.findItem(R.id.filter_all).isChecked = true
                FilterType.PENDING -> subMenu.findItem(R.id.filter_pending).isChecked = true
                FilterType.PAID -> subMenu.findItem(R.id.filter_paid).isChecked = true
                FilterType.OVERDUE -> subMenu.findItem(R.id.filter_overdue).isChecked = true
            }
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        updateFilterMenuItems(menu)
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val query = searchView?.query?.toString() ?: etSearch.text.toString()
        when (item.itemId) {
            R.id.sort_name_asc -> {
                currentSort = SortType.NAME_ASC
                filterAndSortClients(query)
                showToast(getString(R.string.sort_by_name) + " (" + getString(R.string.sort_ascending) + ")")
            }
            R.id.sort_name_desc -> {
                currentSort = SortType.NAME_DESC
                filterAndSortClients(query)
                showToast(getString(R.string.sort_by_name) + " (" + getString(R.string.sort_descending) + ")")
            }
            R.id.sort_date_asc -> {
                currentSort = SortType.DATE_ASC
                filterAndSortClients(query)
                showToast(getString(R.string.sort_by_date) + " (" + getString(R.string.sort_ascending) + ")")
            }
            R.id.sort_date_desc -> {
                currentSort = SortType.DATE_DESC
                filterAndSortClients(query)
                showToast(getString(R.string.sort_by_date) + " (" + getString(R.string.sort_descending) + ")")
            }
            R.id.sort_balance_asc -> {
                currentSort = SortType.BALANCE_ASC
                filterAndSortClients(query)
                showToast(getString(R.string.sort_by_balance) + " (" + getString(R.string.sort_ascending) + ")")
            }
            R.id.sort_balance_desc -> {
                currentSort = SortType.BALANCE_DESC
                filterAndSortClients(query)
                showToast(getString(R.string.sort_by_balance) + " (" + getString(R.string.sort_descending) + ")")
            }
            R.id.filter_all -> setFilter(FilterType.ALL, getString(R.string.filter_all))
            R.id.filter_pending -> setFilter(FilterType.PENDING, getString(R.string.filter_pending))
            R.id.filter_paid -> setFilter(FilterType.PAID, getString(R.string.filter_paid))
            R.id.filter_overdue -> setFilter(FilterType.OVERDUE, getString(R.string.filter_overdue))
            R.id.action_settings -> showToast(getString(R.string.action_settings))
            R.id.action_about -> showAboutDialog()
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    private fun setFilter(filterType: FilterType, message: String) {
        currentFilter = filterType
        filterAndSortClients(searchView?.query?.toString() ?: etSearch.text.toString())
        invalidateOptionsMenu()
        showToast(getString(R.string.filter_all) + ": $message")
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.action_about))
            .setMessage(getString(R.string.about_description))
            .setPositiveButton(getString(R.string.btn_ok), null)
            .show()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        fabAdd = findViewById(R.id.fabAdd)
        tvTotalClients = findViewById(R.id.tvTotalClients)
        tvTotalBalance = findViewById(R.id.tvTotalBalance)
        tvTodayOrders = findViewById(R.id.tvTodayOrders)
        etSearch = findViewById(R.id.etSearch)
        btnFilter = findViewById(R.id.btnFilter)
        tvEmptyList = findViewById(R.id.tvEmptyList)
        actionToolbar = findViewById(R.id.actionToolbar)
        btnEdit = findViewById(R.id.btnEdit)
        btnDelete = findViewById(R.id.btnDelete)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun setupRecyclerView() {
        clientAdapter = ClientAdapter(
            displayedClients,
            onItemClick = { client ->
                if (selectedClient?.id == client.id) {
                    clearSelection()
                } else {
                    selectedClient = client
                    updateButtonStates()
                }
            },
            onItemLongClick = { client ->
                showOptionsDialog(client)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = clientAdapter
    }

    private fun setupListeners() {
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditClientActivity::class.java)
            addClientLauncher.launch(intent)
        }
        btnEdit.setOnClickListener {
            selectedClient?.let { client ->
                val intent = Intent(this, AddEditClientActivity::class.java)
                intent.putExtra("CLIENT", client)
                editClientLauncher.launch(intent)
            }
        }
        btnDelete.setOnClickListener {
            selectedClient?.let { client ->
                showDeleteDialog(client)
            }
        }
        btnBack.setOnClickListener {
            clearSelection()
        }
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterAndSortClients(s?.toString() ?: "")
            }
        })
        btnFilter.setOnClickListener {
            showFilterDialog()
        }
    }

    private fun loadClients() {
        allClients.clear()
        allClients.addAll(clientRepository.getAllClients())
        filterAndSortClients(searchView?.query?.toString() ?: etSearch.text.toString())
        updateStatistics()
        updateEmptyState()
    }

    private fun filterAndSortClients(searchQuery: String) {
        var filteredList = allClients.toList()
        if (searchQuery.isNotEmpty()) {
            filteredList = filteredList.filter { client ->
                client.nomPrenoms.contains(searchQuery, ignoreCase = true) ||
                        client.telephone.contains(searchQuery, ignoreCase = true)
            }
        }
        filteredList = when (currentFilter) {
            FilterType.ALL -> filteredList
            FilterType.PENDING -> filteredList.filter { it.reste > 0 }
            FilterType.PAID -> filteredList.filter { it.reste == 0.0 }
            FilterType.OVERDUE -> filteredList.filter { it.reste > 0 && Validator.isPastDate(it.dateLivraison) }
        }
        filteredList = when (currentSort) {
            SortType.NAME_ASC -> filteredList.sortedBy { it.nomPrenoms }
            SortType.NAME_DESC -> filteredList.sortedByDescending { it.nomPrenoms }
            SortType.DATE_ASC -> filteredList.sortedBy { it.dateCommande }
            SortType.DATE_DESC -> filteredList.sortedByDescending { it.dateCommande }
            SortType.BALANCE_ASC -> filteredList.sortedBy { it.reste }
            SortType.BALANCE_DESC -> filteredList.sortedByDescending { it.reste }
        }
        displayedClients.clear()
        displayedClients.addAll(filteredList)
        clientAdapter.updateData(displayedClients)
        updateEmptyState()
    }

    private fun updateStatistics() {
        tvTotalClients.text = allClients.size.toString()
        val totalBalance = allClients.sumOf { it.reste }
        tvTotalBalance.text = getString(R.string.format_currency, currencyFormat.format(totalBalance))
        val today = Validator.getCurrentDate()
        val todayOrders = allClients.count { it.dateCommande == today }
        tvTodayOrders.text = todayOrders.toString()
    }

    private fun updateEmptyState() {
        if (displayedClients.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmptyList.visibility = View.VISIBLE
            tvEmptyList.text = getString(R.string.empty_list)
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmptyList.visibility = View.GONE
        }
    }

    private fun updateButtonStates() {
        val hasSelection = selectedClient != null
        actionToolbar.visibility = if (hasSelection) View.VISIBLE else View.GONE
        btnEdit.isEnabled = hasSelection
        btnDelete.isEnabled = hasSelection
        clientAdapter.setSelectedClient(selectedClient)
        selectedClient?.let { client ->
            val position = displayedClients.indexOfFirst { it.id == client.id }
            if (position != -1) {
                recyclerView.scrollToPosition(position)
            }
        }
    }

    private fun clearSelection() {
        selectedClient = null
        actionToolbar.visibility = View.GONE
        clientAdapter.setSelectedClient(null)
    }

    private fun showFilterDialog() {
        val filters = arrayOf(
            getString(R.string.filter_all),
            getString(R.string.filter_pending),
            getString(R.string.filter_paid),
            getString(R.string.filter_overdue)
        )
        val currentIndex = currentFilter.ordinal
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.filter_all))
            .setSingleChoiceItems(filters, currentIndex) { dialog, which ->
                currentFilter = FilterType.entries[which]
                filterAndSortClients(searchView?.query?.toString() ?: etSearch.text.toString())
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun showOptionsDialog(client: Client) {
        val options = arrayOf(
            getString(R.string.view_details),
            getString(R.string.option_modify),
            getString(R.string.option_delete)
        )
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_options_title, client.nomPrenoms))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val intent = Intent(this, ClientDetailsActivity::class.java)
                        intent.putExtra("CLIENT", client)
                        startActivity(intent)
                    }
                    1 -> {
                        val intent = Intent(this, AddEditClientActivity::class.java)
                        intent.putExtra("CLIENT", client)
                        editClientLauncher.launch(intent)
                    }
                    2 -> {
                        showDeleteDialog(client)
                    }
                }
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun showDeleteDialog(client: Client) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_delete_title))
            .setMessage(getString(R.string.dialog_delete_message, client.nomPrenoms))
            .setPositiveButton(getString(R.string.btn_yes)) { _, _ ->
                clientRepository.deleteClient(client.id)
                loadClients()
                clearSelection()
                Toast.makeText(this, getString(R.string.msg_client_deleted), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.btn_no), null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadClients()
    }
}