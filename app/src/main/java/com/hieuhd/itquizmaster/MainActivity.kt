package com.hieuhd.itquizmaster

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private const val PREFS_NAME = "it_quiz_master_prefs"
private const val KEY_HIGH_SCORE = "high_score"
private const val QUESTION_TIME_SECONDS = 15
private const val POINTS_PER_CORRECT = 10

private val AppBackground = Color(0xFFF3F6FB)
private val SurfaceWhite = Color(0xFFFFFFFF)
private val PrimaryBlue = Color(0xFF1E56D9)
private val PrimaryBlueDark = Color(0xFF163FA3)
private val PrimaryBlueSoft = Color(0xFFE8F0FE)
private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF475569)
private val BorderSubtle = Color(0xFFDCE4F0)
private val SuccessGreen = Color(0xFF15803D)
private val SuccessGreenBg = Color(0xFFDCFCE7)
private val ErrorRed = Color(0xFFDC2626)
private val ErrorRedBg = Color(0xFFFEE2E2)
private val WarningAmber = Color(0xFFD97706)
private val WarningAmberBg = Color(0xFFFEF3C7)
private val TrophyGold = Color(0xFFB45309)

private val QuizColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    secondary = Color(0xFF334155),
    onSecondary = Color.White
)

enum class AppScreen {
    HOME,
    QUIZ,
    RESULT,
    AUTHOR
}

enum class QuizCategory(val displayName: String) {
    ALL("Tất cả (15 câu)"),
    ANDROID_KOTLIN("Android & Kotlin"),
    GIT_CS("Git & Khoa học máy tính")
}

