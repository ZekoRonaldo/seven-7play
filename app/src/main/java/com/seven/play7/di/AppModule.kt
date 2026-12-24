package com.seven.play7.di

import android.content.Context
import androidx.room.Room
import com.seven.play7.data.db.FavoriteDao
import com.seven.play7.data.db.HistoryDao
import com.seven.play7.data.db.PlaylistDao
import com.seven.play7.data.db.SevenDatabase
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
    fun database(@ApplicationContext context: Context): SevenDatabase =
        Room.databaseBuilder(context, SevenDatabase::class.java, "seven-7play.db").build()

    @Provides
    fun playlistDao(db: SevenDatabase): PlaylistDao = db.playlistDao()

    @Provides
    fun favoriteDao(db: SevenDatabase): FavoriteDao = db.favoriteDao()

    @Provides
    fun historyDao(db: SevenDatabase): HistoryDao = db.historyDao()
}
