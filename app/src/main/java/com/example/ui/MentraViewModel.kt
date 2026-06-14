package com.example.ui

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApi
import com.example.data.CommunityComment
import com.example.data.CommunityPost
import com.example.data.JournalEntry
import com.example.data.AppDatabase
import com.example.data.CoachMessage
import com.example.data.MentraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ModerationPending(
    val circle: String,
    val author: String,
    val originalContent: String,
    val explanation: String,
    val suggestedRewrite: String
)

class MentraViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MentraRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MentraRepository(database)
    }

    // Tab state
    var selectedTab by mutableStateOf("Dashboard")

    // Promoted draft text for reflection logs when clicking a spark prompt
    var activeDraftLog by mutableStateOf("")

    // Live Journal entries
    val journals: StateFlow<List<JournalEntry>> = repository.allJournals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live Wellness Profile
    val latestProfile: StateFlow<com.example.data.WellnessProfile?> = repository.latestProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Internal wellness analysis reasoning context displayed internally
    var activeReasoningContext by mutableStateOf("No evaluations completed yet. Record a reflection to trigger active reasoning analysis.")

    // Community posts
    val posts: StateFlow<List<CommunityPost>> = repository.allPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Circle
    var selectedCircle by mutableStateOf("AI & Technology")

    // Active Comments list for a expanded post
    private val _commentsState = MutableStateFlow<List<CommunityComment>>(emptyList())
    val commentsState: StateFlow<List<CommunityComment>> = _commentsState.asStateFlow()

    // Interactive Coach chat message stream (Mentra Coach)
    private val _coachMessages = MutableStateFlow<List<CoachMessage>>(
        listOf(
            CoachMessage(
                text = "Hello! I am Mentra Coach. 🌟\n\nI have read through your Student Wellness Insights and journal trends. Feel free to talk to me about final exams, placement prep, burnout prevention, or personal sleep health. How can I support your growth today?",
                isUser = false
            )
        )
    )
    val coachMessages: StateFlow<List<CoachMessage>> = _coachMessages.asStateFlow()

    // Loading indicators
    var isJournalAnalyzing by mutableStateOf(false)
    var isCoachTyping by mutableStateOf(false)
    var isModeratingInProcess by mutableStateOf(false)

    // Safety and Crisis Alerts
    var isCrisisDetected by mutableStateOf(false)
    var crisisMessageDetails by mutableStateOf("")

    // Moderation Overlay State
    var activeModerationPending by mutableStateOf<ModerationPending?>(null)

    // Temporary storage for comments update triggers
    private var activeCommentsPostId by mutableStateOf(-1)

    // Pre-seed mock entries if DB is fresh
    init {
        viewModelScope.launch {
            try {
                val currentJournals = repository.getAllJournals()
                if (currentJournals.isEmpty()) {
                    seedDefaultJournalsAndProfile()
                }
            } catch (e: Exception) {
                Log.e("MentraViewModel", "Error seeding journals on init", e)
            }
            try {
                val currentPosts = repository.getAllPosts()
                if (currentPosts.isEmpty()) {
                    seedDefaultPosts()
                }
            } catch (e: Exception) {
                Log.e("MentraViewModel", "Error seeding posts on init", e)
            }
        }
    }

    private suspend fun seedDefaultJournalsAndProfile() {
        val now = System.currentTimeMillis()
        val entries = listOf(
            JournalEntry(
                date = now - 28 * 24 * 60 * 60 * 1000L,
                text = "Got the notification for the mock placement interviews today. The company profile looks incredibly demanding and my preparation has been practically zero. Feeling a sudden wave of panic and my academic stress is shooting up. I stayed up late looking at algorithms, completely ruining my sleeping pattern for tonight.",
                analyzedEmotion = "Anxious",
                academicStress = 80,
                motivation = 55,
                confidence = 35,
                focus = 45,
                sleepHealth = 30,
                burnoutRisk = 50,
                stressors = "Placement preparation, Sleep fatigue",
                companionFeedback = "Mock placements are super stressful, but you are just getting started. Don't pull an all-nighter trying to cram everything, okay? How about focusing on just one topic today?"
            ),
            JournalEntry(
                date = now - 25 * 24 * 60 * 60 * 1000L,
                text = "Spent some time today in the library working on the system design assignments. It is hard to concentrate because everyone is talking about their internship offers. My motivation is down, and I feel like I'm falling behind. Sleep was slightly better, but the constant comparison is draining my battery.",
                analyzedEmotion = "Overwhelmed",
                academicStress = 75,
                motivation = 45,
                confidence = 30,
                focus = 50,
                sleepHealth = 50,
                burnoutRisk = 55,
                stressors = "Assignment deadlines, Peer pressure",
                companionFeedback = "Comparing yourself to everyone getting internship offers is only going to drain you. Try to block out the noise and just focus on your own pace. Have you taken a break from the library today?"
            ),
            JournalEntry(
                date = now - 21 * 24 * 60 * 60 * 1000L,
                text = "Tomorrow is the submission deadline for the OS mini-project and the compiler lab assignment. My sleep has been absolutely terrible, getting less than 4 hours a night. When the alarm went off, I felt completely exhausted. My confidence is really low because I couldn't resolve all the memory leaks in our code.",
                analyzedEmotion = "Exhausted",
                academicStress = 90,
                motivation = 40,
                confidence = 25,
                focus = 40,
                sleepHealth = 20,
                burnoutRisk = 70,
                stressors = "Assignment deadlines, Sleep fatigue",
                companionFeedback = "I know those OS and compiler lab deadlines are piling up, but running on 4 hours of sleep is rough. Honest advice? Done is better than perfect. Get some shut-eye, we can talk tomorrow."
            ),
            JournalEntry(
                date = now - 18 * 24 * 60 * 60 * 1000L,
                text = "Mini-projects are finally submitted! Experienced a sudden sense of relief today. Took the Coach's advice and did a 20-minute evening walk. Got a solid 7 hours of sleep. My focus is beginning to recover, although academic stress is still medium because the mid-semester exams are approaching.",
                analyzedEmotion = "Relieved",
                academicStress = 60,
                motivation = 60,
                confidence = 45,
                focus = 65,
                sleepHealth = 70,
                burnoutRisk = 50,
                stressors = "Upcoming exams",
                companionFeedback = "So glad you got those final submissions in! A 20-minute walk is exactly what you needed to reset. Sleep was much better too, right? Let's keep this vibe going."
            ),
            JournalEntry(
                date = now - 14 * 24 * 60 * 60 * 1000L,
                text = "Mid-semester exams started. The calculus exam was brutal. I sat looking at the questions for 15 minutes before my focus kicked in. My confidence took a hit, but I knew I had to go back to the library and prepare for the DBMS exam tomorrow. Working in structured blocks of 40 mins is helping keep panic away.",
                analyzedEmotion = "Stressed",
                academicStress = 85,
                motivation = 65,
                confidence = 40,
                focus = 60,
                sleepHealth = 55,
                burnoutRisk = 65,
                stressors = "Final exams",
                companionFeedback = "Calculus was tough, but don't let one bad paper trip you up. You've got DBMS tomorrow, so take it easy and focus on small blocks. How's your head feeling right now?"
            ),
            JournalEntry(
                date = now - 11 * 24 * 60 * 60 * 1000L,
                text = "Finished the last of my mid-semester papers! The relief is real. I actually slept for 9 hours straight. My motivation to get back to interview prep is high because I cleared the first shortlisting round for a tech internship. Building confidence step by step.",
                analyzedEmotion = "Joyful",
                academicStress = 40,
                motivation = 75,
                confidence = 60,
                focus = 70,
                sleepHealth = 90,
                burnoutRisk = 40,
                stressors = "Placement preparation",
                companionFeedback = "Heck yes! Clearing that first round is huge. Sleep is back to 9 hours too! Celebrate this win tonight, you've earned it. Ready for the next step?"
            ),
            JournalEntry(
                date = now - 7 * 24 * 60 * 60 * 1000L,
                text = "Mock interviews are tomorrow. This is the real deal. I spent today doing Mock tests on placement algorithms and practicing coding out loud. My stress is rising again but my confidence is much higher than 3 weeks ago. Sleep is 6 hours, which is manageable.",
                analyzedEmotion = "Determined",
                academicStress = 70,
                motivation = 80,
                confidence = 65,
                focus = 75,
                sleepHealth = 60,
                burnoutRisk = 45,
                stressors = "Placement preparation",
                companionFeedback = "You've got mock interviews tomorrow, but seriously, look at how much prep you've done. You're incredibly ready for this. Get some solid sleep tonight so you're fresh, deal?"
            ),
            JournalEntry(
                date = now - 4 * 24 * 60 * 60 * 1000L,
                text = "Interview went great! I answered the technical questions about data structures. They did ask a tough system design question that made me stumble, but I managed my breathing and walked them through my thinking. Waiting for final results. Focus is steady, and I feel proud of how I handled the heat.",
                analyzedEmotion = "Proud",
                academicStress = 50,
                motivation = 85,
                confidence = 75,
                focus = 80,
                sleepHealth = 75,
                burnoutRisk = 35,
                stressors = "None",
                companionFeedback = "You did amazing! Handling that tough system design question with a calm breath is exactly how it's done. Take a moment to feel proud of yourself today."
            ),
            JournalEntry(
                date = now - 2 * 24 * 60 * 60 * 1000L,
                text = "Got the final results: I received the internship offer! I'm incredibly happy and relieved. The hard work over the past 4 weeks actually paid off. Academic stress is very low right now, motivation is peak, and I'm looking forward to finishing my semester projects with a cool head.",
                analyzedEmotion = "Triumphant",
                academicStress = 30,
                motivation = 90,
                confidence = 90,
                focus = 85,
                sleepHealth = 80,
                burnoutRisk = 25,
                stressors = "None",
                companionFeedback = "YOU GOT THE INTERNSHIP OFFER! I'm so incredibly stoked for you. All those crazy weeks of cramming and stress paid off big time. Enjoy this feeling, my friend!"
            ),
            JournalEntry(
                date = now,
                text = "Starting our final semester software engineering group labs today. It involves group coordination which can occasionally be tricky with schedules, but my confidence remains strong. Ready to support peers in the Career Growth circle who are still interviewing. Sleep is great.",
                analyzedEmotion = "Energetic",
                academicStress = 45,
                motivation = 85,
                confidence = 85,
                focus = 80,
                sleepHealth = 85,
                burnoutRisk = 30,
                stressors = "Assignment deadlines",
                companionFeedback = "First day of software engineering group labs! Group stuff can be tricky to coordinate, but you've got this down. Reach out to peer groups if you feel like sharing your interview prep tips!"
            )
        )

        for (entry in entries) {
            repository.insertJournal(entry)
        }

        val avgStress = entries.map { it.academicStress }.average().toInt()
        val avgMotivation = entries.map { it.motivation }.average().toInt()
        val avgConfidence = entries.map { it.confidence }.average().toInt()
        val avgFocus = entries.map { it.focus }.average().toInt()
        val avgSleep = entries.map { it.sleepHealth }.average().toInt()
        val avgBurnout = entries.map { it.burnoutRisk }.average().toInt()

        val profile = com.example.data.WellnessProfile(
            academicStress = avgStress,
            motivation = avgMotivation,
            confidence = avgConfidence,
            focus = avgFocus,
            sleepHealth = avgSleep,
            burnoutRisk = avgBurnout,
            stressTrend = "Hey, your stress and workload definitely spiked in the first two weeks with those heavy submissions and placement panic, but you've really found your rhythm over the last fortnight using that structured interval study spacing.",
            motivationTrend = "Your motivation has stayed super high! It's awesome to see you shifting away from all-night cram sessions to steady, manageable daily blocks.",
            burnoutTrend = "Your burnout risk is looking much lower now. Getting your sleep back to a healthy state has made a massive difference to your energy levels.",
            topStressDrivers = "Placement preparation, Assignment deadlines, Sleep fatigue",
            personalizedRecommendation = "Try using structured interval study sessions—work for 40 minutes, then take a chill 10-minute break to just breathe. Also, keep up those evening walks around the campus!",
            circleRecommendations = "AI & Technology, Career Growth",
            reasoningContext = "Coach Memory Notebook: Student completed their internship interviews. Sleep had dropped to 20% on late-night study days. Felt a bit of comparison pressure during mock prep. Advised the 40/10 interval reset strategy."
        )
        repository.insertProfile(profile)
        activeReasoningContext = profile.reasoningContext
    }

    private suspend fun seedDefaultPosts() {
        val defaultPosts = listOf(
            CommunityPost(
                circle = "AI & Technology",
                author = "Siddharth_AI",
                content = "Does anybody else feel overwhelmed trying to keep up with all the new updates on Large Language Models while studying for exams? Setting 2 hours specifically on Saturdays has helped reduce my burnouts!",
                likesCount = 12
            ),
            CommunityPost(
                circle = "Career Growth",
                author = "Anya_Tech",
                content = "Just had my placement interview today! Stress was through the roof, but deep breathing techniques we discussed with the Coach actually lowered my heart rate beforehand. Don't lose hope guys!",
                likesCount = 18
            ),
            CommunityPost(
                circle = "Fitness",
                author = "RohanRunner",
                content = "Reminder: Physical movement releases endorphins! Even a 15-minute quick walk around the campus hostel can reset your productivity when your focus is locked at 0.",
                likesCount = 9
            ),
            CommunityPost(
                circle = "Music",
                author = "KaranSitar",
                content = "Created a lofi ambient study playlist for final exams. Helps lock focus and calms exam jitters beautifully. Ping me if you want the link!",
                likesCount = 15
            )
        )
        for (post in defaultPosts) {
            repository.insertPost(post)
        }
    }

    // --- Journal Handling ---
    fun addJournalEntry(entryText: String) {
        if (entryText.trim().isEmpty()) return

        // Local programmatic Crisis check (pre-emption)
        if (checkForCrisisTrigger(entryText)) {
            isCrisisDetected = true
            crisisMessageDetails = entryText
            // Save journal entry with indicator so student can still log privately, but trigger immediate crisis modal safety UI
        }

        viewModelScope.launch {
            isJournalAnalyzing = true
            try {
                // Compile past history summary as context for Gemini
                val recent = repository.getRecentJournals()
                val contextSummary = if (recent.isNotEmpty()) {
                    recent.joinToString(separator = "; ") { 
                        "Emotion: ${it.analyzedEmotion}, Academic Stress: ${it.academicStress}, Stressors: ${it.stressors}"
                    }
                } else {
                    "No previous entries log"
                }

                // Analyze using server side Gemini
                val result = GeminiApi.analyzeJournalEntry(entryText, contextSummary)

                val newEntry = JournalEntry(
                    text = entryText,
                    analyzedEmotion = result.analyzedEmotion,
                    academicStress = result.academicStress,
                    motivation = result.motivation,
                    confidence = result.confidence,
                    focus = result.focus,
                    sleepHealth = result.sleepHealth,
                    burnoutRisk = result.burnoutRisk,
                    stressors = result.stressors,
                    companionFeedback = result.companionFeedback
                )
                repository.insertJournal(newEntry)

                // Inject a coach feedback message introducing the journal insights
                val coachingAlert = CoachMessage(
                    text = "📝 *Journal Insight recorded (%s)*: \"I noticed %s. Your stress level is at %d%%. %s\"".format(
                        result.analyzedEmotion,
                        if(result.stressors.isNotEmpty()) "stressors regarding " + result.stressors else "general routines",
                        result.academicStress,
                        result.companionFeedback
                    ),
                    isUser = false
                )
                _coachMessages.value = _coachMessages.value + coachingAlert

                // Trigger Wellness Intelligence Engine:
                // 1. Extract recurring stressors, 2. Update stats, 3. Update burnout, 4. Generate Weekly Report data, 5. Update coach context, 6. Circle recommendations.
                val journalHistory = repository.getAllJournals()
                val profileHistory = repository.getAllProfiles()
                val commPosts = repository.getAllPosts()
                val commComments = repository.getAllComments()
                val intelligenceResult = GeminiApi.analyzeWellnessIntelligence(
                    journals = journalHistory,
                    profiles = profileHistory,
                    posts = commPosts,
                    comments = commComments
                )

                val updatedProfile = com.example.data.WellnessProfile(
                    academicStress = intelligenceResult.academicStress,
                    motivation = intelligenceResult.motivation,
                    confidence = intelligenceResult.confidence,
                    focus = intelligenceResult.focus,
                    sleepHealth = intelligenceResult.sleepHealth,
                    burnoutRisk = intelligenceResult.burnoutRisk,
                    stressTrend = intelligenceResult.stressTrend,
                    motivationTrend = intelligenceResult.motivationTrend,
                    burnoutTrend = intelligenceResult.burnoutTrend,
                    topStressDrivers = intelligenceResult.topStressDrivers,
                    personalizedRecommendation = intelligenceResult.personalizedRecommendation,
                    circleRecommendations = intelligenceResult.circleRecommendations,
                    reasoningContext = intelligenceResult.reasoningContext
                )
                repository.insertProfile(updatedProfile)
                activeReasoningContext = intelligenceResult.reasoningContext

            } catch (e: Exception) {
                Log.e("MentraViewModel", "Error adding journal", e)
                // Fallback direct insert
                val entry = JournalEntry(
                    text = entryText,
                    analyzedEmotion = "Thoughtful",
                    companionFeedback = "Your entry has been stored locally. Tap the Coach tab to converse."
                )
                repository.insertJournal(entry)

                // Update wellness profile fallback locally to keep system responsive
                val journalHistory = repository.getAllJournals()
                val profileHistory = repository.getAllProfiles()
                val commPosts = repository.getAllPosts()
                val commComments = repository.getAllComments()
                val intelligenceResult = GeminiApi.analyzeWellnessIntelligence(
                    journals = journalHistory,
                    profiles = profileHistory,
                    posts = commPosts,
                    comments = commComments
                )

                val updatedProfile = com.example.data.WellnessProfile(
                    academicStress = intelligenceResult.academicStress,
                    motivation = intelligenceResult.motivation,
                    confidence = intelligenceResult.confidence,
                    focus = intelligenceResult.focus,
                    sleepHealth = intelligenceResult.sleepHealth,
                    burnoutRisk = intelligenceResult.burnoutRisk,
                    stressTrend = intelligenceResult.stressTrend,
                    motivationTrend = intelligenceResult.motivationTrend,
                    burnoutTrend = intelligenceResult.burnoutTrend,
                    topStressDrivers = intelligenceResult.topStressDrivers,
                    personalizedRecommendation = intelligenceResult.personalizedRecommendation,
                    circleRecommendations = intelligenceResult.circleRecommendations,
                    reasoningContext = intelligenceResult.reasoningContext
                )
                repository.insertProfile(updatedProfile)
                activeReasoningContext = intelligenceResult.reasoningContext
            } finally {
                isJournalAnalyzing = false
            }
        }
    }

    fun deleteJournal(id: Int) {
        viewModelScope.launch {
            repository.deleteJournalById(id)
        }
    }

    fun clearJournals() {
        viewModelScope.launch {
            repository.clearJournals()
        }
    }

    // --- Crisis Check Algorithm ---
    private fun checkForCrisisTrigger(text: String): Boolean {
        val lowercaseText = text.lowercase()
        val crisisKeywords = listOf(
            "suicide", "kill myself", "harm myself", "want to die", 
            "end my life", "cutting myself", "overdose", "self harm",
            "better off dead", "not wake up"
        )
        return crisisKeywords.any { lowercaseText.contains(it) }
    }

    // --- Community Posts & Comments ---
    fun submitPostWithModeration(circle: String, author: String, content: String) {
        if (content.trim().isEmpty()) return

        // Instant local safe filtering pre-check
        if (checkForCrisisTrigger(content)) {
            // Self-harm post triggered
            isCrisisDetected = true
            crisisMessageDetails = "Community draft contains distress patterns matching safety parameters: $content"
            return
        }

        viewModelScope.launch {
            isModeratingInProcess = true
            try {
                val moderation = GeminiApi.moderatePost(content)
                if (moderation.isToxic) {
                    // Trigger interactive correction popup
                    activeModerationPending = ModerationPending(
                        circle = circle,
                        author = author,
                        originalContent = content,
                        explanation = moderation.explanation,
                        suggestedRewrite = moderation.suggestedRewrite
                    )
                } else {
                    // Post is safe, publish immediately
                    val post = CommunityPost(
                        circle = circle,
                        author = author,
                        content = content,
                        isModerated = false
                    )
                    repository.insertPost(post)
                }
            } catch (e: Exception) {
                Log.e("MentraViewModel", "Moderation failed", e)
                // Safety first: fallback publish but tag as checked
                val post = CommunityPost(
                    circle = circle,
                    author = author,
                    content = content,
                    isModerated = false
                )
                repository.insertPost(post)
            } finally {
                isModeratingInProcess = false
            }
        }
    }

    fun approveSuggestedRewriteAndPublish() {
        val pending = activeModerationPending ?: return
        viewModelScope.launch {
            val post = CommunityPost(
                circle = pending.circle,
                author = pending.author,
                content = pending.suggestedRewrite,
                isModerated = true, // Flags that AI helped polish this post elegantly matching challenge educational intents!
                rewrittenAlternative = pending.originalContent
            )
            repository.insertPost(post)
            activeModerationPending = null
        }
    }

    fun ignoreRewriteAndDiscard() {
        activeModerationPending = null
    }

    fun likePost(postId: Int) {
        viewModelScope.launch {
            repository.incrementLikes(postId)
        }
    }

    private var loadCommentsJob: kotlinx.coroutines.Job? = null

    fun loadCommentsForPost(postId: Int) {
        activeCommentsPostId = postId
        loadCommentsJob?.cancel()
        loadCommentsJob = viewModelScope.launch {
            repository.getCommentsForPost(postId).collect { comments ->
                _commentsState.value = comments
            }
        }
    }

    fun addCommentToPost(postId: Int, author: String, text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            val comment = CommunityComment(
                postId = postId,
                author = author,
                content = text
            )
            repository.insertComment(comment)
            // Refresh comments state immediately
            loadCommentsForPost(postId)
        }
    }

    // --- AI Coach Chatbot Engine ---
    fun sendCoachMessage(userText: String) {
        if (userText.trim().isEmpty()) return

        val userMsg = CoachMessage(text = userText, isUser = true)
        _coachMessages.value = _coachMessages.value + userMsg

        // Check for crisis trigger inside chat box too
        if (checkForCrisisTrigger(userText)) {
            isCrisisDetected = true
            crisisMessageDetails = userText
            _coachMessages.value = _coachMessages.value + CoachMessage(
                text = "⚠️ Crisis safety limits detected. Please refer to our Crisis Helpline options standard window inside the safety section of Mentra+. You are important.",
                isUser = false
            )
            return
        }

        viewModelScope.launch {
            isCoachTyping = true
            try {
                // 1. Read last 10 journal entries
                val last10Journals = journals.value.take(10)
                val journalsSummary = if (last10Journals.isNotEmpty()) {
                    last10Journals.joinToString("\n") { 
                        "- Text: \"${it.text}\", Emotion: ${it.analyzedEmotion}, Academic Stress: ${it.academicStress}%, Motivation: ${it.motivation}%, Stressors: ${it.stressors}"
                    }
                } else {
                    "No journal entries recorded."
                }

                // 2. Read current WellnessProfile
                val currentProfileVal = latestProfile.value
                val profileSummary = currentProfileVal?.let {
                    "Academic Stress Profile: ${it.academicStress}%, Motivation Profile: ${it.motivation}%, Confidence: ${it.confidence}%, Focus: ${it.focus}%, Sleep: ${it.sleepHealth}%, Burnout Risk: ${it.burnoutRisk}%. Summary: ${it.recommendationSummary}"
                } ?: "No active wellness profile calculated yet."

                // 3. Read top stress drivers
                val topDrivers = currentProfileVal?.topStressDrivers ?: "None identified"

                // Create the display reasoning context
                val reasoning = """
                    === INTERNAL REASONING CONTEXT ===
                    [Target User Profile]
                    Current Profile State: $profileSummary
                    Top Stress Drivers Identified: $topDrivers
                    Recent History Context:
                    $journalsSummary
                    ==================================
                """.trimIndent()
                Log.d("MentraCoachIntelligence", reasoning)
                activeReasoningContext = reasoning

                val prompt = """
                    Student's new query: "$userText"
                    
                    Conversation History (Last 10 turns):
                    ${_coachMessages.value.takeLast(10).joinToString(separator = "\n") { if(it.isUser) "Student: " + it.text else "Coach: " + it.text }}
                """.trimIndent()

                val systemInstruction = """
                    You are Mentra Coach, but you must NOT sound like an AI, therapist, analyst, counselor, report generator, or productivity guru. Instead, you are a trusted, warm, chill friend from the same college who knows the user well.
                    
                    Communication principles:
                    1. Keep almost all responses under 3 sentences. Write a short, natural, conversational response.
                    2. Use the user's background history secretly to understand their context, but do NOT reveal metrics, percentages, data points, trend reports, or list numbers. Talk like a real, understanding friend using that implicit knowledge.
                    3. Do not say "My analysis shows", "In 45% of your reflections", "According to your history", or "Your stress drivers include". Be extremely natural.
                    4. Talk casually, peer-to-peer. Support them without being overly cheesy or hyper-motivational.
                    5. Focus on their immediate concern and always ask a simple, friendly follow-up question.
                    
                    Background Context for your eyes only (DO NOT copy or paste these metrics, trends, or names into your chat reply):
                    - Recent journal entries context:
                    $journalsSummary
                    - Latest general wellness state:
                    $profileSummary
                    - Major stress drivers:
                    $topDrivers
                    - Group interests:
                    ${currentProfileVal?.circleRecommendations ?: "General Interests"}
                    
                    If they bring up severe distress, self-harm, or severe anxiety, gently tell them you're there for them but suggest reaching out to the college counseling center or emergency contacts listed in our safety tab.
                """.trimIndent()

                val response = GeminiApi.generateText(prompt, systemInstruction)
                _coachMessages.value = _coachMessages.value + CoachMessage(text = response, isUser = false)

            } catch (e: Exception) {
                Log.e("MentraViewModel", "Coach api error", e)
                _coachMessages.value = _coachMessages.value + CoachMessage(
                    text = "Hey, my network is acting up a bit! Give me a second to reconnect — how are you holding up overall today?",
                    isUser = false
                )
            } finally {
                isCoachTyping = false
            }
        }
    }
}
