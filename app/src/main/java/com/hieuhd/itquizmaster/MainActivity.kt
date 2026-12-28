package com.hieuhd.itquizmaster

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.darkColorScheme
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
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PREFS_NAME = "it_quiz_master_prefs"
private const val KEY_HIGH_SCORE = "high_score"
private const val KEY_DARK_MODE = "dark_mode"
private const val KEY_SOUND_ENABLED = "sound_enabled"
private const val KEY_HISTORY_JSON = "history_json"
private const val QUESTION_TIME_SECONDS = 15
private const val BASE_POINTS = 10
private const val STREAK_BONUS = 5

private data class AppPalette(
    val bg: Color,
    val surface: Color,
    val primary: Color,
    val primaryDark: Color,
    val primarySoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val success: Color,
    val successBg: Color,
    val error: Color,
    val errorBg: Color,
    val warning: Color,
    val warningBg: Color,
    val gold: Color,
    val trackBg: Color
)

private val LightPalette = AppPalette(
    bg = Color(0xFFF3F6FB),
    surface = Color(0xFFFFFFFF),
    primary = Color(0xFF1E56D9),
    primaryDark = Color(0xFF163FA3),
    primarySoft = Color(0xFFE8F0FE),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    border = Color(0xFFDCE4F0),
    success = Color(0xFF15803D),
    successBg = Color(0xFFDCFCE7),
    error = Color(0xFFDC2626),
    errorBg = Color(0xFFFEE2E2),
    warning = Color(0xFFD97706),
    warningBg = Color(0xFFFEF3C7),
    gold = Color(0xFFB45309),
    trackBg = Color(0xFFE2E8F0)
)

private val DarkPalette = AppPalette(
    bg = Color(0xFF0B1120),
    surface = Color(0xFF162033),
    primary = Color(0xFF3B82F6),
    primaryDark = Color(0xFF93C5FD),
    primarySoft = Color(0xFF1E3A5F),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    border = Color(0xFF283548),
    success = Color(0xFF4ADE80),
    successBg = Color(0xFF133A26),
    error = Color(0xFFF87171),
    errorBg = Color(0xFF451A1A),
    warning = Color(0xFFFBBF24),
    warningBg = Color(0xFF422E0D),
    gold = Color(0xFFFBBF24),
    trackBg = Color(0xFF283548)
)

enum class AppScreen {
    HOME,
    QUIZ,
    RESULT,
    REVIEW,
    HISTORY,
    AUTHOR
}

enum class QuizCategory(val displayName: String) {
    ALL("Tất cả (30 câu)"),
    ANDROID_KOTLIN("Android & Kotlin"),
    COMPOSE_GRADLE("Jetpack Compose & Gradle"),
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

data class WrongAnswerRecord(
    val question: QuizQuestion,
    val chosenIndex: Int,
    val isTimedOut: Boolean
)

data class PlayHistoryItem(
    val timestamp: String,
    val category: String,
    val score: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val maxStreak: Int
)

private val questionBank: List<QuizQuestion> = listOf(
    // --- CHỦ ĐỀ 1: ANDROID & KOTLIN (10 CÂU) ---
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
        options = listOf("onStart()", "onResume()", "onCreate()", "onRestart()"),
        correctIndex = 2,
        explanation = "onCreate() luôn là phương thức đầu tiên chạy khi Activity được tạo ra, dùng để khởi tạo giao diện và trạng thái."
    ),
    QuizQuestion(
        id = 3,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Trong Kotlin, từ khóa nào dùng để khai báo biến chỉ đọc (không thể gán lại giá trị)?",
        options = listOf("var", "let", "val", "constvar"),
        correctIndex = 2,
        explanation = "val khai báo tham chiếu bất biến (read-only), giúp mã Kotlin an toàn và hạn chế lỗi thay đổi dữ liệu ngoài ý muốn."
    ),
    QuizQuestion(
        id = 4,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Tệp nào khai báo package name, các Activity và quyền truy cập (Permissions) của ứng dụng Android?",
        options = listOf("strings.xml", "settings.gradle.kts", "AndroidManifest.xml", "colors.xml"),
        correctIndex = 2,
        explanation = "AndroidManifest.xml là tệp cấu hình bắt buộc cung cấp thông tin cốt lõi của ứng dụng cho hệ điều hành Android."
    ),
    QuizQuestion(
        id = 5,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "SharedPreferences trong Android phù hợp nhất để lưu loại dữ liệu nào?",
        options = listOf(
            "Video dung lượng lớn",
            "Cặp khóa - giá trị nhỏ như High Score",
            "Cơ sở dữ liệu hàng triệu bản ghi",
            "Tệp âm thanh chất lượng cao"
        ),
        correctIndex = 1,
        explanation = "SharedPreferences rất nhẹ và nhanh để lưu cấu hình đơn giản hoặc điểm kỷ lục (High Score) offline dưới dạng key-value."
    ),
    QuizQuestion(
        id = 6,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Toán tử nào trong Kotlin giúp kiểm tra an toàn với giá trị null (Safe Call)?",
        options = listOf("?.", "!!", "::", "->"),
        correctIndex = 0,
        explanation = "Toán tử ?. chỉ truy cập thuộc tính/phương thức khi đối tượng khác null, giúp tránh lỗi NullPointerException."
    ),
    QuizQuestion(
        id = 7,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Thành phần nào trong Android dùng để truyền thông điệp mở một Activity mới hoặc chia sẻ dữ liệu?",
        options = listOf("Intent", "Gradle", "Layout", "Adapter"),
        correctIndex = 0,
        explanation = "Intent là đối tượng nhắn tin giúp chuyển đổi giữa các Activity, Service hoặc gửi yêu cầu sang ứng dụng khác."
    ),
    QuizQuestion(
        id = 8,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Trong Kotlin, loại class nào được thiết kế chuyên để chứa dữ liệu (tự sinh equals, hashCode, toString, copy)?",
        options = listOf("abstract class", "data class", "enum class", "inner class"),
        correctIndex = 1,
        explanation = "data class tự động sinh sẵn các hàm tiện ích chuẩn giúp code mô hình dữ liệu cực kỳ ngắn gọn."
    ),
    QuizQuestion(
        id = 9,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Công cụ dòng lệnh nào của Android SDK cho phép cài đặt APK và gỡ lỗi thiết bị qua USB?",
        options = listOf("ADB (Android Debug Bridge)", "SSH", "FTP", "NPM"),
        correctIndex = 0,
        explanation = "ADB là cầu nối giao tiếp giữa máy tính và thiết bị Android/Emulator để cài app, xem logcat và debug."
    ),
    QuizQuestion(
        id = 10,
        category = QuizCategory.ANDROID_KOTLIN,
        question = "Khi Activity bị che khuất một phần bởi hộp thoại trong suốt, phương thức vòng đời nào được gọi?",
        options = listOf("onDestroy()", "onPause()", "onCreate()", "onRestart()"),
        correctIndex = 1,
        explanation = "onPause() được gọi khi Activity mất focus nhưng vẫn còn nhìn thấy một phần trên màn hình."
    ),

