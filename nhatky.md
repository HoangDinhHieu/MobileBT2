# 📓 Nhật Ký Thực Hiện – Bài Tập Số 2: Vibe Coding Ứng Dụng Android Với AI Studio

- **Sinh viên thực hiện:** Hoàng Đình Hiếu
- **Mã sinh viên:** `K235480106025`
- **Lớp:** `K59KTP.K01`
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) – Mã `TEE0419`
- **Tên sản phẩm:** **IT Quiz Master – Đố Vui Lập Trình & Android**
- **Repository GitHub:** [https://github.com/HoangDinhHieu/MobileBT2](https://github.com/HoangDinhHieu/MobileBT2)

---

## 1. Ý tưởng ban đầu và các yêu cầu đặt ra

### 1.1. Ý tưởng ban đầu
Tôi muốn xây dựng một ứng dụng **Game đố vui kiến thức Lập trình & Android (`IT Quiz Master`)** bằng ngôn ngữ **Kotlin** và **Jetpack Compose (Material 3)**. Thay vì tạo một ứng dụng tính toán tĩnh đơn thuần, tôi chọn thể loại trắc nghiệm có tính tương tác cao, người dùng có thể bấm chơi thử ngay trên máy ảo và điện thoại thật để kiểm tra kiến thức về Android, Kotlin, Git/GitHub và Khoa học máy tính.

### 1.2. Các yêu cầu chức năng & kỹ thuật đặt ra
- **Giao diện 4 màn hình rõ ràng:**
  1. `HOME` (Trang chủ): Hiển thị tiêu đề, kỷ lục điểm cao nhất (`High Score`), chọn 3 chủ đề (*Tất cả 15 câu*, *Android & Kotlin*, *Git & Khoa học máy tính*), nút *Bắt đầu chơi ngay* và *Thông tin tác giả*.
  2. `QUIZ` (Chơi đố vui): Ngân hàng 15 câu hỏi trắc nghiệm tiếng Việt (4 đáp án A, B, C, D), đồng hồ đếm ngược 15 giây/câu kèm thanh tiến độ đổi màu, phản hồi Đúng (Xanh lá, +10 điểm) / Sai (Đỏ, tô xanh đáp án đúng) và khung giải thích chi tiết.
  3. `RESULT` (Tổng kết): Hiển thị tổng điểm, số câu đúng, thông báo *🎉 KỶ LỤC MỚI!* khi phá kỷ lục và xếp hạng danh hiệu (*Bậc thầy Android*, *Lập trình viên cứng*, *Tân binh IT*).
  4. `AUTHOR` (Thông tin tác giả): Hiển thị đầy đủ Họ tên, MSSV, Lớp, Môn học và Quy trình thực hiện.
- **Kỹ thuật để biên dịch ổn định trên Android Studio:**
  - Gói gọn mã nguồn vào một tệp `MainActivity.kt` thuộc package `com.hieuhd.itquizmaster`.
  - Lưu kỷ lục offline bằng `SharedPreferences`.
  - Chỉ dùng các thành phần ổn định của Jetpack Compose Material 3 (không dùng `material-icons-extended` hay API thử nghiệm `@OptIn(ExperimentalMaterial3Api::class)` để tránh xung đột thư viện Gradle).

---

## 2. Quá trình trao đổi với AI & Prompt cuối cùng dùng trong Google AI Studio

### 2.1. Quá trình trao đổi, tinh chỉnh prompt với AI
1. **Lựa chọn ý tưởng & công nghệ:** Trao đổi với trợ lý AI để chọn giữa 5 ý tưởng (Quản lý chi tiêu, Tính GPA, Pomodoro, IT Quiz Master, AI Study Buddy) và chốt phương án **IT Quiz Master** viết bằng **Kotlin + Jetpack Compose**.
2. **Tinh chỉnh ràng buộc kỹ thuật:** Để khi kéo code từ GitHub về Android Studio có thể nhấn `Build APK` thành công ngay lần đầu, tôi bổ sung vào prompt các ràng buộc cụ thể:
   - Quy định rõ tên package (`com.hieuhd.itquizmaster`).
   - Chỉ sử dụng các Composable cơ bản ổn định, thay icon vector phụ thuộc thư viện ngoài bằng Emoji trực quan.
   - Yêu cầu sinh đầy đủ 100% câu lệnh `import` và xuất ra 2 khối riêng biệt (`MainActivity.kt` và `README.md` có đầy đủ thông tin tác giả).

### 2.2. Prompt cuối cùng đưa vào Google AI Studio

```text
Hãy đóng vai một kỹ sư lập trình Android Senior. Hãy giúp tôi xây dựng ứng dụng Android hoàn chỉnh mang tên "IT Quiz Master - Đố Vui Lập Trình & Android" viết bằng ngôn ngữ Kotlin và Jetpack Compose (Material 3), kèm theo file tài liệu README.md chi tiết bằng tiếng Việt để đẩy lên GitHub và kéo về biên dịch ra file APK trên Android Studio.

YÊU CẦU KỸ THUẬT BẮT BUỘC ĐỂ BIÊN DỊCH APK THÀNH CÔNG 100% NGAY LẦN ĐẦU:
1. Gói toàn bộ mã nguồn giao diện, dữ liệu câu hỏi và logic vào DUY NHẤT 1 file `MainActivity.kt` thuộc package `com.hieuhd.itquizmaster`.
2. CHỈ sử dụng các thành phần cơ bản ổn định của Jetpack Compose Material 3 (`Surface`, `Card`, `CardDefaults`, `Column`, `Row`, `Box`, `Spacer`, `Text`, `Button`, `OutlinedButton`, `ButtonDefaults`, `LinearProgressIndicator`, `remember`, `mutableStateOf`, `mutableIntStateOf`, `LaunchedEffect` với `kotlinx.coroutines.delay`) và `SharedPreferences` của `Context` để lưu kỷ lục điểm cao nhất (High Score) offline.
3. TUYỆT ĐỐI KHÔNG dùng thư viện `material-icons-extended`, KHÔNG dùng các API thử nghiệm cần `@OptIn(ExperimentalMaterial3Api::class)` như `TopAppBar` (hãy tự thiết kế thanh tiêu đề đẹp bằng `Surface` / `Row` kết hợp biểu tượng Emoji trực quan như 🧠, 🏆, ⏱️, ✅, ❌, 👤) để đảm bảo không xảy ra bất kỳ lỗi thiếu thư viện hay xung đột phiên bản Compose BOM nào khi biên dịch trên Android Studio.
4. Viết đầy đủ tất cả các dòng `import` ở đầu file `MainActivity.kt`, không viết tắt `...` hay bỏ lửng bất kỳ đoạn code nào.

YÊU CẦU CHỨC NĂNG ỨNG DỤNG (GỒM 4 MÀN HÌNH ĐIỀU HƯỚNG MƯỢT MÀ BẰNG STATE):
1. Màn hình Trang chủ (HOME):
   - Tiêu đề nổi bật "🧠 IT Quiz Master", phụ đề "Thử thách kiến thức Lập trình & Android".
   - Thẻ hiển thị "🏆 Kỷ lục cao nhất (High Score)" lưu trên thiết bị và tổng số câu hỏi hiện có.
   - Bộ nút chọn chủ đề: "Tất cả (15 câu)", "Android & Kotlin", "Git & Khoa học máy tính".
   - Nút chính "🚀 Bắt đầu chơi ngay" và nút phụ "👤 Thông tin tác giả".
2. Màn hình Chơi Đố Vui (QUIZ):
   - Tích hợp sẵn ngân hàng 15 câu hỏi trắc nghiệm tiếng Việt hay, chính xác về Lập trình Android (APK, Activity, Jetpack Compose, Gradle), Git/GitHub và Kiến thức lập trình cơ bản (mỗi câu có 4 đáp án A, B, C, D, chỉ số đáp án đúng và 1 câu giải thích ngắn gọn dễ hiểu).
   - Hiển thị tiến độ câu hỏi (ví dụ "Câu 3 / 10"), điểm số hiện tại (+10 điểm mỗi câu đúng) và đồng hồ đếm ngược 15 giây mỗi câu bằng `LaunchedEffect` kèm thanh `LinearProgressIndicator` đổi màu khi sắp hết giờ (hết 15 giây tự động khóa câu hỏi và hiện đáp án đúng).
   - Khi người dùng bấm chọn 1 đáp án: đổi màu nút sang Xanh lá nếu Đúng, Đỏ nếu Sai (đồng thời tô xanh đáp án đúng), hiển thị khung "💡 Giải thích:" ở bên dưới và nút "Câu tiếp theo ➔" (hoặc "Xem kết quả 🏁" ở câu cuối). Có nút nhỏ "Thoát" về Trang chủ.
3. Màn hình Tổng kết (RESULT):
   - Hiển thị tổng điểm đạt được, số câu trả lời đúng, thông báo nếu phá kỷ lục mới ("🎉 KỶ LỤC MỚI!") và danh hiệu đạt được (ví dụ: "🏆 Bậc thầy Android", "💻 Lập trình viên cứng", "🌱 Tân binh IT").
   - Hai nút: "🔄 Chơi lại" và "🏠 Về màn hình chính".
4. Màn hình Thông tin tác giả (AUTHOR):
   - Hiển thị thẻ thông tin trang trọng, rõ ràng gồm đúng các thông tin sau:
     + Họ và tên: Hoàng Đình Hiếu
     + Mã sinh viên: K235480106025
     + Lớp: K59KTP.K01
     + Môn học: Phát triển ứng dụng trên thiết bị di động
     + Quy trình thực hiện: Google AI Studio (Prompting) -> GitHub -> Android Studio (Build APK & Emulator)
   - Nút "⬅ Quay lại trang chủ".

ĐẦU RA CẦN TRẢ VỀ (TRÌNH BÀY THÀNH 2 KHỐI CODE RIÊNG BIỆT, ĐẦY ĐỦ 100%):
- Khối 1: Toàn bộ nội dung file `MainActivity.kt`.
- Khối 2: Toàn bộ nội dung file `README.md` trình bày chuyên nghiệp bằng Markdown tiếng Việt, gồm: Giới thiệu dự án IT Quiz Master, Thông tin tác giả (Hoàng Đình Hiếu - Mã SV: K235480106025 - Lớp: K59KTP.K01 - Môn học: Phát triển ứng dụng trên thiết bị di động), Các tính năng chính, Công nghệ sử dụng (Kotlin, Jetpack Compose, Material 3), Quy trình phát triển từ Google AI Studio -> Push GitHub -> Pull về Android Studio biên dịch APK & chạy mô phỏng máy ảo, cùng Hướng dẫn cài đặt và chạy dự án.
```

---

## 3. Các bước sinh code, Push GitHub, Pull về & Biên dịch trong Android Studio

### Bước 1. Sinh mã nguồn bằng Google AI Studio
Dán prompt đã tinh chỉnh vào Google AI Studio (`aistudio.google.com`). Công cụ sinh đầy đủ mã nguồn `MainActivity.kt` (hơn 1300 dòng, đầy đủ 15 câu hỏi và 4 màn hình Jetpack Compose) cùng nội dung `README.md`.

<img src="image/01-google-ai-studio-prompt-code.jpg" width="600" alt="Google AI Studio sinh code">

### Bước 2. Đóng gói cấu trúc Gradle & Push lên GitHub
Tổ chức cấu trúc project chuẩn Android Studio (`build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `AndroidManifest.xml`, `MainActivity.kt`, `README.md`) và đẩy toàn bộ lên repository công khai `https://github.com/HoangDinhHieu/MobileBT2.git` bằng các lệnh Git:

```bash
git init
git branch -M main
git remote add origin "https://github.com/HoangDinhHieu/MobileBT2.git"
git add .
git commit -m "Khoi tao du an IT Quiz Master tu Google AI Studio"
git push -u origin main
```

### Bước 3. Pull (Clone) mã nguồn từ GitHub về Android Studio
Mở Android Studio → chọn **Clone Repository** → dán URL `https://github.com/HoangDinhHieu/MobileBT2.git` và lưu vào thư mục không dấu `E:\AndroidProjects\MobileBT2`. Android Studio tiến hành tải về và đồng bộ Gradle tự động.

<img src="image/02-android-studio-clone-github.jpg" width="600" alt="Clone repository từ GitHub về Android Studio">

### Bước 4. Biên dịch ứng dụng ra file `.APK` trong Android Studio
Sau khi Gradle Sync hoàn tất không có lỗi, chọn **Build → Generate App Bundles or APKs → Generate APKs**. Kết quả biên dịch thành công (`Build completed successfully for 1 module`), xuất ra tệp `app-debug.apk` (được lưu kèm tại `apk/ITQuizMaster.apk`).

<img src="image/03-android-studio-build-apk-thanh-cong.jpg" width="600" alt="Biên dịch APK thành công trong Android Studio">

---

## 4. Chạy thử ứng dụng trên Máy ảo và Điện thoại Android thật

### 4.1. Chạy mô phỏng trên Máy ảo Android Emulator (`Medium Phone API 37.2`)
Nhấn nút **Run ▶** trong Android Studio để cài đặt và chạy trực tiếp ứng dụng trên máy ảo `Medium Phone`. Các màn hình hoạt động đúng như thiết kế:

- **Màn hình Trang chủ (`HOME`) và Thông tin tác giả (`AUTHOR`):**

<img src="image/04-may-ao-trang-chu.jpg" width="600" alt="Máy ảo - Màn hình Trang chủ">

<img src="image/05-may-ao-thong-tin-tac-gia.jpg" width="600" alt="Máy ảo - Màn hình Thông tin tác giả">

- **Màn hình Chơi đố vui (`QUIZ`) kiểm thử cả 2 trạng thái Đúng/Sai và Màn hình Tổng kết (`RESULT`):**

<img src="image/06-may-ao-tra-loi-sai-va-giai-thich.jpg" width="600" alt="Máy ảo - Chọn đáp án sai và hiện giải thích">

<img src="image/07-may-ao-tra-loi-dung-cong-diem.jpg" width="600" alt="Máy ảo - Chọn đáp án đúng cộng 10 điểm">

<img src="image/08-may-ao-ket-qua-ky-luc-moi.jpg" width="600" alt="Máy ảo - Màn hình kết quả và kỷ lục mới">

### 4.2. Cài đặt và chạy thực tế trên Điện thoại Android thật
Chuyển tệp `ITQuizMaster.apk` sang điện thoại Android thật, cấp quyền cài đặt và chạy thử nghiệm trọn vẹn một lượt chơi chủ đề *Git & Khoa học máy tính* (đạt 50/70 điểm, danh hiệu *💻 Lập trình viên cứng*):

<img src="image/09-dien-thoai-that-trang-chu.jpg" width="320" alt="Điện thoại thật - Trang chủ">
<img src="image/10-dien-thoai-that-thong-tin-tac-gia.jpg" width="320" alt="Điện thoại thật - Thông tin tác giả">
<img src="image/11-dien-thoai-that-tra-loi-cau-hoi.jpg" width="320" alt="Điện thoại thật - Trả lời câu hỏi">
<img src="image/12-dien-thoai-that-ket-qua-ky-luc.jpg" width="320" alt="Điện thoại thật - Kết quả kỷ lục">

---

## 5. Nâng cấp sản phẩm lên Phiên bản v2.0 (Hoàn thiện trải nghiệm & Điểm nhấn kỹ thuật)

Sau khi phiên bản v1.0 đã chạy ổn định trên cả máy ảo và điện thoại thật, tôi tiếp tục thực hiện vòng lặp *Vibe coding* để nâng cấp **IT Quiz Master** lên **v2.0 (`versionCode = 2`)** nhằm tăng tính chuyên nghiệp, độ kịch tính của trò chơi và chiều sâu kỹ thuật Android:

1. **Mở rộng ngân hàng câu hỏi & Cơ chế Game:**
   - Tăng từ 15 lên **30 câu hỏi** chia đều 3 chuyên đề (*Android & Kotlin*, *Jetpack Compose & Gradle*, *Git & Khoa học máy tính*).
   - Bổ sung **Chuỗi thắng liên tiếp (🔥 Streak Combo +5đ)** và **2 Quyền trợ giúp** mỗi ván (*🎯 50:50* và *⏱️ +10 giây*).
2. **Nâng cấp UI/UX & Hiệu ứng chuyển động:**
   - Thêm chế độ **Sáng / Tối (☀️ / 🌙 Dark Mode)** lưu trạng thái tự động.
   - Tích hợp `AnimatedContent`, `animateColorAsState`, `animateFloatAsState` giúp chuyển màn hình, đổi màu đáp án và thanh thời gian trôi mượt mà; đồng thời cập nhật `LinearProgressIndicator(progress = { ... })` chuẩn API Material 3 mới nhất (không còn cảnh báo deprecated).
3. **Phản hồi Âm thanh & Rung + Lưu Lịch sử & Ôn tập:**
   - Tích hợp `ToneGenerator` và `Vibrator`/`VibrationEffect` (kèm quyền `VIBRATE` trong `AndroidManifest.xml`) có nút bật/tắt 🔊/🔇.
   - Bổ sung màn hình **Lịch sử lượt chơi (`HISTORY`)** lưu tối đa 20 ván gần nhất bằng `JSONArray` trong `SharedPreferences`, và màn hình **Xem lại câu làm sai (`REVIEW`)** ngay sau khi kết thúc ván.
4. **Kiểm chứng biên dịch v2.0:** Chạy `./gradlew.bat assembleDebug` thành công **100% (0 lỗi, 0 cảnh báo Kotlin)** và đóng gói lại tệp `apk/ITQuizMaster.apk`.

<img src="image/13-v2-dark-mode-trang-chu.jpg" width="600" alt="IT Quiz Master v2.0 - Trang chủ Dark Mode">

<img src="image/14-v2-dark-mode-tro-giup-50-50.jpg" width="600" alt="IT Quiz Master v2.0 - Quyền trợ giúp 50:50 trên Dark Mode">

---

## 6. Tổng kết
- **Kết quả đạt được:** Hoàn thiện quy trình *Vibe coding* từ Ý tưởng → Tinh chỉnh Prompt → Google AI Studio sinh code → GitHub quản lý mã nguồn → Android Studio biên dịch thành công tệp `.APK` và chạy ổn định trên cả Máy ảo lẫn Điện thoại Android thật.
- **Lưu ý gặp phải & Cách xử lý:** Khi clone dự án trên Windows cần chọn thư mục đường dẫn không có dấu tiếng Việt (ví dụ `E:\AndroidProjects\MobileBT2`) để `gradlew.bat` và trình biên dịch Gradle hoạt động trơn tru không báo lỗi đường dẫn.
