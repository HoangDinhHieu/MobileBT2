# 🧠 IT Quiz Master - Đố Vui Lập Trình & Android

Ứng dụng Android trắc nghiệm kiến thức **Lập trình, Android (Kotlin / Jetpack Compose) và Git / Khoa học máy tính**, được xây dựng hoàn toàn bằng **Kotlin** và **Jetpack Compose (Material 3)**, lưu kỷ lục điểm cao nhất offline bằng `SharedPreferences` và đóng gói chuẩn Gradle để biên dịch trực tiếp thành file `.APK` trên Android Studio.

📥 **Tải file cài đặt trực tiếp:** [apk/ITQuizMaster.apk](./apk/ITQuizMaster.apk) *(~9.5 MB – Cài đặt trực tiếp trên Android 7.0 trở lên)*  
📓 **Nhật ký thực hiện chi tiết:** [nhatky.md](./nhatky.md) *(Ghi lại đầy đủ quá trình từ ý tưởng, prompt đến chạy thử trên máy thật)*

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

## ✨ Các tính năng chính (Phiên bản v2.0)

Ứng dụng gồm **6 màn hình** điều hướng mượt mà bằng `AnimatedContent` ngay trong Jetpack Compose:

1. **Trang chủ (`HOME`)**
   - Hiển thị tiêu đề nổi bật **IT Quiz Master v2.0**, nút chuyển đổi nhanh **🌙 Sáng / Tối (Dark Mode)** và **🔊 Bật / Tắt âm thanh** ngay trên thanh tiêu đề.
   - Thẻ thống kê **Kỷ lục cao nhất (High Score)** lưu offline trên thiết bị bằng `SharedPreferences` và tổng số **30 câu hỏi**.
   - Bộ nút chọn 4 chế độ chủ đề:
     - **Tất cả (30 câu)**
     - **Android & Kotlin** (10 câu)
     - **Jetpack Compose & Gradle** (10 câu)
     - **Git & Khoa học máy tính** (10 câu)
   - Nút **Bắt đầu chơi ngay**, **📜 Lịch sử lượt chơi** và **👤 Tác giả**.

2. **Chơi đố vui (`QUIZ`)**
   - Ngân hàng **30 câu hỏi trắc nghiệm tiếng Việt** có 4 đáp án `A, B, C, D` và giải thích chi tiết.
   - **Chuỗi thắng liên tiếp (🔥 Streak Combo):** Trả lời đúng từ câu thứ 2 liên tiếp trở đi được cộng thêm `+5` điểm thưởng combo mỗi câu.
   - **2 Quyền trợ giúp (Lifelines)** mỗi lượt chơi: **🎯 50:50** (ẩn 2 đáp án sai) và **⏱️ Thêm +10 giây**.
   - Đồng hồ đếm ngược **15 giây mỗi câu** bằng `LaunchedEffect` + `animateFloatAsState`, thanh tiến độ đổi màu mượt (`animateColorAsState`).
   - Phản hồi trực quan Xanh lá (✅) / Đỏ (❌), âm thanh (`ToneGenerator`) & rung nhẹ (`Vibrator` / `VibrationEffect`), kèm khung **💡 Giải thích** rõ ràng.

3. **Tổng kết (`RESULT`) & Xem lại câu làm sai (`REVIEW`)**
   - Hiển thị tổng điểm, số câu đúng, **Combo tối đa (🔥)**, thông báo **🎉 KỶ LỤC MỚI!** và xếp hạng danh hiệu (*🏆 Bậc thầy Android*, *💻 Lập trình viên cứng*, *🌱 Tân binh IT*).
   - Tự động lưu kết quả vào **Lịch sử chơi** offline (`JSONArray` trong `SharedPreferences`).
   - Nút **🔍 Xem lại các câu làm sai & giải thích** giúp người chơi ôn lại ngay những câu chưa trả lời đúng.

4. **Lịch sử lượt chơi (`HISTORY`) & Thông tin tác giả (`AUTHOR`)**
   - Thống kê tối đa 20 lượt chơi gần nhất (thời gian, chủ đề, số câu đúng, chuỗi combo, điểm số) và nút xóa lịch sử.
   - Thẻ thông tin sinh viên, môn học (`TEE0419`) và quy trình thực hiện dự án rõ ràng.

---

