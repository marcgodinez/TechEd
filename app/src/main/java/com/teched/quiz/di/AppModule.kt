package com.teched.quiz.di

import android.app.Application
import androidx.room.Room
import com.teched.quiz.data.local.QuizDatabase
import com.teched.quiz.data.local.dao.QuestionDao
import com.teched.quiz.data.repository.QuizRepositoryImpl
import com.teched.quiz.domain.repository.QuizRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideQuizDatabase(app: Application): QuizDatabase {
        return Room.databaseBuilder(
            app,
            QuizDatabase::class.java,
            "quiz_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideQuestionDao(db: QuizDatabase): QuestionDao {
        return db.questionDao
    }

    @Provides
    @Singleton
    fun provideQuizRepository(repository: QuizRepositoryImpl): QuizRepository {
        return repository
    }
}
