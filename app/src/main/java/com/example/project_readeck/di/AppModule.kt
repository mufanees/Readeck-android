package com.example.project_readeck.di

import android.content.Context
import androidx.room.Room
import com.example.project_readeck.data.datastore.UserPreferencesRepository
import com.example.project_readeck.data.db.BookmarkDao
import com.example.project_readeck.data.db.ReadeckDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(@ApplicationContext context: Context): UserPreferencesRepository =
        UserPreferencesRepository(context)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ReadeckDatabase =
        Room.databaseBuilder(context, ReadeckDatabase::class.java, "readeck.db")
            .addMigrations(ReadeckDatabase.MIGRATION_1_2, ReadeckDatabase.MIGRATION_2_3, ReadeckDatabase.MIGRATION_3_4)
            .build()

    @Provides
    fun provideBookmarkDao(db: ReadeckDatabase): BookmarkDao = db.bookmarkDao()
}
