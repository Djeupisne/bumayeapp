package tg.oualoumi.djeupisne.bumayeapp.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import tg.oualoumi.djeupisne.bumayeapp.models.Client


object MigrationHelper {

    private const val TAG = "MigrationHelper"
    private const val MIGRATION_KEY = "migration_v2_done"
    private const val CLIENTS_KEY = "clients_list"

    fun migrateDatabaseIfNeeded(context: Context) {
        val sharedPreferences = context.getSharedPreferences("ClientDatabase", Context.MODE_PRIVATE)

        val migrationDone = sharedPreferences.getBoolean(MIGRATION_KEY, false)
        if (migrationDone) {
            Log.d(TAG, "Migration déjà effectuée")
            return
        }

        Log.d(TAG, "Début de la migration des données...")

        try {
            val json = sharedPreferences.getString(CLIENTS_KEY, null)
            if (json == null) {
                Log.d(TAG, "Aucune donnée à migrer")
                markMigrationDone(sharedPreferences)
                return
            }

            val gson = Gson()
            val jsonArray = gson.fromJson(json, JsonArray::class.java)
            val migratedClients = mutableListOf<Client>()

            jsonArray.forEach { element ->
                try {
                    val jsonObject = element.asJsonObject

                    if (!jsonObject.has("photoPath")) {
                        jsonObject.addProperty("photoPath", "")
                    }

                    val client = gson.fromJson(jsonObject, Client::class.java)
                    migratedClients.add(client)

                } catch (e: Exception) {
                    Log.e(TAG, "Erreur lors de la migration d'un client", e)
                }
            }

            if (migratedClients.isNotEmpty()) {
                val newJson = gson.toJson(migratedClients)
                sharedPreferences.edit()
                    .putString(CLIENTS_KEY, newJson)
                    .apply()
                Log.d(TAG, "Migration réussie: ${migratedClients.size} clients migrés")
            }

            markMigrationDone(sharedPreferences)

        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de la migration", e)
        }
    }

    private fun markMigrationDone(sharedPreferences: SharedPreferences) {
        sharedPreferences.edit()
            .putBoolean(MIGRATION_KEY, true)
            .apply()
    }


    fun resetMigration(context: Context) {
        val sharedPreferences = context.getSharedPreferences("ClientDatabase", Context.MODE_PRIVATE)
        sharedPreferences.edit()
            .putBoolean(MIGRATION_KEY, false)
            .apply()
        Log.d(TAG, "Migration réinitialisée")
    }
}