    // --- CHỦ ĐỀ 2: JETPACK COMPOSE & GRADLE (10 CÂU) ---
    QuizQuestion(
        id = 11,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Jetpack Compose xây dựng giao diện người dùng theo mô hình nào?",
        options = listOf(
            "Kéo thả file XML tĩnh",
            "Lập trình khai báo (Declarative UI)",
            "Chỉnh sửa HTML/CSS trực tiếp",
            "Lập trình thủ tục bằng SQL"
        ),
        correctIndex = 1,
        explanation = "Jetpack Compose là bộ công cụ UI khai báo hiện đại: giao diện tự động cập nhật khi State thay đổi."
    ),
    QuizQuestion(
        id = 12,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Công cụ nào chịu trách nhiệm quản lý thư viện và biên dịch mã nguồn thành APK trong Android Studio?",
        options = listOf("Gradle", "MySQL", "Docker", "Nginx"),
        correctIndex = 0,
        explanation = "Gradle là hệ thống tự động hóa build mặc định của Android Studio, giúp tải dependency và đóng gói APK/AAB."
    ),
    QuizQuestion(
        id = 13,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Trong Jetpack Compose, hàm nào giúp giữ lại giá trị State qua các lần Recomposition?",
        options = listOf("repeat", "remember", "reload", "reflect"),
        correctIndex = 1,
        explanation = "remember lưu đối tượng trong bộ nhớ Composition để giá trị không bị đặt lại về mặc định mỗi khi giao diện vẽ lại."
    ),
    QuizQuestion(
        id = 14,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Composable nào dùng để sắp xếp các thành phần con theo chiều dọc từ trên xuống dưới?",
        options = listOf("Row", "Box", "Column", "Spacer"),
        correctIndex = 2,
        explanation = "Column xếp các phần tử con theo trục dọc, Row xếp theo trục ngang, còn Box xếp chồng lên nhau."
    ),
    QuizQuestion(
        id = 15,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Trong Compose, đối tượng nào dùng để chỉnh kích thước, khoảng đệm (padding), màu nền và bo góc cho UI?",
        options = listOf("Intent", "Modifier", "Bundle", "Manifest"),
        correctIndex = 1,
        explanation = "Modifier là tham số chuẩn trong Compose để trang trí và điều chỉnh bố cục của mọi Composable."
    ),
    QuizQuestion(
        id = 16,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Effect nào trong Jetpack Compose dùng để chạy Coroutine (như bộ đếm thời gian) khi key thay đổi?",
        options = listOf("LaunchedEffect", "SideEffect", "RememberEffect", "ThreadEffect"),
        correctIndex = 0,
        explanation = "LaunchedEffect khởi chạy một Coroutine gắn với vòng đời Composable và tự hủy/khởi động lại khi key thay đổi."
    ),
    QuizQuestion(
        id = 17,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Thuộc tính nào trong `app/build.gradle.kts` quy định phiên bản Android thấp nhất có thể cài đặt ứng dụng?",
        options = listOf("compileSdk", "targetSdk", "minSdk", "versionCode"),
        correctIndex = 2,
        explanation = "minSdk xác định API Level tối thiểu mà thiết bị Android cần có để cài và chạy được ứng dụng."
    ),
    QuizQuestion(
        id = 18,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Định dạng đóng gói nào được Google Play khuyến nghị khi phát hành ứng dụng lên cửa hàng?",
        options = listOf("EXE", "AAB (Android App Bundle)", "ZIP", "JAR"),
        correctIndex = 1,
        explanation = "AAB giúp Google Play tối ưu và chỉ tải phần tài nguyên phù hợp với từng cấu hình điện thoại, giảm dung lượng tải."
    ),
    QuizQuestion(
        id = 19,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Hàm `animateColorAsState` trong Jetpack Compose mang lại tác dụng gì?",
        options = listOf(
            "Lưu màu sắc vào cơ sở dữ liệu",
            "Chuyển đổi màu sắc mượt mà theo thời gian khi trạng thái đổi",
            "Nén dung lượng hình ảnh",
            "Kiểm tra độ tương phản màn hình"
        ),
        correctIndex = 1,
        explanation = "animateColorAsState tự động nội suy tạo hiệu ứng chuyển màu mượt thay vì đổi màu đột ngột."
    ),
    QuizQuestion(
        id = 20,
        category = QuizCategory.COMPOSE_GRADLE,
        question = "Annotation nào giúp xem trước giao diện Composable ngay trong Android Studio mà không cần chạy máy ảo?",
        options = listOf("@Override", "@Composable", "@Preview", "@Test"),
        correctIndex = 2,
        explanation = "Thêm @Preview lên một hàm Composable không tham số sẽ hiển thị bản xem trước trực tiếp bên cạnh trình soạn thảo."
    ),

