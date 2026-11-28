# Gợi ý thuyết minh project Dò Mìn

Tài liệu giải thích mã nguồn hiện có, dùng để chuẩn bị báo cáo và demo. Bổ sung thông tin môn học, nhóm, ảnh chụp và kết quả thực tế theo yêu cầu giảng viên.

## 1. Mục tiêu

Xây dựng game Dò Mìn trên Android bằng Kotlin và Jetpack Compose; vận dụng xử lý sự kiện, quản lý trạng thái, vòng đời Activity, lưu trữ cục bộ và kiểm thử logic.

## 2. Quy tắc

Mỗi ô có thể chứa mìn hoặc là ô an toàn. Số trên ô an toàn biểu thị số mìn ở tối đa tám ô liền kề. Mở mìn thì thua; mở hết ô an toàn thì thắng. Cờ chỉ là đánh dấu nghi ngờ, không đảm bảo ô thực sự chứa mìn.

Bàn cờ chưa đặt mìn khi khởi tạo. Sau lần mở đầu, hệ thống loại vị trí đó và các ô liền kề khỏi danh sách ứng viên rồi chọn ngẫu nhiên số vị trí mìn cần thiết. Cách này đảm bảo lượt mở đầu an toàn và thường tạo một vùng trống để người chơi bắt đầu suy luận.

## 3. Thiết kế

```mermaid
flowchart LR
    UI[Compose UI] -->|Chạm / cắm cờ / ván mới| VM[GameViewModel]
    VM -->|Đầu vào GameState| Engine[MinesweeperGame]
    Engine -->|GameState mới| VM
    VM -->|StateFlow| UI
    VM --> Store[GameStore]
    Store --> Local[(SharedPreferences / JSON)]
    Activity[MainActivity] -->|onStart / onStop| VM
```

- `Cell`: mìn, số mìn liền kề, trạng thái mở, trạng thái cờ.
- `GameState`: độ khó, danh sách ô, trạng thái ván, vị trí mìn gây thua.
- `GameStatus`: `READY → PLAYING → WON/LOST`; ván kết thúc khóa thao tác trên bàn cờ.
- `GameUiState`: thêm thời gian, chế độ cắm cờ và thống kê.
- `GameViewModel`: nhận thao tác, gọi luật chơi, phát trạng thái mới và lưu dữ liệu.

UI chỉ biết cách hiển thị trạng thái và phát sự kiện. Các phép sinh mìn, đếm mìn và mở ô nằm trong engine thuần Kotlin. Data class được sao chép khi thay đổi để Compose/StateFlow nhận biết cập nhật.

## 4. Thuật toán chính

### Tìm ô liền kề

Đổi chỉ số một chiều thành hàng/cột: `row = index / columns`, `column = index % columns`. Duyệt độ lệch hàng và cột từ −1 đến 1, bỏ `(0,0)` và các tọa độ ngoài bàn. Việc kiểm tra hàng/cột ngăn lỗi nối nhầm cuối hàng với đầu hàng kế tiếp.

### Sinh mìn và tính số

1. Liệt kê các chỉ số không thuộc vùng an toàn của lượt đầu.
2. Xáo trộn danh sách bằng `Random`, lấy đúng số mìn theo độ khó; không trùng vị trí.
3. Với mỗi ô, đếm số phần tử trong danh sách ô liền kề có mìn.

Với N ô, sinh và tính số có độ phức tạp O(N), vì mỗi ô có tối đa tám ô liền kề.

### Mở vùng trống bằng BFS

Đưa ô cần mở vào hàng đợi `ArrayDeque`. Lấy lần lượt từng ô: đánh dấu đã mở; nếu là mìn thì kết thúc với trạng thái thua; nếu số liền kề bằng 0 thì thêm các ô xung quanh vào hàng đợi. Bỏ qua ô đã mở hoặc có cờ. Mảng `queued` ngăn đưa một ô vào hàng đợi nhiều lần.

Mỗi ô được xử lý tối đa một lần, nên thời gian và bộ nhớ phụ tối đa O(N). Bản cập nhật danh sách ô cũng tốn O(N). Dùng hàng đợi giúp tránh stack overflow của lời gọi đệ quy trên vùng trống lớn.

