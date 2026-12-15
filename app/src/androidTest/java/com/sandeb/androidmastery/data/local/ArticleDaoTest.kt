package com.sandeb.androidmastery.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArticleDaoTest {
    private lateinit var database: ArticleDatabase
    private lateinit var dao: ArticleDao

    @Before fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ArticleDatabase::class.java).build()
        dao = database.articleDao()
    }
    @After fun closeDatabase() = database.close()

    @Test fun insertAndObserveRows() = runTest {
        val rows = listOf(ArticleEntity(1, "One", "First"), ArticleEntity(2, "Two", "Second"))
        dao.insertAll(rows)
        assertEquals(rows, dao.observeAll().first())
        dao.clear()
        assertEquals(emptyList<ArticleEntity>(), dao.observeAll().first())
    }
}