    // --- CHỦ ĐỀ 3: GIT & KHOA HỌC MÁY TÍNH (10 CÂU) ---
    QuizQuestion(
        id = 21,
        category = QuizCategory.GIT_CS,
        question = "Lệnh Git nào dùng để tải toàn bộ một kho mã nguồn (repository) từ GitHub về máy tính?",
        options = listOf("git push", "git clone", "git merge", "git status"),
        correctIndex = 1,
        explanation = "git clone <url> sẽ sao chép toàn bộ repository cùng lịch sử commit từ GitHub về máy cục bộ."
    ),
    QuizQuestion(
        id = 22,
        category = QuizCategory.GIT_CS,
        question = "Trong Git, lệnh nào dùng để ghi nhận các thay đổi đã staging thành một phiên bản lịch sử mới?",
        options = listOf("git commit", "git pull", "git fetch", "git branch"),
        correctIndex = 0,
        explanation = "git commit -m \"nội dung\" đóng gói các thay đổi đã được git add thành một snapshot trong lịch sử dự án."
    ),
    QuizQuestion(
        id = 23,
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
        id = 24,
        category = QuizCategory.GIT_CS,
        question = "File `.gitignore` trong dự án Git dùng để làm gì?",
        options = listOf(
            "Xóa toàn bộ lịch sử commit cũ",
            "Khai báo các file/thư mục tạm không muốn đưa lên Git",
            "Mã hóa mật khẩu tài khoản GitHub",
            "Tự động chạy kiểm thử đơn vị"
        ),
        correctIndex = 1,
        explanation = ".gitignore giúp loại bỏ các thư mục build nặng như .gradle/, app/build/ khỏi quá trình theo dõi của Git."
    ),
    QuizQuestion(
        id = 25,
        category = QuizCategory.GIT_CS,
        question = "Độ phức tạp thời gian của thuật toán tìm kiếm nhị phân (Binary Search) trên mảng đã sắp xếp là bao nhiêu?",
        options = listOf("O(n²)", "O(n)", "O(log n)", "O(2ⁿ)"),
        correctIndex = 2,
        explanation = "Binary Search chia đôi khoảng tìm kiếm sau mỗi bước nên đạt độ phức tạp rất tối ưu là O(log n)."
    ),
    QuizQuestion(
        id = 26,
        category = QuizCategory.GIT_CS,
        question = "Bộ nhớ nào sẽ bị xóa dữ liệu ngay khi tắt nguồn thiết bị?",
        options = listOf("RAM", "SSD", "Ổ cứng HDD", "Thẻ nhớ microSD"),
        correctIndex = 0,
        explanation = "RAM là bộ nhớ khả biến (volatile memory) dùng để lưu dữ liệu đang chạy tạm thời và sẽ mất dữ liệu khi ngừng cấp điện."
    ),
    QuizQuestion(
        id = 27,
        category = QuizCategory.GIT_CS,
        question = "Mã trạng thái HTTP 404 có ý nghĩa gì?",
        options = listOf(
            "Yêu cầu thành công",
            "Không tìm thấy tài nguyên (Not Found)",
            "Máy chủ quá tải tạm thời",
            "Chuyển hướng vĩnh viễn"
        ),
        correctIndex = 1,
        explanation = "HTTP 404 (Not Found) cho biết máy chủ hoạt động bình thường nhưng không tìm thấy đường dẫn được yêu cầu."
    ),
    QuizQuestion(
        id = 28,
        category = QuizCategory.GIT_CS,
        question = "Tính chất nào trong OOP cho phép lớp con tái sử dụng thuộc tính và phương thức của lớp cha?",
        options = listOf(
            "Đóng gói (Encapsulation)",
            "Kế thừa (Inheritance)",
            "Trừu tượng (Abstraction)",
            "Biên dịch (Compilation)"
        ),
        correctIndex = 1,
        explanation = "Kế thừa (Inheritance) giúp lớp con thừa hưởng đặc điểm của lớp cha, giảm lặp code và dễ mở rộng hệ thống."
    ),
    QuizQuestion(
        id = 29,
        category = QuizCategory.GIT_CS,
        question = "Cấu trúc dữ liệu Ngăn xếp (Stack) hoạt động theo nguyên tắc nào?",
        options = listOf(
            "FIFO (Vào trước ra trước)",
            "LIFO (Vào sau ra trước)",
            "Truy cập ngẫu nhiên theo khóa",
            "Sắp xếp tăng dần tự động"
        ),
        correctIndex = 1,
        explanation = "Stack hoạt động theo nguyên tắc Last-In First-Out (LIFO), giống như Back Stack quản lý các Activity trong Android."
    ),
    QuizQuestion(
        id = 30,
        category = QuizCategory.GIT_CS,
        question = "Hệ nhị phân (Binary) sử dụng những chữ số nào để biểu diễn dữ liệu trong máy tính?",
        options = listOf("0 và 1", "0 đến 7", "0 đến 9", "0 đến F"),
        correctIndex = 0,
        explanation = "Máy tính xử lý mọi thông tin ở mức phần cứng dựa trên hai trạng thái điện áp biểu diễn bằng 2 chữ số 0 và 1."
    )
)

private fun loadHistory(context: Context): List<PlayHistoryItem> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val raw = prefs.getString(KEY_HISTORY_JSON, "[]") ?: "[]"
    val list = mutableListOf<PlayHistoryItem>()
    try {
        val arr = JSONArray(raw)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                PlayHistoryItem(
                    timestamp = obj.optString("timestamp", ""),
                    category = obj.optString("category", ""),
                    score = obj.optInt("score", 0),
                    correctCount = obj.optInt("correctCount", 0),
                    totalQuestions = obj.optInt("totalQuestions", 0),
                    maxStreak = obj.optInt("maxStreak", 0)
                )
            )
        }
    } catch (_: Exception) {
    }
    return list
}