data class QuizQuestion(
    val id: Int,
    val category: QuizCategory,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

private val questionBank: List<QuizQuestion> = listOf(
    QuizQuestion(
        id = 1,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "File APK trên hệ điều hành Android có ý nghĩa là gì?",
        options = listOf(
            "Android Package Kit",
            "Android Program Kernel",
            "Application Process Key",
            "Automated Play Kotlin"
        ),
        correctIndex = 0,
        explanation = "APK (Android Package Kit) là định dạng tệp cài đặt chứa mã biên dịch, tài nguyên và file Manifest của ứng dụng Android."
    ),
    QuizQuestion(
        id = 2,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Trong vòng đời Activity, phương thức nào được gọi đầu tiên khi màn hình được khởi tạo?",
        options = listOf(
            "onStart()",
            "onResume()",
            "onCreate()",
            "onRestart()"
        ),
        correctIndex = 2,
        explanation = "onCreate() luôn là phương thức đầu tiên chạy khi Activity được tạo ra, thường dùng để khởi tạo giao diện và trạng thái."
    ),
    QuizQuestion(
        id = 3,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Jetpack Compose xây dựng giao diện người dùng theo mô hình nào?",
        options = listOf(
            "Kéo thả file XML tĩnh",
            "Lập trình khai báo (Declarative UI)",
            "Chỉnh sửa HTML/CSS trực tiếp",
            "Lập trình thủ tục bằng SQL"
        ),
        correctIndex = 1,
        explanation = "Jetpack Compose là bộ công cụ UI khai báo hiện đại: bạn mô tả giao diện dựa trên trạng thái (State) và Compose tự cập nhật khi dữ liệu đổi."
    ),
    QuizQuestion(
        id = 4,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Công cụ nào chịu trách nhiệm quản lý thư viện và biên dịch mã nguồn thành APK trong Android Studio?",
        options = listOf(
            "Gradle",
            "MySQL",
            "Docker",
            "Nginx"
        ),
        correctIndex = 0,
        explanation = "Gradle là hệ thống tự động hóa build mặc định của Android Studio, giúp tải dependency và đóng gói ứng dụng thành file APK hoặc AAB."
    ),
    QuizQuestion(
        id = 5,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Trong ngôn ngữ Kotlin, từ khóa nào dùng để khai báo biến chỉ đọc (không gán lại được)?",
        options = listOf(
            "var",
            "let",
            "val",
            "constvar"
        ),
        correctIndex = 2,
        explanation = "val khai báo tham chiếu bất biến (read-only), giúp mã Kotlin an toàn và hạn chế lỗi thay đổi dữ liệu ngoài ý muốn."
    ),
    QuizQuestion(
        id = 6,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Trong Jetpack Compose, hàm nào giúp giữ lại giá trị State qua các lần Recomposition?",
        options = listOf(
            "repeat",
            "remember",
            "reload",
            "reflect"
        ),
        correctIndex = 1,
        explanation = "remember lưu đối tượng trong bộ nhớ Composition để giá trị không bị đặt lại về mặc định mỗi khi giao diện vẽ lại."
    ),
    QuizQuestion(
        id = 7,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Tệp nào khai báo package name, các Activity và quyền truy cập (Permissions) của ứng dụng Android?",
        options = listOf(
            "strings.xml",
            "settings.gradle.kts",
            "AndroidManifest.xml",
            "colors.xml"
        ),
        correctIndex = 2,
        explanation = "AndroidManifest.xml là tệp cấu hình bắt buộc cung cấp thông tin cốt lõi của ứng dụng cho hệ điều hành Android."
    ),
    QuizQuestion(
        id = 8,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "SharedPreferences trong Android phù hợp nhất để lưu loại dữ liệu nào?",
        options = listOf(
            "Video dung lượng lớn",
            "Cặp khóa - giá trị nhỏ như High Score",
            "Cơ sở dữ liệu hàng triệu bản ghi",
            "Tệp âm thanh chất lượng cao"
        ),
        correctIndex = 1,
        explanation = "SharedPreferences rất nhẹ và nhanh để lưu cấu hình đơn giản, cờ trạng thái hoặc điểm kỷ lục (High Score) offline dưới dạng key-value."
    ),
    QuizQuestion(
        id = 9,
        category = QuizCategory.GIT_CS,
        question = "Lệnh Git nào dùng để tải toàn bộ một kho mã nguồn (repository) từ GitHub về máy tính?",
        options = listOf(
            "git push",
            "git clone",
            "git merge",
            "git status"
        ),
        correctIndex = 1,
        explanation = "git clone <url> sẽ sao chép toàn bộ repository cùng lịch sử commit từ GitHub về thư mục trên máy cục bộ."
    ),
    QuizQuestion(
        id = 10,
        category = QuizCategory.GIT_CS,
        question = "Trong Git, lệnh nào dùng để ghi nhận các thay đổi đã staging thành một phiên bản lịch sử mới?",
        options = listOf(
            "git commit",
            "git pull",
            "git fetch",
            "git branch"
        ),
        correctIndex = 0,
        explanation = "git commit -m \"nội dung\" đóng gói các thay đổi đã được git add thành một snapshot trong lịch sử dự án."
    ),
    QuizQuestion(
        id = 11,
        category = QuizCategory.GIT_CS,
        question = "Lợi ích chính của việc sử dụng nhánh (branch) trong Git là gì?",
        options = listOf(
            "Tăng tốc độ CPU khi biên dịch",
            "Phát triển tính năng độc lập không ảnh hưởng nhánh chính",
            "Tự động nén ảnh trong ứng dụng",
            "Thay thế hoàn toàn ngôn ngữ lập trình"
        ),
        correctIndex = 1,
        explanation = "Branch cho phép lập trình viên thử nghiệm hoặc làm tính năng mới an toàn trước khi gộp (merge) vào nhánh main."
    ),
    QuizQuestion(
        id = 12,
        category = QuizCategory.GIT_CS,
        question = "Độ phức tạp thời gian của thuật toán tìm kiếm nhị phân (Binary Search) trên mảng đã sắp xếp là bao nhiêu?",
        options = listOf(
            "O(n²)",
            "O(n)",
            "O(log n)",
            "O(2ⁿ)"
        ),
        correctIndex = 2,
        explanation = "Binary Search chia đôi khoảng tìm kiếm sau mỗi bước nên đạt độ phức tạp rất tối ưu là O(log n)."
    ),
    QuizQuestion(
        id = 13,
        category = QuizCategory.GIT_CS,
        question = "Bộ nhớ nào sẽ bị xóa dữ liệu ngay khi tắt nguồn thiết bị?",
        options = listOf(
            "RAM",
            "SSD",
            "Ổ cứng HDD",
            "Thẻ nhớ microSD"
        ),
        correctIndex = 0,
        explanation = "RAM là bộ nhớ khả biến (volatile memory) dùng để lưu dữ liệu đang chạy tạm thời và sẽ mất dữ liệu khi ngừng cấp điện."
    ),
    QuizQuestion(
        id = 14,
        category = QuizCategory.GIT_CS,
        question = "Mã trạng thái HTTP 404 có ý nghĩa gì?",
        options = listOf(
            "Yêu cầu thành công",
            "Không tìm thấy tài nguyên (Not Found)",
            "Máy chủ quá tải tạm thời",
            "Chuyển hướng vĩnh viễn"
        ),
        correctIndex = 1,
        explanation = "HTTP 404 (Not Found) cho biết máy chủ hoạt động bình thường nhưng không tìm thấy đường dẫn hoặc tài nguyên được yêu cầu."
    ),
    QuizQuestion(
        id = 15,
        category = QuizCategory.GIT_CS,
        question = "Tính chất nào trong lập trình hướng đối tượng (OOP) cho phép lớp con tái sử dụng thuộc tính và phương thức của lớp cha?",
        options = listOf(
            "Đóng gói (Encapsulation)",
            "Kế thừa (Inheritance)",
            "Trừu tượng (Abstraction)",
            "Biên dịch (Compilation)"
        ),
        correctIndex = 1,
        explanation = "Kế thừa (Inheritance) giúp lớp con thừa hưởng đặc điểm của lớp cha, giảm lặp code và dễ mở rộng hệ thống."
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = QuizColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppBackground
                ) {
                    ITQuizMasterApp()
                }
            }
        }
    }
}

