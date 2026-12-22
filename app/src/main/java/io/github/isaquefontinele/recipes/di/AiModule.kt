package io.github.isaquefontinele.recipes.di

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.isaquefontinele.recipes.BuildConfig
import io.github.isaquefontinele.recipes.data.ai.ClaudeQueryInterpreter
import io.github.isaquefontinele.recipes.data.ai.FallbackQueryInterpreter
import io.github.isaquefontinele.recipes.domain.search.QueryInterpreter
import io.github.isaquefontinele.recipes.domain.search.RuleBasedQueryInterpreter
import java.time.Duration
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideAnthropicClient(): AnthropicClient = AnthropicOkHttpClient.builder()
        .apiKey(BuildConfig.ANTHROPIC_API_KEY)
        .timeout(Duration.ofSeconds(15))
        .maxRetries(1)
        .build()

    @Provides
    @Singleton
    fun provideQueryInterpreter(
        claude: Provider<ClaudeQueryInterpreter>,
        rules: RuleBasedQueryInterpreter,
    ): QueryInterpreter =
        if (BuildConfig.ANTHROPIC_API_KEY.isBlank()) rules else FallbackQueryInterpreter(claude.get(), rules)
}
