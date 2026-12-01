package com.egekilavuz.economylab.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.egekilavuz.economylab.data.ContentLoader
import com.egekilavuz.economylab.data.DailyQuizRemote
import com.egekilavuz.economylab.data.JsonDailyQuestion
import com.egekilavuz.economylab.data.ProgressManager
import com.egekilavuz.economylab.data.XpManager
import com.egekilavuz.economylab.data.pickDailyQuestions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyQuizScreen(
    contentLoader: ContentLoader,
    xpManager: XpManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val content = remember { contentLoader.load(context) }
    val progressManager = remember { ProgressManager(context) }

    val monthKey = remember { xpManager.getCurrentMonthKey() }
    val todayDay = remember { xpManager.getTodayDayOfMonth() }
    val usedIds = remember { xpManager.getUsedDailyQuestionIds() }

    // 1) Son önbellek + APK içindeki yedek ile hemen bir havuz kur
    val fallbackMonths = remember(content) { content.dailyQuiz }
    val cached = remember { DailyQuizRemote.loadCached(context) }
    var quizMonths by remember {
        mutableStateOf(fallbackMonths + (cached?.months ?: emptyMap()))
    }

    // 2) GitHub Pages'ten arka planda güncelle
    var refreshing by remember { mutableStateOf(true) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var lastError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(refreshKey) {
        refreshing = true
        lastError = null
        DailyQuizRemote.refresh(context) { payload, error ->
            if (payload != null) {
                quizMonths = fallbackMonths + payload.months
            }
            lastError = error
            refreshing = false
        }
    }

    val monthPool: List<JsonDailyQuestion> = quizMonths[monthKey].orEmpty()

    var started by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<JsonDailyQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isAnswered by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var xpEarned by remember { mutableIntStateOf(0) }

    val alreadyDone = remember { xpManager.isDailyQuizDone() }
    val currentQ = if (currentIndex < questions.size) questions[currentIndex] else null

    fun startQuiz() {
        val selected = pickDailyQuestions(
            pool = monthPool,
            usedIds = usedIds,
            monthKey = monthKey,
            dayOfMonth = todayDay
        )
        if (selected.isEmpty()) return
        questions = selected
        currentIndex = 0
        selectedAnswer = -1
        correctCount = 0
        isAnswered = false
        finished = false
        started = true
    }

    fun handleAnswer(choiceIndex: Int) {
        if (isAnswered) return
        selectedAnswer = choiceIndex
        isAnswered = true
        if (choiceIndex == currentQ?.correctIndex) {
            correctCount++
        }
    }

    fun nextQuestion() {
        if (currentIndex + 1 >= questions.size) {
            finished = true
            questions.forEach { q -> xpManager.markDailyQuestionUsed(q.id) }
            val xp = if (correctCount == questions.size) {
                XpManager.XP_DAILY_QUIZ + 15
            } else {
                XpManager.XP_DAILY_QUIZ
            }
            xpEarned = xp
            xpManager.addXp(xp)
            xpManager.markDailyQuizDone()
            progressManager.markDailyQuizCompleted()
        } else {
            currentIndex++
            selectedAnswer = -1
            isAnswered = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🌟 Günlük Quiz",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                )
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("🌟 Günlük Quiz", fontWeight = FontWeight.Bold)
                    Text(
                        "Her gün 5 rastgele soru. Tümünü doğru bil + bonus!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Sorular GitHub Pages'ten güncellenir; çevrimdışı yedek cihazda tutulur.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            when {
                alreadyDone && !finished -> CompletedCard()
                monthPool.isEmpty() && !started && !finished -> {
                    if (refreshing) {
                        LoadingCard()
                    } else {
                        EmptyCard(
                            error = lastError,
                            onRetry = { refreshKey++ }
                        )
                    }
                }
                finished -> ResultCard(
                    correctCount = correctCount,
                    total = questions.size,
                    xpEarned = xpEarned,
                    onBack = onBack
                )
                !started -> StartCard(
                    poolSize = monthPool.size,
                    refreshing = refreshing,
                    onStart = { startQuiz() }
                )
                currentQ != null -> {
                    val question = currentQ

                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questions.size },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Soru ${currentIndex + 1}/${questions.size} · Günlük",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(16.dp))

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                        )
                    ) {
                        Text(
                            text = question.q,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(20.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    question.choices.forEachIndexed { index, choice ->
                        val isCorrect = index == question.correctIndex
                        val isSelected = index == selectedAnswer

                        val backgroundColor by animateColorAsState(
                            targetValue = when {
                                isAnswered && isCorrect -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                isAnswered && isSelected && !isCorrect -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                            },
                            label = "answerBg"
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = backgroundColor),
                            onClick = { handleAnswer(index) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${('A' + index)}", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(12.dp))
                                Text(choice, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (isAnswered) {
                        Spacer(Modifier.height(12.dp))
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            )
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(
                                    text = if (selectedAnswer == question.correctIndex) "✅ Doğru!" else "❌ Yanlış",
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedAnswer == question.correctIndex)
                                        MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                                )
                                Text(
                                    question.explain,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = { nextQuestion() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (currentIndex + 1 >= questions.size) "Sonuçları Gör" else "Sonraki Soru",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                else -> EmptyCard(
                    error = lastError,
                    onRetry = { refreshKey++ }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StartCard(poolSize: Int, refreshing: Boolean, onStart: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        )
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                "$poolSize soruluk havuzdan bugün için 5 soru seçilecek.",
                style = MaterialTheme.typography.bodyMedium
            )
            if (refreshing) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "GitHub Pages'ten güncel sorular kontrol ediliyor...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Başla", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LoadingCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(12.dp))
            Text("Günlük sorular yükleniyor...", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun EmptyCard(error: String?, onRetry: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
        )
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("Bu ay için soru bulunamadı", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                error ?: "İnternet bağlantını kontrol edip tekrar deneyebilirsin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Tekrar Dene")
            }
        }
    }
}

@Composable
private fun CompletedCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
        )
    ) {
        Column(
            Modifier.padding(20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("✅ Bugünkü quiz tamamlandı!", fontWeight = FontWeight.Bold)
            Text(
                "Yarın yeni sorularla tekrar gel.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ResultCard(
    correctCount: Int,
    total: Int,
    xpEarned: Int,
    onBack: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        )
    ) {
        Column(
            Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "✅ Günlük Quiz Bitti!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "$correctCount / $total",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = when {
                    correctCount == total -> MaterialTheme.colorScheme.secondary
                    correctCount >= 3 -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                }
            )
            if (correctCount == total) {
                Text("Mükemmel! 🎉", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "+$xpEarned XP kazandın!",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Ana Sayfaya Dön")
            }
        }
    }
}
