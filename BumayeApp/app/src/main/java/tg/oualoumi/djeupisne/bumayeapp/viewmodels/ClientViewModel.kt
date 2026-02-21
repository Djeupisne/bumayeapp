package tg.oualoumi.djeupisne.bumayeapp.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import tg.oualoumi.djeupisne.bumayeapp.models.Client


class ClientViewModel : ViewModel() {


    private val clientsList = mutableListOf<Client>()


    private val _clients = MutableLiveData<List<Client>>()
    val clients: LiveData<List<Client>> = _clients

    init {
        updateLiveData()
    }


    private fun updateLiveData() {
        _clients.value = clientsList.toList()
    }


    fun addClient(client: Client) {
        clientsList.add(client)
        updateLiveData()
    }


    fun updateClient(clientId: String, updatedClient: Client) {
        val idAsInt = clientId.toIntOrNull() ?: return

        val index = clientsList.indexOfFirst { it.id == idAsInt }
        if (index != -1) {
            clientsList[index] = updatedClient.copy(id = idAsInt)
            updateLiveData()
        }
    }


    fun deleteClient(clientId: String) {
        val idAsInt = clientId.toIntOrNull() ?: return

        clientsList.removeIf { it.id == idAsInt }
        updateLiveData()
    }


    fun getClientById(clientId: String): Client? {
        val idAsInt = clientId.toIntOrNull() ?: return null

        return clientsList.find { it.id == idAsInt }
    }


    fun searchClients(query: String) {
        if (query.isEmpty()) {
            _clients.value = clientsList.toList()
        } else {
            _clients.value = clientsList.filter { client ->
                client.nomPrenoms.contains(query, ignoreCase = true) ||
                        client.telephone.contains(query)
            }
        }
    }


    fun getAllClients(): List<Client> {
        return clientsList.toList()
    }

    fun getClientCount(): Int {
        return clientsList.size
    }
}