@Composable
fun ITQuizMasterApp() {
    val context = LocalContext.current
    val sharedPrefs = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var selectedCategory by remember { mutableStateOf(QuizCategory.ALL) }
    var highScore by remember {
        mutableIntStateOf(sharedPrefs.getInt(KEY_HIGH_SCORE, 0))
    }

    var activeQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedAnswerIndex by remember { mutableIntStateOf(-1) }
    var isAnswered by remember { mutableStateOf(false) }
    var isTimedOut by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(QUESTION_TIME_SECONDS) }
    var isNewRecord by remember { mutableStateOf(false) }
    var sessionKey by remember { mutableIntStateOf(0) }

    fun startQuiz(category: QuizCategory) {
        val filtered = when (category) {
            QuizCategory.ALL -> questionBank
            else -> questionBank.filter { it.category == category }
        }
        activeQuestions = filtered.shuffled()
        currentIndex = 0
        score = 0
        correctCount = 0
        selectedAnswerIndex = -1
        isAnswered = false
        isTimedOut = false
        timeLeft = QUESTION_TIME_SECONDS
        isNewRecord = false
        sessionKey++
        currentScreen = AppScreen.QUIZ
    }

    fun finishQuiz() {
        if (score > highScore) {
            highScore = score
            sharedPrefs.edit().putInt(KEY_HIGH_SCORE, highScore).apply()
            isNewRecord = true
        } else {
            isNewRecord = false
        }
        currentScreen = AppScreen.RESULT
    }

    LaunchedEffect(currentScreen, currentIndex, isAnswered, sessionKey) {
        if (currentScreen == AppScreen.QUIZ && !isAnswered) {
            timeLeft = QUESTION_TIME_SECONDS
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            isTimedOut = true
            isAnswered = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .systemBarsPadding()
    ) {
        when (currentScreen) {
            AppScreen.HOME -> HomeScreen(
                selectedCategory = selectedCategory,
                highScore = highScore,
                totalQuestions = questionBank.size,
                androidCount = questionBank.count { it.category == QuizCategory.ANDROID_KOTLIN },
                gitCsCount = questionBank.count { it.category == QuizCategory.GIT_CS },
                onSelectCategory = { selectedCategory = it },
                onStartClick = { startQuiz(selectedCategory) },
                onAuthorClick = { currentScreen = AppScreen.AUTHOR }
            )

            AppScreen.QUIZ -> {
                val question = activeQuestions.getOrNull(currentIndex)
                if (question != null) {
                    QuizScreen(
                        question = question,
                        currentIndex = currentIndex,
                        totalQuestions = activeQuestions.size,
                        score = score,
                        timeLeft = timeLeft,
                        selectedAnswerIndex = selectedAnswerIndex,
                        isAnswered = isAnswered,
                        isTimedOut = isTimedOut,
                        onSelectAnswer = { optionIndex ->
                            if (!isAnswered) {
                                selectedAnswerIndex = optionIndex
                                isAnswered = true
                                isTimedOut = false
                                if (optionIndex == question.correctIndex) {
                                    score += POINTS_PER_CORRECT
                                    correctCount++
                                }
                            }
                        },
                        onNextClick = {
                            if (currentIndex < activeQuestions.lastIndex) {
                                currentIndex++
                                selectedAnswerIndex = -1
                                isAnswered = false
                                isTimedOut = false
                                timeLeft = QUESTION_TIME_SECONDS
                            } else {
                                finishQuiz()
                            }
                        },
                        onExitClick = {
                            currentScreen = AppScreen.HOME
                        }
                    )
                }
            }

            AppScreen.RESULT -> ResultScreen(
                score = score,
                correctCount = correctCount,
                totalQuestions = activeQuestions.size,
                highScore = highScore,
                isNewRecord = isNewRecord,
                categoryName = selectedCategory.displayName,
                onReplayClick = { startQuiz(selectedCategory) },
                onHomeClick = { currentScreen = AppScreen.HOME }
            )

            AppScreen.AUTHOR -> AuthorScreen(
                onBackClick = { currentScreen = AppScreen.HOME }
            )
        }
    }
}