## 🛠️ Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin
- **Giao diện:** Jetpack Compose & Material 3 (chỉ dùng các API ổn định, không phụ thuộc thư viện icon nặng ngoài hay API thử nghiệm)
- **Bất đồng bộ / Bộ đếm thời gian:** Kotlin Coroutines (`LaunchedEffect`, `delay`)
- **Quản lý trạng thái:** Compose State (`remember`, `mutableStateOf`, `mutableIntStateOf`)
- **Lưu trữ cục bộ (Offline):** Android `SharedPreferences` (`Context.MODE_PRIVATE`)
- **Công cụ phát triển & biên dịch:** Android Studio, Gradle 9.5.0, Android Emulator (AVD)

---

## 🔄 Quy trình phát triển & Minh chứng thực tế

```text
Google AI Studio (Prompting & Sinh mã nguồn)
        │
        ▼
     GitHub (Lưu trữ, quản lý phiên bản & tài liệu README.md)
        │
        ▼
Android Studio (Pull/Clone mã nguồn → Sync Gradle → Build APK & Chạy Emulator)
```

### 1. Google AI Studio: Nhập Prompt & Sinh mã nguồn `MainActivity.kt` + `README.md`
<p align="center">
  <img src="./image/01-google-ai-studio-prompt-code.jpg" alt="Hình 1: Prompt và mã nguồn Kotlin sinh ra từ Google AI Studio" width="880" />
  <br />
  <em>Hình 1: Thiết kế Prompt và sinh trọn bộ mã nguồn Kotlin Jetpack Compose trên Google AI Studio.</em>
</p>

### 2. Android Studio: Kéo (Clone) dự án từ GitHub & Biên dịch ra file `.APK`
<p align="center">
  <img src="./image/02-android-studio-clone-github.jpg" alt="Hình 2: Kéo dự án từ GitHub về Android Studio" width="880" />
  <br />
  <em>Hình 2: Kéo mã nguồn từ GitHub về Android Studio và đồng bộ Gradle thành công.</em>
</p>

<p align="center">
  <img src="./image/03-android-studio-build-apk-thanh-cong.jpg" alt="Hình 3: Biên dịch APK thành công trong Android Studio" width="880" />
  <br />
  <em>Hình 3: Biên dịch xuất gói cài đặt app-debug.apk thành công trên Android Studio.</em>
</p>

### 3. Chạy mô phỏng thực tế trên Máy ảo Android Emulator (`Medium Phone`)

| Trang chủ (`HOME`) | Thông tin tác giả (`AUTHOR`) |
| :-: | :-: |
| <img src="./image/04-may-ao-trang-chu.jpg" alt="Hình 4: Màn hình Trang chủ IT Quiz Master trên máy ảo" width="420" /> | <img src="./image/05-may-ao-thong-tin-tac-gia.jpg" alt="Hình 5: Màn hình Thông tin tác giả trên máy ảo" width="420" /> |
| *Hình 4: Trang chủ hiển thị Kỷ lục, 15 câu hỏi và 3 chủ đề lựa chọn.* | *Hình 5: Màn hình Thông tin tác giả Hoàng Đình Hiếu (`K235480106025`).* |

| Chọn sai đáp án & Giải thích | Chọn đúng đáp án (+10 điểm) | Tổng kết & Kỷ lục mới |
| :-: | :-: | :-: |
| <img src="./image/06-may-ao-tra-loi-sai-va-giai-thich.jpg" alt="Hình 6: Trả lời sai hiện màu đỏ và giải thích đáp án đúng" width="280" /> | <img src="./image/07-may-ao-tra-loi-dung-cong-diem.jpg" alt="Hình 7: Trả lời đúng hiện màu xanh lá và cộng 10 điểm" width="280" /> | <img src="./image/08-may-ao-ket-qua-ky-luc-moi.jpg" alt="Hình 8: Màn hình tổng kết và thông báo kỷ lục mới" width="280" /> |
| *Hình 6: Chọn sai báo Đỏ, tô Xanh đáp án đúng kèm giải thích.* | *Hình 7: Chọn đúng báo Xanh lá, cộng +10 điểm tức thì.* | *Hình 8: Màn hình Kết quả lưu điểm kỷ lục offline.* |

### 4. Triển khai & Chạy thực tế trên Điện thoại Android thật

