# Minesweeper — Project Android

Game Minesweeper viết bằng **Kotlin + Jetpack Compose + Material 3**. Chơi offline, hỗ trợ tiếng Anh và tiếng Việt, không yêu cầu đăng nhập hay quyền truy cập thiết bị.

[Ảnh chụp giao diện trên máy ảo](docs/redesigned-play-screen.png) · [Thuyết minh và kịch bản demo](docs/THUYET_MINH.md) · [Kết quả kiểm tra](docs/KIEM_THU.md)

## Chạy bằng Android Studio

1. Chọn **Open** và mở chính thư mục `Minesweeper` này.
2. Chờ Gradle Sync. Dùng **Gradle JDK → Embedded JDK** của Android Studio tương thích với AGP 9.4.1. Máy đang phát triển dùng JBR 25.
3. Trong SDK Manager, cài **Android SDK Platform 37** và **Build Tools 36.0.0** nếu chưa có.
4. Chọn điện thoại hoặc máy ảo **Android 8.0 / API 26 trở lên**, rồi bấm **Run ▶** cho module `app`.

Lần đồng bộ đầu cần mạng để tải Gradle và thư viện. Bản thân game hoạt động offline.

Nếu chuyển project sang máy khác, Android Studio sẽ tạo lại `local.properties` theo đường dẫn SDK của máy đó. Không đưa file này vào Git.

## Build bằng terminal

Trên Windows, đặt `JAVA_HOME` về JDK tương thích, rồi chạy tại thư mục này:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
```

Trên macOS/Linux, dùng `./gradlew` với JDK/SDK đã cấu hình. APK nằm ở:

```text
app/build/outputs/apk/debug/app-debug.apk
```

APK debug dùng để học và demo. Khi phát hành cần tạo bản release có chữ ký riêng.

## Điều khiển và tùy chọn

Thanh trên cùng hiển thị số mìn còn lại và thời gian. Hai biểu tượng bên dưới bàn cờ chuyển giữa mở ô và cắm cờ. Mở menu ba chấm để bắt đầu ván mới, đổi độ khó, xem hướng dẫn và thống kê, hoặc chỉnh bàn cờ.

- Mỗi ván mới bắt đầu với toàn bộ bàn cờ trong khung nhìn. Tách hai ngón tay để phóng to rồi kéo bàn cờ theo chiều ngang hoặc dọc. Menu cũng có **Zoom in**, **Zoom out** và **Fit board** để phóng to, thu nhỏ hoặc xem toàn bàn.
- Mở **Appearance** để chọn **System**, **Light** hoặc **Dark**. Mặc định ứng dụng theo giao diện hệ thống.
- Mở **Language** để chọn **English** hoặc **Tiếng Việt**. Mặc định là tiếng Anh. Ứng dụng ghi nhớ cả ngôn ngữ và giao diện, và bạn có thể đổi ngay trong ván.

## Tính năng

- Ba mức độ: **Dễ 9 × 9 / 10 mìn**, **Vừa 12 × 12 / 24 mìn**, **Khó 16 × 16 / 50 mìn**.
- Mở ô bằng chạm, cắm/bỏ cờ bằng nhấn giữ hoặc bật chế độ cắm cờ.
- Ô đầu tiên và các ô xung quanh luôn không có mìn.
- Tự mở vùng trống bằng thuật toán BFS, tránh đệ quy sâu.
- Chạm lại ô số đã mở khi có đủ cờ xung quanh để mở nhanh (chord).
- Thắng khi mở toàn bộ ô an toàn; không bắt buộc tự cắm đủ cờ.
- Hiển thị mìn và cờ sai khi thua; hộp thoại kết quả có thể đóng để xem bàn cờ.
- Số mìn còn lại, đồng hồ và thống kê tiến độ, số ván thắng, kỷ lục theo độ khó.
- Thống kê số ván bắt đầu và số ván thắng. Ván bỏ dở vẫn được tính là đã chơi.
- Lưu bàn cờ và thống kê bằng SharedPreferences. Tự khôi phục khi mở lại ứng dụng.
- Đồng hồ chỉ tính lúc ứng dụng ở foreground, tạm dừng khi ra nền.
- Xác nhận trước khi bỏ ván đang chơi.

## Cấu trúc dễ thuyết trình

```text
app/src/main/java/com/example/minesweeper/
├── MainActivity.kt              # Khởi tạo Compose và chuyển trạng thái vòng đời
├── GameViewModel.kt             # StateFlow, thao tác, đồng hồ, thống kê
├── game/MinesweeperGame.kt      # Data model và luật chơi thuần Kotlin
├── data/GameStore.kt            # Lưu/đọc JSON bằng SharedPreferences
└── ui/                         # Màn hình Compose, bàn cờ, thu phóng và giao diện
app/src/test/.../game/MinesweeperGameTest.kt
docs/THUYET_MINH.md              # Giải thích thiết kế, thuật toán và kịch bản demo
```

Luồng dữ liệu một chiều: **UI gửi thao tác → ViewModel gọi engine → cập nhật StateFlow → Compose vẽ lại**. Engine không phụ thuộc Android nên có thể kiểm thử bằng JUnit trên JVM.

## Phiên bản đã ghim

| Thành phần | Phiên bản |
|---|---|
| Android Gradle Plugin | 9.4.1 (Kotlin tích hợp) |
| Gradle Wrapper | 9.6.0 |
| Kotlin / Compose compiler plugin | 2.2.10 |
| Compose BOM | 2026.02.01 |
| Activity Compose | 1.8.2 |
| Lifecycle | 2.9.4 |
| compileSdk / targetSdk | 37 |
| minSdk | 26 |

Cấu hình dựa trên [tài liệu AGP 9.4](https://developer.android.com/build/releases/agp-9-4-0-release-notes) và [Kotlin tích hợp](https://developer.android.com/build/migrate-to-built-in-kotlin). Compose compiler dùng cùng phiên bản Kotlin theo [hướng dẫn Compose](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler).

## Giới hạn và hướng phát triển

Đây là project học tập một người chơi, lưu dữ liệu cục bộ. Chưa có tài khoản, đồng bộ đám mây, bảng xếp hạng online hoặc âm thanh. Các con số thống kê và bàn cờ nằm trong vùng dữ liệu riêng của ứng dụng; gỡ ứng dụng hoặc xóa dữ liệu sẽ mất chúng. Trạng thái được lưu sau mỗi thao tác và lúc ra nền; nếu tiến trình bị dừng cưỡng bức trong lúc chơi, đồng hồ có thể trở về lần lưu gần nhất.

Có thể phát triển thêm Room để lưu lịch sử từng ván, DataStore cho cài đặt, rung/âm thanh và kiểm thử UI Compose. Nên nắm chắc thuật toán, vòng đời và luồng trạng thái trước khi thêm chức năng.