@Composable
private fun AppHeaderBar(
    title: String,
    rightActionLabel: String? = null,
    onRightActionClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            if (rightActionLabel != null && onRightActionClick != null) {
                OutlinedButton(
                    onClick = onRightActionClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    Text(
                        text = rightActionLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    selectedCategory: QuizCategory,
    highScore: Int,
    totalQuestions: Int,
    androidCount: Int,
    gitCsCount: Int,
    onSelectCategory: (QuizCategory) -> Unit,
    onStartClick: () -> Unit,
    onAuthorClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(title = "🧠 IT Quiz Master")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryBlue),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "🧠 IT Quiz Master",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Thử thách kiến thức Lập trình & Android",
                        fontSize = 15.sp,
                        color = Color(0xFFDBEAFE),
                        lineHeight = 22.sp
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderSubtle),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🏆 Kỷ lục cao nhất (High Score)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$highScore điểm",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TrophyGold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(48.dp)
                            .background(BorderSubtle)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Ngân hàng câu hỏi",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$totalQuestions câu",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Chọn chủ đề thử thách",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                CategoryButton(
                    title = QuizCategory.ALL.displayName,
                    subtitle = "Tổng hợp Android, Kotlin, Git và nền tảng Khoa học máy tính",
                    isSelected = selectedCategory == QuizCategory.ALL,
                    onClick = { onSelectCategory(QuizCategory.ALL) }
                )

                CategoryButton(
                    title = QuizCategory.ANDROID_KOTLIN.displayName,
                    subtitle = "$androidCount câu hỏi về APK, Activity, Compose, Gradle & Kotlin",
                    isSelected = selectedCategory == QuizCategory.ANDROID_KOTLIN,
                    onClick = { onSelectCategory(QuizCategory.ANDROID_KOTLIN) }
                )

                CategoryButton(
                    title = QuizCategory.GIT_CS.displayName,
                    subtitle = "$gitCsCount câu hỏi về Git, GitHub, thuật toán, bộ nhớ & OOP",
                    isSelected = selectedCategory == QuizCategory.GIT_CS,
                    onClick = { onSelectCategory(QuizCategory.GIT_CS) }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "🚀 Bắt đầu chơi ngay",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onAuthorClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceWhite,
                    contentColor = TextPrimary
                )
            ) {
                Text(
                    text = "👤 Thông tin tác giả",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Mỗi câu trả lời đúng +10 điểm • Giới hạn 15 giây / câu • Lưu kỷ lục offline",
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun CategoryButton(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) PrimaryBlueSoft else SurfaceWhite
    val borderColor = if (isSelected) PrimaryBlue else BorderSubtle
    val titleColor = if (isSelected) PrimaryBlueDark else TextPrimary

    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = bgColor,
            contentColor = titleColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSelected) "✅" else "○",
                fontSize = 16.sp,
                color = if (isSelected) PrimaryBlue else TextSecondary
            )
        }
    }
}

