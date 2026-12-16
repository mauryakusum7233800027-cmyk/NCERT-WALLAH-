package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NcertDao {
    // Classes
    @Query("SELECT * FROM study_classes ORDER BY gradeNumber ASC")
    fun observeClasses(): Flow<List<StudyClassEntity>>

    @Query("SELECT COUNT(*) FROM study_classes")
    suspend fun getClassCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(entity: StudyClassEntity): Long

    @Update
    suspend fun updateClass(entity: StudyClassEntity)

    @Delete
    suspend fun deleteClass(entity: StudyClassEntity)

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC, id ASC")
    fun observeAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE classId = :classId ORDER BY sortOrder ASC, id ASC")
    fun observeSubjectsByClass(classId: Long): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(entity: SubjectEntity): Long

    @Update
    suspend fun updateSubject(entity: SubjectEntity)

    @Delete
    suspend fun deleteSubject(entity: SubjectEntity)

    // Chapters
    @Query("SELECT * FROM chapters ORDER BY chapterNumber ASC, id ASC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId ORDER BY chapterNumber ASC, id ASC")
    fun observeChaptersBySubject(subjectId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    fun observeChapterById(chapterId: Long): Flow<ChapterEntity?>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapterById(chapterId: Long): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(entity: ChapterEntity): Long

    @Update
    suspend fun updateChapter(entity: ChapterEntity)

    @Delete
    suspend fun deleteChapter(entity: ChapterEntity)

    // Questions
    @Query("SELECT * FROM questions ORDER BY id ASC")
    fun observeAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE chapterId = :chapterId ORDER BY isImportant DESC, id ASC")
    fun observeQuestionsByChapter(chapterId: Long): Flow<List<QuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(entity: QuestionEntity): Long

    @Update
    suspend fun updateQuestion(entity: QuestionEntity)

    @Delete
    suspend fun deleteQuestion(entity: QuestionEntity)

    // MCQs
    @Query("SELECT * FROM mcqs ORDER BY id ASC")
    fun observeAllMcqs(): Flow<List<McqEntity>>

    @Query("SELECT * FROM mcqs WHERE chapterId = :chapterId ORDER BY id ASC")
    fun observeMcqsByChapter(chapterId: Long): Flow<List<McqEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMcq(entity: McqEntity): Long

    @Update
    suspend fun updateMcq(entity: McqEntity)

    @Delete
    suspend fun deleteMcq(entity: McqEntity)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE chapterId = :chapterId")
    suspend fun deleteBookmark(chapterId: Long)

    // Recent Views
    @Query("SELECT * FROM recent_views ORDER BY viewedAt DESC LIMIT 20")
    fun observeRecentViews(): Flow<List<RecentViewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentView(entity: RecentViewEntity)

    @Query("DELETE FROM recent_views")
    suspend fun clearRecentViews()

    // Completed Chapters
    @Query("SELECT * FROM completed_chapters ORDER BY completedAt DESC")
    fun observeCompletedChapters(): Flow<List<CompletedChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markCompleted(entity: CompletedChapterEntity)

    @Query("DELETE FROM completed_chapters WHERE chapterId = :chapterId")
    suspend fun unmarkCompleted(chapterId: Long)

    // Quiz Attempts
    @Query("SELECT * FROM quiz_attempts ORDER BY attemptedAt DESC LIMIT 50")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(entity: QuizAttemptEntity): Long

    // Recent Searches
    @Query("SELECT * FROM recent_searches ORDER BY searchedAt DESC LIMIT 10")
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentSearch(entity: RecentSearchEntity)

    @Query("DELETE FROM recent_searches")
    suspend fun clearRecentSearches()
}
