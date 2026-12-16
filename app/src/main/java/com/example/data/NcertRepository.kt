package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class HubSnapshot(
    val classes: List<StudyClassEntity> = emptyList(),
    val subjects: List<SubjectEntity> = emptyList(),
    val chapters: List<ChapterOverview> = emptyList(),
    val questions: List<QuestionEntity> = emptyList(),
    val mcqs: List<McqEntity> = emptyList(),
    val bookmarkedIds: Set<Long> = emptySet(),
    val recentViewOrder: List<Long> = emptyList(),
    val completedIds: Set<Long> = emptySet(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val recentSearches: List<RecentSearchEntity> = emptyList(),
)

data class SearchMatch(
    val chapter: ChapterOverview,
    val matchKind: String, // "chapter", "subject", "class", "notes", "question", "mcq"
    val snippetEn: String,
    val snippetHi: String,
    val targetTab: Int = 0, // 0=Short,1=Detail,2=Q&A,3=MCQ,4=Quick,5=PDF
)

class NcertRepository(
    private val dao: NcertDao,
    private val prefs: PreferencesManager,
) {
    val userPreferences: Flow<UserPreferences> = prefs.preferencesFlow

    @Suppress("UNCHECKED_CAST")
    val hubSnapshot: Flow<HubSnapshot> = combine(
        dao.observeClasses(),
        dao.observeAllSubjects(),
        dao.observeAllChapters(),
        dao.observeAllQuestions(),
        dao.observeAllMcqs(),
        dao.observeBookmarks(),
        dao.observeRecentViews(),
        dao.observeCompletedChapters(),
        dao.observeQuizAttempts(),
        dao.observeRecentSearches(),
    ) { values ->
        val classes = values[0] as List<StudyClassEntity>
        val subjects = values[1] as List<SubjectEntity>
        val chapters = values[2] as List<ChapterEntity>
        val questions = values[3] as List<QuestionEntity>
        val mcqs = values[4] as List<McqEntity>
        val bookmarks = values[5] as List<BookmarkEntity>
        val recents = values[6] as List<RecentViewEntity>
        val completed = values[7] as List<CompletedChapterEntity>
        val attempts = values[8] as List<QuizAttemptEntity>
        val searches = values[9] as List<RecentSearchEntity>

        val classMap = classes.associateBy { it.id }
        val subjectMap = subjects.associateBy { it.id }
        val qCount = questions.groupingBy { it.chapterId }.eachCount()
        val mCount = mcqs.groupingBy { it.chapterId }.eachCount()
        val bookmarkedSet = bookmarks.map { it.chapterId }.toSet()
        val completedSet = completed.map { it.chapterId }.toSet()

        val overviews = chapters.mapNotNull { ch ->
            val sub = subjectMap[ch.subjectId] ?: return@mapNotNull null
            val cls = classMap[sub.classId] ?: return@mapNotNull null
            ChapterOverview(
                chapter = ch,
                subject = sub,
                studyClass = cls,
                questionCount = qCount[ch.id] ?: 0,
                mcqCount = mCount[ch.id] ?: 0,
                isBookmarked = ch.id in bookmarkedSet,
                isCompleted = ch.id in completedSet,
            )
        }

        HubSnapshot(
            classes = classes,
            subjects = subjects,
            chapters = overviews,
            questions = questions,
            mcqs = mcqs,
            bookmarkedIds = bookmarkedSet,
            recentViewOrder = recents.map { it.chapterId },
            completedIds = completedSet,
            quizAttempts = attempts,
            recentSearches = searches,
        )
    }

    suspend fun ensureSeeded() {
        NcertSeedData.seedIfEmpty(dao)
    }

    fun observeQuestionsForChapter(chapterId: Long): Flow<List<QuestionEntity>> =
        dao.observeQuestionsByChapter(chapterId)

    fun observeMcqsForChapter(chapterId: Long): Flow<List<McqEntity>> =
        dao.observeMcqsByChapter(chapterId)

    // Preferences
    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setAdminPin(pin: String) = prefs.setAdminPin(pin)
    suspend fun setDailyGoal(goal: Int) = prefs.setDailyGoal(goal)

    // Student actions
    suspend fun toggleBookmark(chapterId: Long, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) dao.deleteBookmark(chapterId)
        else dao.insertBookmark(BookmarkEntity(chapterId))
    }

    suspend fun toggleCompleted(chapterId: Long, currentlyCompleted: Boolean) {
        if (currentlyCompleted) dao.unmarkCompleted(chapterId)
        else {
            dao.markCompleted(CompletedChapterEntity(chapterId))
            prefs.recordStudyActivity()
        }
    }

    suspend fun recordChapterView(chapterId: Long) {
        dao.upsertRecentView(RecentViewEntity(chapterId))
        prefs.recordStudyActivity()
    }

    suspend fun clearRecentViews() = dao.clearRecentViews()

    suspend fun recordQuizAttempt(chapterId: Long?, titleEn: String, titleHi: String, score: Int, total: Int) {
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                chapterId = chapterId,
                titleEn = titleEn,
                titleHi = titleHi,
                score = score,
                total = total,
            )
        )
        prefs.recordStudyActivity()
    }

    suspend fun saveSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.length >= 2) dao.upsertRecentSearch(RecentSearchEntity(clean))
    }

    suspend fun clearRecentSearches() = dao.clearRecentSearches()

    // Admin CRUD
    suspend fun saveClass(entity: StudyClassEntity): Long =
        if (entity.id == 0L) dao.insertClass(entity) else { dao.updateClass(entity); entity.id }

    suspend fun deleteClass(entity: StudyClassEntity) = dao.deleteClass(entity)

    suspend fun saveSubject(entity: SubjectEntity): Long =
        if (entity.id == 0L) dao.insertSubject(entity) else { dao.updateSubject(entity); entity.id }

    suspend fun deleteSubject(entity: SubjectEntity) = dao.deleteSubject(entity)

    suspend fun saveChapter(entity: ChapterEntity): Long =
        if (entity.id == 0L) dao.insertChapter(entity) else { dao.updateChapter(entity); entity.id }

    suspend fun deleteChapter(entity: ChapterEntity) = dao.deleteChapter(entity)

    suspend fun saveQuestion(entity: QuestionEntity): Long =
        if (entity.id == 0L) dao.insertQuestion(entity) else { dao.updateQuestion(entity); entity.id }

    suspend fun deleteQuestion(entity: QuestionEntity) = dao.deleteQuestion(entity)

    suspend fun saveMcq(entity: McqEntity): Long =
        if (entity.id == 0L) dao.insertMcq(entity) else { dao.updateMcq(entity); entity.id }

    suspend fun deleteMcq(entity: McqEntity) = dao.deleteMcq(entity)

    fun search(snapshot: HubSnapshot, rawQuery: String, filter: String = "all"): List<SearchMatch> {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val matches = mutableListOf<SearchMatch>()
        val chapterMap = snapshot.chapters.associateBy { it.chapter.id }

        if (filter == "all" || filter == "chapter") {
            for (ov in snapshot.chapters) {
                val c = ov.chapter
                val s = ov.subject
                val cl = ov.studyClass
                when {
                    c.titleEn.lowercase().contains(q) || c.titleHi.lowercase().contains(q) ->
                        matches.add(SearchMatch(ov, "chapter", c.textbookRefEn, c.textbookRefHi, 0))
                    s.nameEn.lowercase().contains(q) || s.nameHi.lowercase().contains(q) ||
                        s.groupEn.lowercase().contains(q) || s.groupHi.lowercase().contains(q) ->
                        matches.add(SearchMatch(ov, "subject", "${s.nameEn} • ${cl.nameEn}", "${s.nameHi} • ${cl.nameHi}", 0))
                    cl.nameEn.lowercase().contains(q) || cl.nameHi.lowercase().contains(q) ||
                        "class ${cl.gradeNumber}" == q || cl.gradeNumber.toString() == q ->
                        matches.add(SearchMatch(ov, "class", "${cl.nameEn} • ${s.nameEn}", "${cl.nameHi} • ${s.nameHi}", 0))
                }
            }
        }

        if (filter == "all" || filter == "notes") {
            for (ov in snapshot.chapters) {
                val c = ov.chapter
                val shortHit = c.shortNotesEn.lowercase().contains(q) || c.shortNotesHi.lowercase().contains(q)
                val detailHit = c.detailedNotesEn.lowercase().contains(q) || c.detailedNotesHi.lowercase().contains(q)
                val revHit = c.quickRevisionEn.lowercase().contains(q) || c.quickRevisionHi.lowercase().contains(q)
                if (shortHit || detailHit || revHit) {
                    val tab = when {
                        shortHit -> 0
                        detailHit -> 1
                        else -> 4
                    }
                    matches.add(
                        SearchMatch(
                            ov,
                            "notes",
                            c.shortNotesEn.lineSequence().firstOrNull { it.lowercase().contains(q) }
                                ?: c.detailedNotesEn.lineSequence().firstOrNull { it.lowercase().contains(q) }
                                ?: c.quickRevisionEn.lineSequence().firstOrNull { it.lowercase().contains(q) }
                                ?: c.titleEn,
                            c.shortNotesHi.lineSequence().firstOrNull { it.lowercase().contains(q) }
                                ?: c.detailedNotesHi.lineSequence().firstOrNull { it.lowercase().contains(q) }
                                ?: c.quickRevisionHi.lineSequence().firstOrNull { it.lowercase().contains(q) }
                                ?: c.titleHi,
                            tab
                        )
                    )
                }
            }
        }

        if (filter == "all" || filter == "question") {
            for (qu in snapshot.questions) {
                if (qu.questionEn.lowercase().contains(q) || qu.questionHi.lowercase().contains(q) ||
                    qu.answerEn.lowercase().contains(q) || qu.answerHi.lowercase().contains(q)
                ) {
                    val ov = chapterMap[qu.chapterId] ?: continue
                    matches.add(SearchMatch(ov, "question", qu.questionEn, qu.questionHi, 2))
                }
            }
        }

        if (filter == "all" || filter == "mcq") {
            for (m in snapshot.mcqs) {
                if (m.questionEn.lowercase().contains(q) || m.questionHi.lowercase().contains(q) ||
                    m.explanationEn.lowercase().contains(q) || m.explanationHi.lowercase().contains(q)
                ) {
                    val ov = chapterMap[m.chapterId] ?: continue
                    matches.add(SearchMatch(ov, "mcq", m.questionEn, m.questionHi, 3))
                }
            }
        }

        return matches.distinctBy { Triple(it.chapter.chapter.id, it.matchKind, it.snippetEn) }.take(60)
    }
}
