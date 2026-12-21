package io.github.isaquefontinele.recipes.di

import android.content.Context
import android.content.res.AssetManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.isaquefontinele.recipes.data.remote.AssetRecipeApi
import io.github.isaquefontinele.recipes.data.remote.RecipeApi
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindRecipeApi(impl: AssetRecipeApi): RecipeApi

    companion object {
        @Provides
        @Singleton
        fun provideJson(): Json = Json { ignoreUnknownKeys = true }

        @Provides
        fun provideAssetManager(@ApplicationContext context: Context): AssetManager = context.assets
    }
}