### Mở nhanh quanh ô số

Khi chạm ô số đã mở, so sánh số cờ quanh ô với con số đó. Nếu bằng nhau, đưa các ô chưa mở và chưa cắm cờ vào BFS. Nếu có cờ sai, các ô mở có thể chứa mìn và người chơi sẽ thua. Đây là quy tắc trò chơi, không phải bảo đảm an toàn.

### Thắng và thua

Thua ngay khi mở ô có mìn. Khi số ô an toàn đã mở bằng `tổng ô − số mìn`, chuyển sang thắng và tự cắm cờ vào mìn còn lại. Việc cắm cờ không tự tạo chiến thắng nếu còn ô an toàn chưa mở.

## 5. Vòng đời và lưu trữ

ViewModel giữ ván chơi khi xoay màn hình. Đồng hồ dùng `SystemClock.elapsedRealtime()` để đo khoảng thời gian thực thay vì tăng một giây sau mỗi lần `delay`, giảm sai số do lập lịch coroutine. `onStop` chốt thời gian và lưu; `onStart` chạy tiếp đồng hồ nếu ván đang chơi.

GameStore lưu cả bàn cờ và thống kê trong một lần chỉnh sửa SharedPreferences để tránh ghi nhận thắng hai lần khi mở lại ván đã kết thúc. Khi đọc JSON không hợp lệ, ứng dụng tạo ván mới thay vì dừng đột ngột. Không lưu trạng thái vào UI component riêng lẻ.

## 6. Kịch bản demo

1. Mở ứng dụng, giới thiệu Kotlin/Compose và ba độ khó.
2. Mở ô đầu tiên, giải thích vùng an toàn và số liền kề.
3. Cắm/bỏ cờ bằng nhấn giữ rồi thử chế độ cắm cờ bằng chạm.
4. Xoay màn hình hoặc chuyển ra nền rồi quay lại: bàn cờ còn nguyên, đồng hồ tiếp tục.
5. Thử mức Vừa/Khó và vuốt ngang bàn cờ.
6. Kết thúc ván, xem lại bàn cờ rồi mở thống kê.
7. Chạy kiểm thử và giải thích vì sao engine có thể test mà không cần máy ảo.

## 7. Các trường hợp kiểm thử tự động

- Bàn mới đúng kích thước, chưa có mìn và chưa mở ô.
- Đúng số mìn và vùng mở đầu an toàn trên 90 bàn sinh bằng seed.
- Số mìn liền kề chính xác; góc/cạnh không nối sai hàng.
- Cắm cờ trước lượt mở không khởi động đồng hồ hay sinh mìn.
- Không cắm quá số mìn; không mở ô có cờ hoặc cắm cờ lên ô đã mở.
- BFS mở vùng trống và số biên, không mở mìn hoặc ô có cờ.
- Mở mìn thì thua và khóa bàn; mở hết ô an toàn thì thắng.
- Mở nhanh chỉ hoạt động khi đủ cờ; cờ sai có thể gây thua.
- Chỉ số ngoài bàn không làm thay đổi trạng thái.

## 8. Câu hỏi thường gặp khi bảo vệ

**Vì sao không sinh mìn ngay từ đầu?** Để đảm bảo lượt mở đầu không đụng mìn mà không cần tạo lại bàn nhiều lần.

**Vì sao dùng ViewModel?** Để tách xử lý khỏi UI và giữ trạng thái khi Activity được tạo lại do thay đổi cấu hình.

**Vì sao SharedPreferences thay vì Room?** Dữ liệu nhỏ, gồm một snapshot ván và vài chỉ số; chưa có truy vấn lịch sử hay quan hệ dữ liệu. Nếu thêm lịch sử từng ván, Room sẽ thích hợp hơn.

**StateFlow có lợi gì?** UI quan sát trạng thái hiện tại, tự vẽ lại khi thay đổi; sự kiện đi về ViewModel giúp luồng dữ liệu rõ ràng.

**Tại sao vừa cắm cờ đủ mà vẫn thua?** Số lượng cờ có thể đúng nhưng vị trí cờ sai; mở nhanh không tự kiểm tra đáp án cho người chơi.
