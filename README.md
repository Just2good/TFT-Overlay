# TFT Guide Assistant

Ứng dụng Android đơn giản hỗ trợ bạn trong trận TFT bằng cách hiển thị gợi ý ngắn gọn. Ứng dụng **không** tự động thao tác hay gửi chat – mọi hành động bạn phải tự thực hiện.

## Nhận file APK khi không có Android Studio
Nếu bạn không thể cài Android Studio, hãy dùng GitHub Actions để build APK sẵn:

1. Fork hoặc tải kho mã này về tài khoản GitHub của bạn.
2. Mở tab **Actions** trên GitHub, bấm **I understand my workflows, go ahead and enable them** nếu được hỏi. Nếu bạn không thấy tab này, truy cập thẳng đường dẫn `https://github.com/<tài-khoản-của-bạn>/TFT-Overlay/actions/workflows/build-apk.yml` (đổi phần trong dấu `< >` cho phù hợp) rồi bấm **Enable workflow**.
3. Trong trang workflow **Build Android APK**, bấm **Run workflow** → **Run**.
4. Đợi workflow hoàn tất (~6–8 phút). Ở cuối trang run sẽ có mục **Artifacts** chứa gói `tft-guide-assistant-debug-apk`.
5. Tải artifact, giải nén (nếu trình duyệt tự đóng gói) để lấy file `app-debug.apk` và tự cài lên thiết bị (nhớ bật “Cài ứng dụng không rõ nguồn gốc”).

APK debug này được ký bằng khóa debug mặc định của Android Studio, chỉ dùng cho mục đích thử nghiệm cá nhân.

## Cài đặt thủ công bằng Android Studio (tùy chọn)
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
