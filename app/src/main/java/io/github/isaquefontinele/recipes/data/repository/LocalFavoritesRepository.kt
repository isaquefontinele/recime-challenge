package io.github.isaquefontinele.recipes.data.repository

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.isaquefontinele.recipes.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class LocalFavoritesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : FavoritesRepository {

    override val favoriteIds: Flow<Set<String>> = dataStore.data
        .catch { e ->
            if (e !is IOException) throw e
            Log.w(TAG, "Could not read the favourites", e)
            emit(emptyPreferences())
        }
        .map { it[FAVORITE_IDS].orEmpty() }
        .distinctUntilChanged()

    override suspend fun toggle(recipeId: String) {
        try {
            dataStore.edit { preferences ->
                val ids = preferences[FAVORITE_IDS].orEmpty()
                preferences[FAVORITE_IDS] = if (recipeId in ids) ids - recipeId else ids + recipeId
            }
        } catch (e: IOException) {
            // The UI shows what is stored, so a failed write leaves the button as it was.
            Log.w(TAG, "Could not save the favourite", e)
        }
    }

    private companion object {
        const val TAG = "FavoritesRepository"
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_recipe_ids")
    }
}