private fun saveHistoryItem(context: Context, item: PlayHistoryItem): List<PlayHistoryItem> {
    val updated = (listOf(item) + loadHistory(context)).take(20)
    val arr = JSONArray()
    updated.forEach {
        val obj = JSONObject()
        obj.put("timestamp", it.timestamp)
        obj.put("category", it.category)
        obj.put("score", it.score)
        obj.put("correctCount", it.correctCount)
        obj.put("totalQuestions", it.totalQuestions)
        obj.put("maxStreak", it.maxStreak)
        arr.put(obj)
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_HISTORY_JSON, arr.toString())
        .apply()
    return updated
}

private fun clearHistory(context: Context) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_HISTORY_JSON, "[]")
        .apply()
}

private fun playFeedbackTone(isSuccess: Boolean) {
    try {
        val tone = if (isSuccess) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK
        val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
        generator.startTone(tone, 140)
    } catch (_: Exception) {
    }
}

@Suppress("DEPRECATION")
private fun triggerHaptic(context: Context, durationMs: Long = 70L) {
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                vibrator.vibrate(durationMs)
            }
        }
    } catch (_: Exception) {
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ITQuizMasterApp()
        }
    }
}

@Composable
fun ITQuizMasterApp() {
    val context = LocalContext.current
    val sharedPrefs = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var isDarkMode by remember { mutableStateOf(sharedPrefs.getBoolean(KEY_DARK_MODE, false)) }
    var isSoundEnabled by remember { mutableStateOf(sharedPrefs.getBoolean(KEY_SOUND_ENABLED, true)) }
    var highScore by remember { mutableIntStateOf(sharedPrefs.getInt(KEY_HIGH_SCORE, 0)) }
    var historyList by remember { mutableStateOf(loadHistory(context)) }

    val palette = if (isDarkMode) DarkPalette else LightPalette
    val colorScheme = if (isDarkMode) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary
        )
    }

    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var selectedCategory by remember { mutableStateOf(QuizCategory.ALL) }

    var activeQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var currentStreak by remember { mutableIntStateOf(0) }
    var maxStreak by remember { mutableIntStateOf(0) }
    var selectedAnswerIndex by remember { mutableIntStateOf(-1) }
    var isAnswered by remember { mutableStateOf(false) }
    var isTimedOut by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(QUESTION_TIME_SECONDS) }
    var isNewRecord by remember { mutableStateOf(false) }
    var sessionKey by remember { mutableIntStateOf(0) }

    // Lifelines & Review state
    var usedFiftyFifty by remember { mutableStateOf(false) }
    var usedExtraTime by remember { mutableStateOf(false) }
    var hiddenOptionIndices by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var wrongAnswers by remember { mutableStateOf<List<WrongAnswerRecord>>(emptyList()) }

    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
        sharedPrefs.edit().putBoolean(KEY_DARK_MODE, isDarkMode).apply()
    }

    fun toggleSound() {
        isSoundEnabled = !isSoundEnabled
        sharedPrefs.edit().putBoolean(KEY_SOUND_ENABLED, isSoundEnabled).apply()
    }

    fun startQuiz(category: QuizCategory) {
        val filtered = when (category) {
            QuizCategory.ALL -> questionBank
            else -> questionBank.filter { it.category == category }
        }
        activeQuestions = filtered.shuffled()
        currentIndex = 0
        score = 0
        correctCount = 0
        currentStreak = 0
        maxStreak = 0
        selectedAnswerIndex = -1
        isAnswered = false
        isTimedOut = false
        timeLeft = QUESTION_TIME_SECONDS
        isNewRecord = false
        usedFiftyFifty = false
        usedExtraTime = false
        hiddenOptionIndices = emptySet()
        wrongAnswers = emptyList()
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
        val formatter = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        val record = PlayHistoryItem(
            timestamp = formatter.format(Date()),
            category = selectedCategory.displayName,
            score = score,
            correctCount = correctCount,
            totalQuestions = activeQuestions.size,
            maxStreak = maxStreak
        )
        historyList = saveHistoryItem(context, record)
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
            currentStreak = 0
            val q = activeQuestions.getOrNull(currentIndex)
            if (q != null) {
                wrongAnswers = wrongAnswers + WrongAnswerRecord(q, -1, isTimedOut = true)
            }
            if (isSoundEnabled) {
                playFeedbackTone(false)
                triggerHaptic(context, 120L)
            }
        }
    }

    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = palette.bg
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.bg)
                    .systemBarsPadding()
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                    },
                    label = "screenTransition"
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(
                            palette = palette,
                            isDarkMode = isDarkMode,
                            isSoundEnabled = isSoundEnabled,
                            selectedCategory = selectedCategory,
                            highScore = highScore,
                            historyCount = historyList.size,
                            totalQuestions = questionBank.size,
                            androidCount = questionBank.count { it.category == QuizCategory.ANDROID_KOTLIN },
                            composeCount = questionBank.count { it.category == QuizCategory.COMPOSE_GRADLE },
                            gitCsCount = questionBank.count { it.category == QuizCategory.GIT_CS },
                            onToggleDarkMode = { toggleDarkMode() },
                            onToggleSound = { toggleSound() },
                            onSelectCategory = { selectedCategory = it },
                            onStartClick = { startQuiz(selectedCategory) },
                            onHistoryClick = { currentScreen = AppScreen.HISTORY },
                            onAuthorClick = { currentScreen = AppScreen.AUTHOR }
                        )

                        AppScreen.QUIZ -> {
                            val question = activeQuestions.getOrNull(currentIndex)
                            if (question != null) {
                                QuizScreen(
                                    palette = palette,
                                    isDarkMode = isDarkMode,
                                    isSoundEnabled = isSoundEnabled,
                                    question = question,
                                    currentIndex = currentIndex,
                                    totalQuestions = activeQuestions.size,
                                    score = score,
                                    currentStreak = currentStreak,
                                    timeLeft = timeLeft,
                                    selectedAnswerIndex = selectedAnswerIndex,
                                    isAnswered = isAnswered,
                                    isTimedOut = isTimedOut,
                                    usedFiftyFifty = usedFiftyFifty,
                                    usedExtraTime = usedExtraTime,
                                    hiddenOptionIndices = hiddenOptionIndices,
                                    onToggleDarkMode = { toggleDarkMode() },
                                    onToggleSound = { toggleSound() },
                                    onUseFiftyFifty = {
                                        if (!usedFiftyFifty && !isAnswered) {
                                            usedFiftyFifty = true
                                            val wrongIndices = question.options.indices
                                                .filter { it != question.correctIndex }
                                                .shuffled()
                                                .take(2)
                                                .toSet()
                                            hiddenOptionIndices = wrongIndices
                                        }
                                    },
                                    onUseExtraTime = {
                                        if (!usedExtraTime && !isAnswered) {
                                            usedExtraTime = true
                                            timeLeft += 10
                                        }
                                    },
                                    onSelectAnswer = { optionIndex ->
                                        if (!isAnswered && optionIndex !in hiddenOptionIndices) {
                                            selectedAnswerIndex = optionIndex
                                            isAnswered = true
                                            isTimedOut = false
                                            if (optionIndex == question.correctIndex) {
                                                currentStreak++
                                                if (currentStreak > maxStreak) maxStreak = currentStreak
                                                val bonus = if (currentStreak >= 2) STREAK_BONUS else 0
                                                score += BASE_POINTS + bonus
                                                correctCount++
                                                if (isSoundEnabled) playFeedbackTone(true)
                                            } else {
                                                currentStreak = 0
                                                wrongAnswers = wrongAnswers + WrongAnswerRecord(
                                                    question = question,
                                                    chosenIndex = optionIndex,
                                                    isTimedOut = false
                                                )
                                                if (isSoundEnabled) {
                                                    playFeedbackTone(false)
                                                    triggerHaptic(context, 80L)
                                                }
                                            }
                                        }
                                    },
                                    onNextClick = {
                                        if (currentIndex < activeQuestions.lastIndex) {
                                            currentIndex++
                                            selectedAnswerIndex = -1
                                            isAnswered = false
                                            isTimedOut = false
                                            hiddenOptionIndices = emptySet()
                                            timeLeft = QUESTION_TIME_SECONDS
                                        } else {
                                            finishQuiz()
                                        }
                                    },
                                    onExitClick = { currentScreen = AppScreen.HOME }
                                )
                            }
                        }

                        AppScreen.RESULT -> ResultScreen(
                            palette = palette,
                            isDarkMode = isDarkMode,
                            isSoundEnabled = isSoundEnabled,
                            score = score,
                            correctCount = correctCount,
                            totalQuestions = activeQuestions.size,
                            highScore = highScore,
                            maxStreak = maxStreak,
                            isNewRecord = isNewRecord,
                            wrongCount = wrongAnswers.size,
                            categoryName = selectedCategory.displayName,
                            onToggleDarkMode = { toggleDarkMode() },
                            onToggleSound = { toggleSound() },
                            onReviewWrongClick = { currentScreen = AppScreen.REVIEW },
                            onReplayClick = { startQuiz(selectedCategory) },
                            onHomeClick = { currentScreen = AppScreen.HOME }
                        )

                        AppScreen.REVIEW -> ReviewMistakesScreen(
                            palette = palette,
                            isDarkMode = isDarkMode,
                            isSoundEnabled = isSoundEnabled,
                            wrongAnswers = wrongAnswers,
                            onToggleDarkMode = { toggleDarkMode() },
                            onToggleSound = { toggleSound() },
                            onBackClick = { currentScreen = AppScreen.RESULT }
                        )

                        AppScreen.HISTORY -> HistoryScreen(
                            palette = palette,
                            isDarkMode = isDarkMode,
                            isSoundEnabled = isSoundEnabled,
                            highScore = highScore,
                            historyList = historyList,
                            onToggleDarkMode = { toggleDarkMode() },
                            onToggleSound = { toggleSound() },
                            onClearHistory = {
                                clearHistory(context)
                                historyList = emptyList()
                            },
                            onBackClick = { currentScreen = AppScreen.HOME }
                        )

                        AppScreen.AUTHOR -> AuthorScreen(
                            palette = palette,
                            isDarkMode = isDarkMode,
                            isSoundEnabled = isSoundEnabled,
                            onToggleDarkMode = { toggleDarkMode() },
                            onToggleSound = { toggleSound() },
                            onBackClick = { currentScreen = AppScreen.HOME }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppHeaderBar(
    palette: AppPalette,
    title: String,
    isDarkMode: Boolean,
    isSoundEnabled: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleSound: () -> Unit,
    rightActionLabel: String? = null,
    onRightActionClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleSound,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(text = if (isSoundEnabled) "🔊" else "🔇", fontSize = 14.sp)
                }
                OutlinedButton(
                    onClick = onToggleDarkMode,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(text = if (isDarkMode) "☀️" else "🌙", fontSize = 14.sp)
                }
                if (rightActionLabel != null && onRightActionClick != null) {
                    OutlinedButton(
                        onClick = onRightActionClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, palette.border),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = rightActionLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    palette: AppPalette,
    isDarkMode: Boolean,
    isSoundEnabled: Boolean,
    selectedCategory: QuizCategory,
    highScore: Int,
    historyCount: Int,
    totalQuestions: Int,
    androidCount: Int,
    composeCount: Int,
    gitCsCount: Int,
    onToggleDarkMode: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectCategory: (QuizCategory) -> Unit,
    onStartClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onAuthorClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(
            palette = palette,
            title = "🧠 IT Quiz Master v2.0",
            isDarkMode = isDarkMode,
            isSoundEnabled = isSoundEnabled,
            onToggleDarkMode = onToggleDarkMode,
            onToggleSound = onToggleSound
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.primary),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "🧠 IT Quiz Master v2.0",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Thử thách kiến thức Lập trình, Compose & Android • Hỗ trợ Combo Streak & Quyền trợ giúp",
                        fontSize = 14.sp,
                        color = Color(0xFFDBEAFE),
                        lineHeight = 20.sp
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🏆 Kỷ lục cao nhất",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$highScore điểm",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.gold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(44.dp)
                            .background(palette.border)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Ngân hàng câu hỏi",
                            fontSize = 13.sp,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$totalQuestions câu",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    text = "Chọn chủ đề thử thách",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )

                CategoryButton(
                    palette = palette,
                    title = QuizCategory.ALL.displayName,
                    subtitle = "Tổng hợp toàn bộ Android, Compose, Gradle, Git & CS",
                    isSelected = selectedCategory == QuizCategory.ALL,
                    onClick = { onSelectCategory(QuizCategory.ALL) }
                )

                CategoryButton(
                    palette = palette,
                    title = QuizCategory.ANDROID_KOTLIN.displayName,
                    subtitle = "$androidCount câu về APK, Activity, Intent, ADB & Kotlin",
                    isSelected = selectedCategory == QuizCategory.ANDROID_KOTLIN,
                    onClick = { onSelectCategory(QuizCategory.ANDROID_KOTLIN) }
                )

                CategoryButton(
                    palette = palette,
                    title = QuizCategory.COMPOSE_GRADLE.displayName,
                    subtitle = "$composeCount câu về Declarative UI, State, Effect & Gradle",
                    isSelected = selectedCategory == QuizCategory.COMPOSE_GRADLE,
                    onClick = { onSelectCategory(QuizCategory.COMPOSE_GRADLE) }
                )

                CategoryButton(
                    palette = palette,
                    title = QuizCategory.GIT_CS.displayName,
                    subtitle = "$gitCsCount câu về Git, thuật toán, bộ nhớ, Stack & OOP",
                    isSelected = selectedCategory == QuizCategory.GIT_CS,
                    onClick = { onSelectCategory(QuizCategory.GIT_CS) }
                )
            }

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "🚀 Bắt đầu chơi ngay",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onHistoryClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surface,
                        contentColor = palette.textPrimary
                    )
                ) {
                    Text(
                        text = "📜 Lịch sử ($historyCount)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onAuthorClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surface,
                        contentColor = palette.textPrimary
                    )
                ) {
                    Text(
                        text = "👤 Tác giả",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Đúng +10đ • Chuỗi đúng liên tiếp thưởng +5đ/câu • 2 quyền trợ giúp 50:50 & +10s",
                fontSize = 12.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CategoryButton(
    palette: AppPalette,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) palette.primarySoft else palette.surface,
        animationSpec = tween(180),
        label = "catBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) palette.primary else palette.border,
        animationSpec = tween(180),
        label = "catBorder"
    )
    val titleColor = if (isSelected) palette.primaryDark else palette.textPrimary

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
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    lineHeight = 16.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSelected) "✅" else "○",
                fontSize = 16.sp,
                color = if (isSelected) palette.primary else palette.textSecondary
            )
        }
    }
}

