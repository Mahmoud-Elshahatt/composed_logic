package com.shahtott.composed_logic.di

import com.shahtott.composed_logic.repository.ArticleRepository
import com.shahtott.composed_logic.repository.ArticleRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideArticleRepository(): ArticleRepository = ArticleRepositoryImpl()
}
