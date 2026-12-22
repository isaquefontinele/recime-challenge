package io.github.isaquefontinele.recipes.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import kotlin.coroutines.CoroutineContext

class LocalFavoritesRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun createRepository(context: CoroutineContext) = LocalFavoritesRepository(
        PreferenceDataStoreFactory.create(
            scope = CoroutineScope(context),
            produceFile = { File(folder.root, "favorites.preferences_pb") },
        ),
    )

    @Test
    fun `toggling adds a recipe and then removes it`() = runTest {
        val repository = createRepository(backgroundScope.coroutineContext)
        assertEquals(emptySet<String>(), repository.favoriteIds.first())

        repository.toggle("soup")
        repository.toggle("salad")
        assertEquals(setOf("soup", "salad"), repository.favoriteIds.first())

        repository.toggle("soup")
        assertEquals(setOf("salad"), repository.favoriteIds.first())
    }

    @Test
    fun `favourites are still there after the app restarts`() = runTest {
        val firstRun = Job()
        createRepository(backgroundScope.coroutineContext + firstRun).toggle("soup")
        firstRun.cancelAndJoin()

        val repository = createRepository(backgroundScope.coroutineContext)

        assertEquals(setOf("soup"), repository.favoriteIds.first())
    }

    @Test
    fun `storage failures do not reach the caller`() = runTest {
        val repository = LocalFavoritesRepository(BrokenDataStore)

        repository.toggle("soup")

        assertEquals(emptySet<String>(), repository.favoriteIds.first())
    }

    private object BrokenDataStore : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw IOException("read") }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            throw IOException("write")
    }
}