| Trang chủ (`HOME`) | Thông tin tác giả (`AUTHOR`) | Trả lời đúng (+10 điểm) | Tổng kết (`Lập trình viên cứng`) |
| :-: | :-: | :-: | :-: |
| <img src="./image/09-dien-thoai-that-trang-chu.jpg" alt="Hình 9: Màn hình Trang chủ chạy trên điện thoại Android thật" width="210" /> | <img src="./image/10-dien-thoai-that-thong-tin-tac-gia.jpg" alt="Hình 10: Màn hình Thông tin tác giả trên điện thoại Android thật" width="210" /> | <img src="./image/11-dien-thoai-that-tra-loi-cau-hoi.jpg" alt="Hình 11: Trả lời đúng câu hỏi HTTP 404 trên điện thoại Android thật" width="210" /> | <img src="./image/12-dien-thoai-that-ket-qua-ky-luc.jpg" alt="Hình 12: Màn hình tổng kết 50 điểm và kỷ lục mới trên điện thoại thật" width="210" /> |
| *Hình 9: Giao diện Trang chủ trên điện thoại thật.* | *Hình 10: Thông tin sinh viên hiển thị sắc nét.* | *Hình 11: Chọn đáp án đúng và xem giải thích.* | *Hình 12: Đạt 50/70 điểm, danh hiệu Lập trình viên cứng.* |

### 5. Giao diện Phiên bản v2.0 (Dark Mode & Quyền trợ giúp 50:50)

| Trang chủ v2.0 (Dark Mode – 30 câu) | Dùng quyền trợ giúp 50:50 (Dark Mode) |
| :-: | :-: |
| <img src="./image/13-v2-dark-mode-trang-chu.jpg" alt="Hình 13: Giao diện Trang chủ v2.0 chế độ Dark Mode" width="420" /> | <img src="./image/14-v2-dark-mode-tro-giup-50-50.jpg" alt="Hình 14: Sử dụng quyền trợ giúp 50:50 trong chế độ Dark Mode" width="420" /> |
| *Hình 13: Trang chủ v2.0 chế độ Tối với 4 chủ đề, 30 câu hỏi và nút Lịch sử.* | *Hình 14: Quyền trợ giúp 50:50 ẩn 2 đáp án sai (C, D) và hiển thị giải thích.* |

---

## 📂 Cấu trúc dự án

```text
MobileBT2/
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── apk/
│   └── ITQuizMaster.apk         # File APK đã biên dịch sẵn để cài đặt
├── image/                       # Ảnh minh chứng quy trình & chạy mô phỏng
└── app/
    ├── build.gradle.kts
    └── src/
        └── main/
            ├── AndroidManifest.xml
            ├── res/values/
            │   ├── strings.xml
            │   └── themes.xml
            └── java/com/hieuhd/itquizmaster/
                └── MainActivity.kt
```

---

## 🚀 Hướng dẫn kéo từ GitHub, biên dịch APK và chạy mô phỏng trên Android Studio

### Bước 1: Kéo mã nguồn từ GitHub về Android Studio
1. Mở **Android Studio** → chọn **Clone Repository** *(hoặc `File` → `New` → `Project from Version Control...`)*.
2. Dán đường dẫn repository:
   ```text
   https://github.com/HoangDinhHieu/MobileBT2.git
   ```
3. Chọn thư mục lưu không dấu tiếng Việt (ví dụ `E:\AndroidProjects\MobileBT2`) → nhấn **Clone** → đợi **Gradle Sync** hoàn tất.

### Bước 2: Chạy mô phỏng trực tiếp trên Máy ảo (Android Emulator)
1. Trong Android Studio, mở **Device Manager** và chọn/tạo một máy ảo Android (ví dụ: `Medium Phone` hoặc `Pixel`).
2. Nhấn nút **Run ▶** (hoặc phím tắt `Shift + F10`) để cài đặt và khởi chạy **IT Quiz Master** trên máy ảo.

### Bước 3: Biên dịch ra file APK cài đặt
1. Trên thanh menu Android Studio, chọn **Build** → **Generate App Bundles or APKs** → **Generate APKs** *(hoặc **Build APK(s)**)*.
2. Khi biên dịch hoàn tất, nhấn **locate** trên thông báo góc phải dưới màn hình để lấy file `app/build/outputs/apk/debug/app-debug.apk` (hoặc tải trực tiếp bản đã đóng gói tại [apk/ITQuizMaster.apk](./apk/ITQuizMaster.apk)).