@Composable
private fun QuizScreen(
    palette: AppPalette,
    isDarkMode: Boolean,
    isSoundEnabled: Boolean,
    question: QuizQuestion,
    currentIndex: Int,
    totalQuestions: Int,
    score: Int,
    currentStreak: Int,
    timeLeft: Int,
    selectedAnswerIndex: Int,
    isAnswered: Boolean,
    isTimedOut: Boolean,
    usedFiftyFifty: Boolean,
    usedExtraTime: Boolean,
    hiddenOptionIndices: Set<Int>,
    onToggleDarkMode: () -> Unit,
    onToggleSound: () -> Unit,
    onUseFiftyFifty: () -> Unit,
    onUseExtraTime: () -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onNextClick: () -> Unit,
    onExitClick: () -> Unit
) {
    val optionLabels = listOf("A", "B", "C", "D")
    val rawProgress = (timeLeft.toFloat() / QUESTION_TIME_SECONDS.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(300),
        label = "timerProgress"
    )
    val timerColor by animateColorAsState(
        targetValue = when {
            timeLeft <= 4 -> palette.error
            timeLeft <= 8 -> palette.warning
            else -> palette.primary
        },
        animationSpec = tween(250),
        label = "timerColor"
    )
    val isLastQuestion = currentIndex == totalQuestions - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(
            palette = palette,
            title = "🧠 Đố vui IT",
            isDarkMode = isDarkMode,
            isSoundEnabled = isSoundEnabled,
            onToggleDarkMode = onToggleDarkMode,
            onToggleSound = onToggleSound,
            rightActionLabel = "Thoát",
            onRightActionClick = onExitClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    color = palette.textPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentStreak >= 2) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.warningBg,
                            border = BorderStroke(1.dp, palette.warning)
                        ) {
                            Text(
                                text = "🔥 x$currentStreak",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.gold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "🏆 $score điểm",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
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
                            color = if (isTimedOut) palette.error else palette.textSecondary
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
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = timerColor,
                        trackColor = palette.trackBg
                    )
                }
            }

            // Lifelines bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onUseFiftyFifty,
                    enabled = !usedFiftyFifty && !isAnswered,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (usedFiftyFifty) palette.border else palette.primary
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (usedFiftyFifty) palette.bg else palette.primarySoft,
                        contentColor = if (usedFiftyFifty) palette.textSecondary else palette.primaryDark
                    )
                ) {
                    Text(
                        text = if (usedFiftyFifty) "🎯 Đã dùng 50:50" else "🎯 Trợ giúp 50:50",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onUseExtraTime,
                    enabled = !usedExtraTime && !isAnswered,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (usedExtraTime) palette.border else palette.warning
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (usedExtraTime) palette.bg else palette.warningBg,
                        contentColor = if (usedExtraTime) palette.textSecondary else palette.gold
                    )
                ) {
                    Text(
                        text = if (usedExtraTime) "⏱️ Đã dùng +10s" else "⏱️ Thêm +10 giây",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = question.category.displayName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = question.question,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        lineHeight = 25.sp
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                question.options.forEachIndexed { index, optionText ->
                    val isHiddenBy5050 = index in hiddenOptionIndices
                    val isCorrectOption = index == question.correctIndex
                    val isChosenOption = index == selectedAnswerIndex

                    val targetBg = when {
                        isHiddenBy5050 -> palette.bg
                        !isAnswered -> palette.surface
                        isCorrectOption -> palette.successBg
                        isChosenOption && !isCorrectOption -> palette.errorBg
                        else -> palette.surface
                    }
                    val animatedBg by animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = tween(200),
                        label = "optBg$index"
                    )
                    val contentColor = when {
                        isHiddenBy5050 -> palette.textSecondary.copy(alpha = 0.35f)
                        !isAnswered -> palette.textPrimary
                        isCorrectOption -> palette.success
                        isChosenOption && !isCorrectOption -> palette.error
                        else -> palette.textSecondary
                    }
                    val borderColor = when {
                        isHiddenBy5050 -> palette.border.copy(alpha = 0.4f)
                        !isAnswered -> palette.border
                        isCorrectOption -> palette.success
                        isChosenOption && !isCorrectOption -> palette.error
                        else -> palette.border
                    }
                    val statusEmoji = when {
                        isHiddenBy5050 -> "🚫"
                        !isAnswered -> ""
                        isCorrectOption -> "✅"
                        isChosenOption && !isCorrectOption -> "❌"
                        else -> ""
                    }

                    Button(
                        onClick = { onSelectAnswer(index) },
                        enabled = !isAnswered && !isHiddenBy5050,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isAnswered && (isCorrectOption || isChosenOption)) 2.dp else 1.dp,
                            color = borderColor
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = animatedBg,
                            contentColor = contentColor,
                            disabledContainerColor = animatedBg,
                            disabledContentColor = contentColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = if (!isAnswered && !isHiddenBy5050) 1.dp else 0.dp,
                            disabledElevation = 0.dp
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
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
                                                isHiddenBy5050 -> palette.trackBg
                                                !isAnswered -> palette.primarySoft
                                                isCorrectOption -> palette.success
                                                isChosenOption && !isCorrectOption -> palette.error
                                                else -> palette.trackBg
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
                                            palette.primaryDark
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (isHiddenBy5050) "Đã loại bỏ (50:50)" else optionText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = contentColor,
                                    lineHeight = 20.sp
                                )
                            }
                            if (statusEmoji.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = statusEmoji, fontSize = 17.sp)
                            }
                        }
                    }
                }
            }

            if (isAnswered) {
                val earnedBonus = if (selectedAnswerIndex == question.correctIndex && currentStreak >= 2) {
                    " (+$BASE_POINTS điểm + $STREAK_BONUS Combo 🔥)"
                } else if (selectedAnswerIndex == question.correctIndex) {
                    " (+$BASE_POINTS điểm)"
                } else ""

                val feedbackTitle = when {
                    isTimedOut -> "⏱️ Hết giờ! Đáp án đúng là ${optionLabels[question.correctIndex]}"
                    selectedAnswerIndex == question.correctIndex -> "✅ Chính xác!$earnedBonus"
                    else -> "❌ Chưa chính xác! Đáp án đúng là ${optionLabels[question.correctIndex]}"
                }
                val cardBg = when {
                    isTimedOut -> palette.warningBg
                    selectedAnswerIndex == question.correctIndex -> palette.successBg
                    else -> palette.errorBg
                }
                val cardBorder = when {
                    isTimedOut -> palette.warning
                    selectedAnswerIndex == question.correctIndex -> palette.success
                    else -> palette.error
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
                            .padding(14.dp)
                    ) {
                        Text(
                            text = feedbackTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "💡 Giải thích: ${question.explanation}",
                            fontSize = 13.sp,
                            color = palette.textPrimary,
                            lineHeight = 19.sp
                        )
                    }
                }

                Button(
                    onClick = onNextClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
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
    palette: AppPalette,
    isDarkMode: Boolean,
    isSoundEnabled: Boolean,
    score: Int,
    correctCount: Int,
    totalQuestions: Int,
    highScore: Int,
    maxStreak: Int,
    isNewRecord: Boolean,
    wrongCount: Int,
    categoryName: String,
    onToggleDarkMode: () -> Unit,
    onToggleSound: () -> Unit,
    onReviewWrongClick: () -> Unit,
    onReplayClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    val ratio = if (totalQuestions > 0) correctCount.toFloat() / totalQuestions.toFloat() else 0f

    val badgeTitle = when {
        ratio >= 0.8f -> "🏆 Bậc thầy Android"
        ratio >= 0.5f -> "💻 Lập trình viên cứng"
        else -> "🌱 Tân binh IT"
    }
    val encouragement = when {
        ratio >= 0.8f -> "Xuất sắc! Bạn nắm rất vững kiến thức lập trình & Android."
        ratio >= 0.5f -> "Làm tốt lắm! Ôn thêm một chút nữa là chạm mốc bậc thầy."
        else -> "Khởi đầu rất tốt! Hãy xem lại các câu sai để nâng cao điểm số nhé."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(
            palette = palette,
            title = "🏁 Kết quả lượt chơi",
            isDarkMode = isDarkMode,
            isSoundEnabled = isSoundEnabled,
            onToggleDarkMode = onToggleDarkMode,
            onToggleSound = onToggleSound
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isNewRecord) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.warningBg),
                    border = BorderStroke(1.5.dp, palette.warning)
                ) {
                    Text(
                        text = "🎉 KỶ LỤC MỚI!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.gold,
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
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = badgeTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Chủ đề: $categoryName",
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "$score",
                        fontSize = 52.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Tổng điểm (gồm thưởng Combo 🔥)",
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.border)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Câu đúng", fontSize = 12.sp, color = palette.textSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$correctCount / $totalQuestions",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.success
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Combo tối đa", fontSize = 12.sp, color = palette.textSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "🔥 $maxStreak",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.warning
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Kỷ lục", fontSize = 12.sp, color = palette.textSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$highScore đ",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.gold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = encouragement,
                        fontSize = 14.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            if (wrongCount > 0) {
                OutlinedButton(
                    onClick = onReviewWrongClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, palette.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.errorBg,
                        contentColor = palette.error
                    )
                ) {
                    Text(
                        text = "🔍 Xem lại $wrongCount câu làm sai & giải thích",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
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
                    containerColor = palette.primary,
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
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.border),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = palette.surface,
                    contentColor = palette.textPrimary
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
private fun ReviewMistakesScreen(
    palette: AppPalette,
    isDarkMode: Boolean,
    isSoundEnabled: Boolean,
    wrongAnswers: List<WrongAnswerRecord>,
    onToggleDarkMode: () -> Unit,
    onToggleSound: () -> Unit,
    onBackClick: () -> Unit
) {
    val optionLabels = listOf("A", "B", "C", "D")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(
            palette = palette,
            title = "🔍 Xem lại câu làm sai",
            isDarkMode = isDarkMode,
            isSoundEnabled = isSoundEnabled,
            onToggleDarkMode = onToggleDarkMode,
            onToggleSound = onToggleSound,
            rightActionLabel = "⬅ Quay lại",
            onRightActionClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            wrongAnswers.forEachIndexed { idx, item ->
                val q = item.question
                val chosenText = if (item.isTimedOut || item.chosenIndex < 0) {
                    "⏱️ Hết giờ (chưa chọn)"
                } else {
                    "${optionLabels[item.chosenIndex]}. ${q.options[item.chosenIndex]}"
                }
                val correctText = "${optionLabels[q.correctIndex]}. ${q.options[q.correctIndex]}"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Câu sai #${idx + 1} • ${q.category.displayName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary
                        )
                        Text(
                            text = q.question,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "❌ Bạn chọn: $chosenText",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.error
                        )
                        Text(
                            text = "✅ Đáp án đúng: $correctText",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.success
                        )
                        Text(
                            text = "💡 ${q.explanation}",
                            fontSize = 13.sp,
                            color = palette.textSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = Color.White
                )
            ) {
                Text(text = "⬅ Quay lại kết quả", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HistoryScreen(
    palette: AppPalette,
    isDarkMode: Boolean,
    isSoundEnabled: Boolean,
    highScore: Int,
    historyList: List<PlayHistoryItem>,
    onToggleDarkMode: () -> Unit,
    onToggleSound: () -> Unit,
    onClearHistory: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(
            palette = palette,
            title = "📜 Lịch sử lượt chơi",
            isDarkMode = isDarkMode,
            isSoundEnabled = isSoundEnabled,
            onToggleDarkMode = onToggleDarkMode,
            onToggleSound = onToggleSound,
            rightActionLabel = "⬅ Trang chủ",
            onRightActionClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.warningBg),
                border = BorderStroke(1.dp, palette.warning)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🏆 Kỷ lục mọi thời đại",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "$highScore điểm",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.gold
                    )
                }
            }

            if (historyList.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text(
                        text = "Chưa có lượt chơi nào được lưu.\nHãy chơi một ván để ghi nhận thành tích nhé!",
                        fontSize = 14.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            } else {
                historyList.forEachIndexed { idx, item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${idx + 1} • ${item.category}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${item.timestamp}  |  Đúng ${item.correctCount}/${item.totalQuestions}  |  🔥 ${item.maxStreak}",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                            Text(
                                text = "${item.score} đ",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.primary
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onClearHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.errorBg,
                        contentColor = palette.error
                    )
                ) {
                    Text(text = "🗑️ Xóa toàn bộ lịch sử", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = Color.White
                )
            ) {
                Text(text = "⬅ Quay lại trang chủ", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AuthorScreen(
    palette: AppPalette,
    isDarkMode: Boolean,
    isSoundEnabled: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleSound: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeaderBar(
            palette = palette,
            title = "👤 Thông tin tác giả",
            isDarkMode = isDarkMode,
            isSoundEnabled = isSoundEnabled,
            onToggleDarkMode = onToggleDarkMode,
            onToggleSound = onToggleSound
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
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
                                .background(palette.primarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "👤", fontSize = 34.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Hoàng Đình Hiếu",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "IT Quiz Master v2.0 - Đố Vui Lập Trình & Android",
                            fontSize = 13.sp,
                            color = palette.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.border)
                    )

                    AuthorInfoRow(palette, "Họ và tên", "Hoàng Đình Hiếu")
                    AuthorInfoRow(palette, "Mã sinh viên", "K235480106025")
                    AuthorInfoRow(palette, "Lớp", "K59KTP.K01")
                    AuthorInfoRow(palette, "Môn học", "Phát triển ứng dụng trên thiết bị di động (TEE0419)")
                    AuthorInfoRow(
                        palette,
                        "Quy trình thực hiện",
                        "Vibe Coding: Google AI Studio -> GitHub -> Android Studio (Build APK v2.0 & Emulator/Device)"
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
                    containerColor = palette.primary,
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
    palette: AppPalette,
    label: String,
    value: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
            lineHeight = 22.sp
        )
    }
}
