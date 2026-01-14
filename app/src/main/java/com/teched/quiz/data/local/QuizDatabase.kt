package com.teched.quiz.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.teched.quiz.data.local.dao.QuestionDao
import com.teched.quiz.data.local.entity.Converters
import com.teched.quiz.data.local.entity.QuestionEntity

@Database(entities = [QuestionEntity::class], version = 1)
@TypeConverters(Converters::class)
abstract class QuizDatabase : RoomDatabase() {
    abstract val questionDao: QuestionDao
}
