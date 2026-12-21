package io.github.isaquefontinele.recipes.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.isaquefontinele.recipes.data.repository.DefaultRecipeRepository
import io.github.isaquefontinele.recipes.domain.repository.RecipeRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindRecipeRepository(impl: DefaultRecipeRepository): RecipeRepository
}
