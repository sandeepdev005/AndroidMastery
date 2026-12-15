package com.sandeb.androidmastery.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sandeb.androidmastery.data.local.ArticleDao
import com.sandeb.androidmastery.data.local.ArticleDatabase
import com.sandeb.androidmastery.data.remote.ArticleApi
import com.sandeb.androidmastery.data.repository.ArticleRepositoryImpl
import com.sandeb.androidmastery.domain.repository.ArticleRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides @Singleton
    fun provideArticleApi(retrofit: Retrofit): ArticleApi = retrofit.create(ArticleApi::class.java)

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ArticleDatabase =
        Room.databaseBuilder(context, ArticleDatabase::class.java, "articles.db")
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    super.onCreate(db)
                    db.execSQL("INSERT INTO articles (id, title, body) VALUES (1, 'Room is ready', 'This sample row is stored locally.')")
                    db.execSQL("INSERT INTO articles (id, title, body) VALUES (2, 'Live database updates', 'Room emits a new list whenever its rows change.')")
                    db.execSQL("INSERT INTO articles (id, title, body) VALUES (3, 'Offline friendly', 'Local data remains available without a network connection.')")
                }
            })
            .build()

    @Provides fun provideArticleDao(database: ArticleDatabase): ArticleDao = database.articleDao()

    @Provides @Singleton
    fun provideArticleRepository(api: ArticleApi, dao: ArticleDao): ArticleRepository =
        ArticleRepositoryImpl(api, dao)
}
