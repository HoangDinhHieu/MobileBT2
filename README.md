# 🧠 IT Quiz Master - Đố Vui Lập Trình & Android

Ứng dụng Android trắc nghiệm kiến thức **Lập trình, Android (Kotlin / Jetpack Compose) và Git / Khoa học máy tính**, được xây dựng hoàn toàn bằng **Kotlin** và **Jetpack Compose (Material 3)**, lưu kỷ lục điểm cao nhất offline bằng `SharedPreferences` và đóng gói chuẩn Gradle để biên dịch trực tiếp thành file `.APK` trên Android Studio.

---

## 👨‍💻 Thông tin tác giả

| Thông tin | Chi tiết |
| :--- | :--- |
| **Họ và tên** | Hoàng Đình Hiếu |
| **Mã sinh viên** | `K235480106025` |
| **Lớp** | `K59KTP.K01` |
| **Môn học** | Phát triển ứng dụng trên thiết bị di động |
| **Package** | `com.hieuhd.itquizmaster` |
| **Quy trình thực hiện** | Google AI Studio (Prompting) → GitHub → Android Studio (Build APK & Emulator) |

---

## ✨ Các tính năng chính

Ứng dụng gồm **4 màn hình** điều hướng mượt mà bằng State ngay trong Jetpack Compose:

1. **Trang chủ (`HOME`)**
   - Hiển thị tiêu đề nổi bật **IT Quiz Master** cùng phụ đề *"Thử thách kiến thức Lập trình & Android"*.
   - Thẻ thống kê **Kỷ lục cao nhất (High Score)** lưu offline trên thiết bị bằng `SharedPreferences` và tổng số câu hỏi hiện có.
   - Bộ nút chọn chủ đề linh hoạt:
     - **Tất cả (15 câu)**
     - **Android & Kotlin** (8 câu)
     - **Git & Khoa học máy tính** (7 câu)
   - Nút **Bắt đầu chơi ngay** và **Thông tin tác giả**.

2. **Chơi đố vui (`QUIZ`)**
   - Ngân hàng **15 câu hỏi trắc nghiệm tiếng Việt** có 4 đáp án `A, B, C, D`, chỉ số đáp án đúng và giải thích ngắn gọn dễ hiểu.
   - Xáo trộn thứ tự câu hỏi mỗi lần bắt đầu lượt chơi mới (`shuffled()`).
   - Đồng hồ đếm ngược **15 giây mỗi câu** bằng `LaunchedEffect` + `kotlinx.coroutines.delay`, kèm thanh `LinearProgressIndicator` tự động đổi màu (Xanh → Vàng cam → Đỏ) khi sắp hết giờ.
   - Hết 15 giây tự động khóa câu hỏi, hiển thị đáp án đúng và giải thích.
   - Phản hồi trực quan ngay khi chọn đáp án: **Xanh lá (✅)** nếu đúng (+10 điểm), **Đỏ (❌)** nếu sai (đồng thời tô xanh đáp án đúng).
   - Khung **💡 Giải thích** rõ ràng và nút **Câu tiếp theo ➔** / **Xem kết quả 🏁**, kèm nút **Thoát** về Trang chủ.

3. **Tổng kết (`RESULT`)**
   - Hiển thị tổng điểm đạt được, số câu trả lời đúng và chủ đề vừa chơi.
   - Tự động cập nhật kỷ lục vào `SharedPreferences` và hiển thị thông báo **🎉 KỶ LỤC MỚI!** khi phá kỷ lục.
   - Xếp hạng danh hiệu theo tỉ lệ trả lời đúng:
     - Từ 80% trở lên: **🏆 Bậc thầy Android**
     - Từ 50% đến dưới 80%: **💻 Lập trình viên cứng**
     - Dưới 50%: **🌱 Tân binh IT**
   - Hai nút **Chơi lại** và **Về màn hình chính**.

