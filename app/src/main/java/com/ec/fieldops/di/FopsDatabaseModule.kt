package com.ec.fieldops.di

import android.content.Context
import androidx.room.Room
import com.ec.fieldops.data.dao.ChecklistDAO
import com.ec.fieldops.data.dao.TaskDAO
import com.ec.fieldops.data.dao.TaskMediaDAO
import com.ec.fieldops.data.dao.VisitLogDAO
import com.ec.fieldops.data.database.FopsDatabase
import com.ec.fieldops.repository.FopsRepository
import com.ec.fieldops.repository.FopsRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) //tüm uygulama boyunca tek
object FopsDatabaseModule {

    @Provides
    @Singleton //app acikken sadece 1 kez uret diyoruz.
    fun provideDatabase(@ApplicationContext context: Context) : FopsDatabase
    {
        return Room.databaseBuilder(
            context,
            FopsDatabase::class.java,
            "fops_database").build()//db urettik
    }

    @Provides
    @Singleton
    fun provideFopsRepository(
        taskDAO: TaskDAO,
        checklistDAO: ChecklistDAO,
        taskMediaDAO: TaskMediaDAO,
        visitLogDAO: VisitLogDAO
    ): FopsRepository {
        //repo istendiginde ona repoimpl verdik.
        return FopsRepositoryImpl(taskDAO, checklistDAO, taskMediaDAO, visitLogDAO)
    }


    //dao istendiginde  burdan cagiriyoruz
    @Provides
    @Singleton
    fun provideTaskDao(database: FopsDatabase) = database.taskDao()


    @Provides
    @Singleton
    fun provideTaskMediaDao(database: FopsDatabase) = database.taskMediaDao()

    @Provides
    @Singleton
    fun provideChecklistItemDao(database: FopsDatabase) = database.checklistItemDao()

    @Provides
    @Singleton
    fun provideVisitLogDao(database: FopsDatabase) = database.visitLogDao()




}