@Composable
private fun QuizScreen(
    question: QuizQuestion,
    currentIndex: Int,
    totalQuestions: Int,
    score: Int,
    timeLeft: Int,
    selectedAnswerIndex: Int,
    isAnswered: Boolean,
    isTimedOut: Boolean,
    onSelectAnswer: (Int) -> Unit,
    onNextClick: () -> Unit,
    onExitClick: () -> Unit
) {
    val optionLabels = listOf("A", "B", "C", "D")
    val timerProgress = (timeLeft.toFloat() / QUESTION_TIME_SECONDS.toFloat()).coerceIn(0f, 1f)
    val timerColor = when {
        timeLeft <= 4 -> ErrorRed
        timeLeft <= 8 -> WarningAmber
        else -> PrimaryBlue
    }
    val isLastQuestion = currentIndex == totalQuestions - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(
            title = "🧠 IT Quiz Master",
            rightActionLabel = "Thoát",
            onRightActionClick = onExitClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Câu ${currentIndex + 1} / $totalQuestions",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "🏆 $score điểm",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTimedOut) "⏱️ Hết giờ!" else "⏱️ Thời gian còn lại",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isTimedOut) ErrorRed else TextSecondary
                        )
                        Text(
                            text = "${timeLeft}s",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = timerColor
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = timerProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = timerColor,
                        trackColor = Color(0xFFE2E8F0)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderSubtle),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = question.category.displayName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = question.question,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        lineHeight = 26.sp
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                question.options.forEachIndexed { index, optionText ->
                    val isCorrectOption = index == question.correctIndex
                    val isChosenOption = index == selectedAnswerIndex

                    val containerColor = when {
                        !isAnswered -> SurfaceWhite
                        isCorrectOption -> SuccessGreenBg
                        isChosenOption && !isCorrectOption -> ErrorRedBg
                        else -> Color(0xFFF8FAFC)
                    }
                    val contentColor = when {
                        !isAnswered -> TextPrimary
                        isCorrectOption -> SuccessGreen
                        isChosenOption && !isCorrectOption -> ErrorRed
                        else -> TextSecondary
                    }
                    val borderColor = when {
                        !isAnswered -> BorderSubtle
                        isCorrectOption -> SuccessGreen
                        isChosenOption && !isCorrectOption -> ErrorRed
                        else -> BorderSubtle
                    }
                    val statusEmoji = when {
                        !isAnswered -> ""
                        isCorrectOption -> "✅"
                        isChosenOption && !isCorrectOption -> "❌"
                        else -> ""
                    }

                    Button(
                        onClick = { onSelectAnswer(index) },
                        enabled = !isAnswered,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isAnswered && (isCorrectOption || isChosenOption)) 2.dp else 1.dp,
                            color = borderColor
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = containerColor,
                            contentColor = contentColor,
                            disabledContainerColor = containerColor,
                            disabledContentColor = contentColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = if (!isAnswered) 1.dp else 0.dp,
                            disabledElevation = 0.dp
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                !isAnswered -> PrimaryBlueSoft
                                                isCorrectOption -> SuccessGreen
                                                isChosenOption && !isCorrectOption -> ErrorRed
                                                else -> Color(0xFFE2E8F0)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = optionLabels.getOrElse(index) { "?" },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAnswered && (isCorrectOption || isChosenOption)) {
                                            Color.White
                                        } else {
                                            PrimaryBlueDark
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = optionText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = contentColor,
                                    lineHeight = 20.sp
                                )
                            }
                            if (statusEmoji.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = statusEmoji,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }
            }

            if (isAnswered) {
                val feedbackTitle = when {
                    isTimedOut -> "⏱️ Hết giờ! Đáp án đúng là ${optionLabels[question.correctIndex]}"
                    selectedAnswerIndex == question.correctIndex -> "✅ Chính xác! +$POINTS_PER_CORRECT điểm"
                    else -> "❌ Chưa chính xác! Đáp án đúng là ${optionLabels[question.correctIndex]}"
                }
                val cardBg = when {
                    isTimedOut -> WarningAmberBg
                    selectedAnswerIndex == question.correctIndex -> SuccessGreenBg
                    else -> ErrorRedBg
                }
                val cardBorder = when {
                    isTimedOut -> WarningAmber
                    selectedAnswerIndex == question.correctIndex -> SuccessGreen
                    else -> ErrorRed
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = feedbackTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "💡 Giải thích: ${question.explanation}",
                            fontSize = 14.sp,
                            color = TextPrimary,
                            lineHeight = 20.sp
                        )
                    }
                }

                Button(
                    onClick = onNextClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (isLastQuestion) "Xem kết quả 🏁" else "Câu tiếp theo ➔",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultScreen(
    score: Int,
    correctCount: Int,
    totalQuestions: Int,
    highScore: Int,
    isNewRecord: Boolean,
    categoryName: String,
    onReplayClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    val maxScore = totalQuestions * POINTS_PER_CORRECT
    val ratio = if (totalQuestions > 0) correctCount.toFloat() / totalQuestions.toFloat() else 0f

    val badgeTitle = when {
        ratio >= 0.8f -> "🏆 Bậc thầy Android"
        ratio >= 0.5f -> "💻 Lập trình viên cứng"
        else -> "🌱 Tân binh IT"
    }
    val encouragement = when {
        ratio >= 0.8f -> "Xuất sắc! Bạn nắm rất vững kiến thức lập trình & Android."
        ratio >= 0.5f -> "Làm tốt lắm! Ôn thêm một chút nữa là chạm mốc bậc thầy."
        else -> "Khởi đầu rất tốt! Hãy thử chơi lại để cải thiện điểm số nhé."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(title = "🏁 Kết quả lượt chơi")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isNewRecord) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WarningAmberBg),
                    border = BorderStroke(1.5.dp, WarningAmber)
                ) {
                    Text(
                        text = "🎉 KỶ LỤC MỚI!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TrophyGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderSubtle),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = badgeTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryBlue,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Chủ đề: $categoryName",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "$score",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "điểm / tối đa $maxScore điểm",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BorderSubtle)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Số câu đúng",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$correctCount / $totalQuestions",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Kỷ lục cao nhất",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$highScore điểm",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TrophyGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = encouragement,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            Button(
                onClick = onReplayClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "🔄 Chơi lại",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onHomeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceWhite,
                    contentColor = TextPrimary
                )
            ) {
                Text(
                    text = "🏠 Về màn hình chính",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AuthorScreen(
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(title = "👤 Thông tin tác giả")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderSubtle),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "👤",
                                fontSize = 34.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Hoàng Đình Hiếu",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "IT Quiz Master - Đố Vui Lập Trình & Android",
                            fontSize = 13.sp,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BorderSubtle)
                    )

                    AuthorInfoRow(label = "Họ và tên", value = "Hoàng Đình Hiếu")
                    AuthorInfoRow(label = "Mã sinh viên", value = "K235480106025")
                    AuthorInfoRow(label = "Lớp", value = "K59KTP.K01")
                    AuthorInfoRow(
                        label = "Môn học",
                        value = "Phát triển ứng dụng trên thiết bị di động"
                    )
                    AuthorInfoRow(
                        label = "Quy trình thực hiện",
                        value = "Google AI Studio (Prompting) -> GitHub -> Android Studio (Build APK & Emulator)"
                    )
                }
            }

            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "⬅ Quay lại trang chủ",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AuthorInfoRow(
    label: String,
    value: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            lineHeight = 22.sp
        )
    }
}
