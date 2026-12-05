# Kết quả kiểm tra

Ngày thực hiện: **26/11/2026**. Môi trường: Windows, Android Studio JBR 25, Gradle 9.6.0, máy ảo Medium Phone Android API 37.

## Build và kiểm tra tĩnh

Lệnh đã chạy thành công:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

- APK debug được tạo và cài thành công trên máy ảo.
- JUnit: **12 tests, 0 failures, 0 errors, 0 skipped**. Test sinh bàn sử dụng 30 seed cho mỗi độ khó, tổng cộng 90 bàn.
- Android Lint: **0 errors, 6 warnings**. Các cảnh báo gồm đề xuất nâng phiên bản Gradle/thư viện và đề xuất dùng extension KTX cho SharedPreferences; không tắt kiểm tra hay tạo baseline để bỏ qua lỗi.

Các báo cáo đầy đủ được tạo trong `app/build/reports/` sau khi chạy lệnh trên.

## Kiểm tra thao tác trên máy ảo

Đã kiểm tra bằng ADB và cây giao diện UI Automator trên bản APK đã build:

1. Khởi động giao diện Compose tiếng Việt.
2. Các nút cắm cờ và ván mới hiển thị phía trên bàn cờ.
3. Lượt mở đầu mở được vùng an toàn và ghi nhận một ván.
4. Đồng hồ tăng khi ứng dụng đang mở.
5. Đồng hồ không tăng khi ứng dụng ở nền.
6. Bàn cờ, thời gian và thống kê khôi phục sau force-stop rồi mở lại.
7. Nhấn giữ để cắm cờ vào ô chưa mở.
8. Bật chế độ cắm cờ và chạm để cắm thêm cờ.
9. Đổi độ khó khi đang chơi hiện xác nhận bỏ ván.
10. Hủy xác nhận giữ lại ván hiện tại.
11. Xác nhận chuyển sang bàn Vừa 12 × 12 mới, chưa đặt mìn.
12. Vuốt ngang bàn Vừa đến cột cuối cùng.
13. Mở một ô có mìn hiển thị hộp thoại thua.
14. Trạng thái thua được lưu sau khi ra nền.

[Ảnh chụp giao diện sau lượt mở đầu](screenshot.png).

## Phạm vi

Luật thắng, tự cắm cờ khi thắng và các trường hợp mở nhanh được kiểm tra bằng unit test. Chưa chạy kiểm thử thiết bị trên mọi phiên bản từ API 26 đến 36, máy thật, TalkBack hoặc thay đổi cỡ chữ hệ thống. Các kịch bản trên không thay thế kiểm thử UI đầy đủ trên nhiều thiết bị.


## Kiểm tra giao diện sáng/tối ngày 27/11/2026

Môi trường kiểm tra là máy ảo Medium Phone API 37. Bộ kiểm thử JVM hiện có **14 tests, 0 failures, 0 errors**, gồm 12 kiểm thử luật chơi và 2 kiểm thử độ tương phản của tám màu số trên nền ô đã mở. Hai bảng màu đạt mục tiêu tương phản tối thiểu 4.5. Build APK và Android Lint thành công với **0 errors, 4 warnings** về phiên bản Gradle và gợi ý dùng extension KTX.

Đã kiểm tra các thao tác sau qua giao diện ứng dụng và dữ liệu cục bộ trên máy ảo.

- Chọn Sáng/Tối, đóng hộp chọn, đọc trạng thái radio và khởi động lại bằng Activity chính.
- Khi chưa có tùy chọn, giá trị không hợp lệ hoặc sai kiểu dữ liệu, ứng dụng dùng giao diện Sáng và đọc được ván đã lưu.
- Khi JSON bàn cờ bị hỏng, tùy chọn Tối vẫn được khôi phục độc lập.
- Đổi giao diện giữ nguyên bàn cờ, cờ, thống kê, mức phóng to, vị trí cuộn và chế độ cắm cờ. Đồng hồ tiếp tục tăng trong ván đang chơi.
- Lựa chọn Tối được giữ qua ra nền, mở lại, force-stop, đổi ván, đổi độ khó và xoay màn hình.
- Lựa chọn thủ công được giữ khi thay đổi chế độ sáng/tối của thiết bị.
- Đổi giao diện khi xem lại ván thắng hoặc thua giữ nguyên kết quả, thời gian và thống kê.
- Nút chọn giao diện vẫn có thể dùng ở màn hình hẹp với cỡ chữ 1.3 lần. Thanh trạng thái và thanh điều hướng có biểu tượng đọc được trong cả hai chế độ.

Ảnh kiểm tra gồm [giao diện Sáng](theme-light.png), [giao diện Tối](theme-dark.png), [hộp chọn](theme-chooser.png), [hướng dẫn Tối](theme-help-dark.png) và [thống kê Tối](theme-stats-dark.png). Các trạng thái kết thúc được ghi lại ở [ván thắng Tối](theme-won-dark.png) và [ván thua Tối](theme-lost-dark.png).

Máy chỉ có system image API 37, nên chưa chạy kiểm tra thiết bị API 26 hoặc TalkBack thực tế. API 26 dùng màu nền dự phòng tối cho biểu tượng điều hướng sáng. Dữ liệu ván chơi gốc trên máy ảo được sao lưu và khôi phục sau khi kiểm tra.

## Kiểm tra giao diện mới ngày 05/12/2026

Bản debug được kiểm tra trên máy ảo MuMu Android 15 (API 35). Gradle tạo APK thành công, cả 17 unit test đều đạt và Android Lint báo 0 lỗi, 9 cảnh báo.

- Toàn bộ bàn cờ hiển thị ngay ở cả ba độ khó. Ván mới cùng độ khó cũng đặt lại mức thu phóng.
- Chụm hai ngón tay, phóng to từ menu rồi kéo đến hàng và cột cuối. Các thao tác điều hướng giữ nguyên trạng thái ô. Chạm và nhấn giữ vẫn mở ô hoặc cắm cờ theo đúng thao tác.
- Hủy xác nhận ván mới giữ lại bàn đang chơi. Xác nhận mở bàn mới ở chế độ mở ô và vừa khung nhìn.
- Đổi ngôn ngữ và giao diện trong ván giữ nguyên cờ, tiến độ, vị trí và mức thu phóng. Chế độ Theo hệ thống cập nhật theo thiết bị ở cả hai chiều sáng và tối.
- Lựa chọn Tiếng Việt và Tối cùng bàn cờ đang chơi được khôi phục sau khi tắt hẳn và mở lại ứng dụng.

[Ảnh bàn Khó ở giao diện Tối trên màn hình dọc](redesigned-play-screen.png).
