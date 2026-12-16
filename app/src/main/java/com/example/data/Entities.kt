package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_classes",
    indices = [Index(value = ["gradeNumber"], unique = true)]
)
data class StudyClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gradeNumber: Int,
    val nameEn: String,
    val nameHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
)

@Entity(
    tableName = "subjects",
    foreignKeys = [
        ForeignKey(
            entity = StudyClassEntity::class,
            parentColumns = ["id"],
            childColumns = ["classId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["classId"])]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classId: Long,
    val nameEn: String,
    val nameHi: String,
    /** Empty for standalone subjects, or "Social Science" / stream label for grouping. */
    val groupEn: String = "",
    val groupHi: String = "",
    /** Icon identifier mapped cleanly in UI layer. */
    val iconKey: String = "book",
    val textbookRefEn: String = "",
    val textbookRefHi: String = "",
    val sortOrder: Int = 1,
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["subjectId"])]
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val chapterNumber: Int,
    val titleEn: String,
    val titleHi: String,
    val shortNotesEn: String,
    val shortNotesHi: String,
    val detailedNotesEn: String,
    val detailedNotesHi: String,
    val quickRevisionEn: String,
    val quickRevisionHi: String,
    val textbookRefEn: String,
    val textbookRefHi: String,
    val isSample: Boolean = true,
    val isPopular: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
    val pdfLocalPath: String = "",
    val pdfExternalUrl: String = "",
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["chapterId"])]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long,
    val questionEn: String,
    val questionHi: String,
    val answerEn: String,
    val answerHi: String,
    val marks: Int = 2,
    val isImportant: Boolean = true,
)

@Entity(
    tableName = "mcqs",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["chapterId"])]
)
data class McqEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long,
    val questionEn: String,
    val questionHi: String,
    val optionAEn: String,
    val optionAHi: String,
    val optionBEn: String,
    val optionBHi: String,
    val optionCEn: String,
    val optionCHi: String,
    val optionDEn: String,
    val optionDHi: String,
    /** 0 = A, 1 = B, 2 = C, 3 = D */
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val chapterId: Long,
    val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recent_views")
data class RecentViewEntity(
    @PrimaryKey val chapterId: Long,
    val viewedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "completed_chapters")
data class CompletedChapterEntity(
    @PrimaryKey val chapterId: Long,
    val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long?,
    val titleEn: String,
    val titleHi: String,
    val score: Int,
    val total: Int,
    val attemptedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis(),
)

data class ChapterOverview(
    val chapter: ChapterEntity,
    val subject: SubjectEntity,
    val studyClass: StudyClassEntity,
    val questionCount: Int,
    val mcqCount: Int,
    val isBookmarked: Boolean,
    val isCompleted: Boolean,
)