4. **Thông tin tác giả (`AUTHOR`)**
   - Thẻ thông tin sinh viên, môn học và quy trình phát triển dự án rõ ràng, kèm nút quay lại Trang chủ.

---

## 🛠️ Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin
- **Giao diện:** Jetpack Compose & Material 3 (chỉ dùng các API ổn định, không phụ thuộc thư viện icon nặng ngoài hay API thử nghiệm)
- **Bất đồng bộ / Bộ đếm thời gian:** Kotlin Coroutines (`LaunchedEffect`, `delay`)
- **Quản lý trạng thái:** Compose State (`remember`, `mutableStateOf`, `mutableIntStateOf`)
- **Lưu trữ cục bộ (Offline):** Android `SharedPreferences` (`Context.MODE_PRIVATE`)
- **Công cụ phát triển & biên dịch:** Android Studio, Gradle, Android Emulator (AVD)

---

## 🔄 Quy trình phát triển dự án

```text
Google AI Studio (Prompting & Sinh mã nguồn)
        │
        ▼
     GitHub (Lưu trữ, quản lý phiên bản & tài liệu README.md)
        │
        ▼
Android Studio (Pull mã nguồn → Sync Gradle → Build APK & Chạy Emulator)
```

1. **Google AI Studio (Prompting):** Thiết kế kiến trúc, xây dựng prompt chi tiết ràng buộc kỹ thuật Compose ổn định và tạo trọn bộ `MainActivity.kt` cùng `README.md`.
2. **Push lên GitHub:** Đóng gói cấu trúc Gradle chuẩn Android Studio và đẩy lên repository `HoangDinhHieu/MobileBT2`.
3. **Pull về Android Studio:** Clone/Pull dự án từ GitHub trực tiếp vào Android Studio, đồng bộ Gradle, biên dịch ra file `.apk` và chạy kiểm thử trên máy ảo Android Emulator.

---

## 📂 Cấu trúc dự án

```text
MobileBT2/
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── image/
│   └── 01-google-ai-studio-prompt-code.jpg
└── app/
    ├── build.gradle.kts
    └── src/
        └── main/
            ├── AndroidManifest.xml
            ├── res/
            │   └── values/
            │       ├── strings.xml
            │       └── themes.xml
            └── java/
                └── com/
                    └── hieuhd/
                        └── itquizmaster/
                            └── MainActivity.kt
```

---

## 🚀 Hướng dẫn kéo từ GitHub, biên dịch APK và chạy mô phỏng trên Android Studio

### Bước 1: Kéo mã nguồn từ GitHub về Android Studio
1. Mở **Android Studio** → chọn **Get from VCS** *(hoặc `File` → `New` → `Project from Version Control...`)*.
2. Dán đường dẫn repository:
   ```text
   https://github.com/HoangDinhHieu/MobileBT2.git
   ```
3. Nhấn **Clone** → đợi Android Studio đồng bộ thư viện (**Gradle Sync**) tự động hoàn tất.

### Bước 2: Chạy mô phỏng trực tiếp trên Máy ảo (Android Emulator)
1. Trong Android Studio, mở **Device Manager** và chọn/tạo một máy ảo Android (ví dụ: Pixel API 34–36).
2. Nhấn nút **Run ▶** (hoặc phím tắt `Shift + F10`).
3. Ứng dụng **IT Quiz Master** sẽ tự động cài đặt và khởi chạy trên máy ảo.

### Bước 3: Biên dịch ra file APK cài đặt
1. Trên thanh menu Android Studio, chọn **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)** *(hoặc **Generate App Bundles or APKs** → **Generate APKs**)*.
2. Khi biên dịch hoàn tất, nhấn **locate** trên thông báo góc phải dưới màn hình.
3. File APK nằm tại đường dẫn:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```
4. Kéo thả trực tiếp file `app-debug.apk` vào máy ảo Android Emulator (hoặc LDPlayer / điện thoại Android thật) để cài đặt và trải nghiệm.
