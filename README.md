# TFT Guide Assistant

Ứng dụng Android đơn giản hỗ trợ bạn trong trận TFT bằng cách hiển thị gợi ý ngắn gọn. Ứng dụng **không** tự động thao tác hay gửi chat – mọi hành động bạn phải tự thực hiện.

## Cài đặt nhanh
1. Mở dự án trong Android Studio (Giraffe trở lên).
2. Đồng bộ Gradle và build ra APK.
3. Cài APK lên thiết bị Android (minSdk 26+).

## Cách dùng
1. Mở ứng dụng và chấp nhận thông báo tuyên bố "Guide-only".
2. Chọn chế độ:
   - **Screen Mode**: Cấp quyền overlay + MediaProjection khi được yêu cầu để ứng dụng đọc thông tin trên màn hình.
   - **Manual Mode**: Nhập thủ công round, vàng, level, shop, augment và xem gợi ý.
3. Chọn comp mong muốn, kéo bong bóng overlay và chạm để xem bảng gợi ý. Bấm **Copy** nếu muốn sao chép nội dung và tự dán vào chat/game.

Mọi xử lý diễn ra trên thiết bị, không có kết nối mạng, không tự động thao tác.
