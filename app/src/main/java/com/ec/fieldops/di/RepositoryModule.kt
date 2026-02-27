package com.ec.fieldops.di

import com.ec.fieldops.repository.FopsRepository
import com.ec.fieldops.repository.FopsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


//hilt repimpl tanimiyo interface oldugu icin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds //interface impl eslesmesi yapiyo
    @Singleton
    abstract fun bindFopsRepository(
        fopsRepositoryImpl: FopsRepositoryImpl
    ): FopsRepository
}