package tg.oualoumi.djeupisne.bumayeapp.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import tg.oualoumi.djeupisne.bumayeapp.models.Client
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClientRepository(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("ClientDatabase", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val CLIENTS_KEY = "clients_list"
    private val CLIENTS_COUNT_KEY = "clients_count"
    private val TODAY_ORDERS_KEY = "today_orders"
    private val TOTAL_BALANCE_KEY = "total_balance"

    fun getAllClients(): List<Client> {
        val json = sharedPreferences.getString(CLIENTS_KEY, null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<Client>>() {}.type
                val clients: List<Client> = gson.fromJson(json, type)
                clients.map { client ->
                    if (client.id <= 0) {
                        client.copy(id = getNextClientId())
                    } else {
                        client
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    fun addClient(client: Client): Long {
        val clients = getAllClients().toMutableList()
        val newId = if (client.id <= 0 || clients.any { it.id == client.id }) {
            getNextClientId()
        } else {
            client.id
        }

        val clientWithId = client.copy(id = newId)
        clients.add(clientWithId)
        saveClients(clients)
        updateStatistics(clients)
        return newId.toLong()
    }

    fun updateClient(updatedClient: Client): Int {
        val clients = getAllClients().toMutableList()
        val index = clients.indexOfFirst { it.id == updatedClient.id }
        if (index != -1) {
            val currentClient = clients[index]
            val finalClient = if (updatedClient.photoPath?.isEmpty() == true && currentClient.photoPath.isNotEmpty()) {
                updatedClient.copy(photoPath = currentClient.photoPath)
            } else {
                updatedClient
            }

            clients[index] = finalClient
            saveClients(clients)
            updateStatistics(clients)
            return 1
        }
        return 0
    }

    fun deleteClient(clientId: Int) {
        val clients = getAllClients().toMutableList()
        clients.removeAll { it.id == clientId }
        saveClients(clients)
        updateStatistics(clients)
    }

    fun getClientById(clientId: Int): Client? {
        return getAllClients().find { it.id == clientId }
    }

    private fun saveClients(clients: List<Client>) {
        val json = gson.toJson(clients)
        sharedPreferences.edit {
            putString(CLIENTS_KEY, json)
        }
    }

    fun clearAllData() {
        sharedPreferences.edit {
            clear()
        }
    }

    fun getNextClientId(): Int {
        val allClients = getAllClients()
        return if (allClients.isEmpty()) {
            1
        } else {
            allClients.maxOf { it.id } + 1
        }
    }

    fun getTotalClientsCount(): Int {
        return getAllClients().size
    }

    fun getTodayOrdersCount(): Int {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        return getAllClients().count { it.dateCommande == today }
    }

    fun getTotalBalance(): Double {
        return getAllClients().sumOf { it.reste }
    }

    private fun updateStatistics(clients: List<Client>) {
        sharedPreferences.edit {
            putInt(CLIENTS_COUNT_KEY, clients.size)
            putInt(TODAY_ORDERS_KEY, getTodayOrdersCount())
            putFloat(TOTAL_BALANCE_KEY, getTotalBalance().toFloat())
        }
    }

    fun getCachedTotalClients(): Int {
        return sharedPreferences.getInt(CLIENTS_COUNT_KEY, 0)
    }

    fun getCachedTodayOrders(): Int {
        return sharedPreferences.getInt(TODAY_ORDERS_KEY, 0)
    }

    fun getCachedTotalBalance(): Double {
        return sharedPreferences.getFloat(TOTAL_BALANCE_KEY, 0f).toDouble()
    }
}