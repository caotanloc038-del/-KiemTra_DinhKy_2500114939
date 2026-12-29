# BÀI KIỂM TRA ĐỊNH KỲ - VLSC Live Text Scanner

- **Tên dự án:** `KiemTra_DinhKy_2500114939`
- **Tên dự án:** `Cao Tấn Lộc`
- **Mã số sinh viên (MSSV):** `2500114939`
- **Tên ứng dụng:** VLSC Live Text Scanner (Trích xuất văn bản thời gian thực bằng CameraX + Google ML Kit OCR)
- **Tuyên bố minh bạch AI:** Xem chi tiết tại [ai-disclosure.md](ai-disclosure.md)

---

## 📌 Các Tính Năng Chính (Business Rules)
- **BR1 - Quét chữ thời gian thực:** Hiển thị camera liên tục, nhận diện văn bản theo thời gian thực bằng ML Kit OCR và đưa các dòng chữ nhận diện được vào danh sách.
- **BR2 - Tạm dừng / Tiếp tục:** Nút "Tạm dừng" ngưng gửi khung hình mới tới bộ nhận diện (giúp đóng băng kết quả và tiết kiệm tài nguyên CPU/pin), bấm "Tiếp tục" để khôi phục quét.
- **BR3 - Sao chép Clipboard:** Nút "Sao chép" đưa toàn bộ nội dung trong danh sách kết quả vào Clipboard hệ thống.
- **BR4 - Xử lý quyền Camera:** Xin quyền `android.permission.CAMERA` bằng API modern `ActivityResultContracts.RequestPermission()`. Nếu bị từ chối, ứng dụng thông báo tiếng Việt rõ ràng và không crash.
- **Tính năng sáng tạo (Tiêu chí 7):**
  - Tự động lọc bỏ các dòng trống và lọc trùng lặp dữ liệu theo thời gian thực.
  - Hiển thị bộ đếm số dòng văn bản đã quét được (`Đã quét: X dòng văn bản`).
  - Nút "Xóa danh sách" giúp người dùng nhanh chóng dọn dẹp kết quả quét cũ.

---

## 🛠 Tuân Thủ Ràng Buộc Kỹ Thuật (Technical Constraints)
- **T1 & T2:** Empty Views Activity, layout `ConstraintLayout` phẳng, giao diện Material 3. Sử dụng `ViewBinding` hoàn toàn, không dùng `findViewById`.
- **T3:** Toàn bộ chuỗi văn bản được khai báo trong `res/values/strings.xml`, không hardcode chuỗi trong mã Kotlin hay XML.
- **T4:** Quản lý phụ thuộc bằng Kotlin DSL (`build.gradle.kts`) kết hợp Version Catalog (`gradle/libs.versions.toml`).
- **T5 & T6:** Tích hợp CameraX (`Preview` + `ImageAnalysis`) sử dụng `CameraSelector.DEFAULT_BACK_CAMERA` và chiến lược `STRATEGY_KEEP_ONLY_LATEST`. Nhận diện văn bản bằng `com.google.mlkit:text-recognition`.
- **T7 & T11:** Quản lý tài nguyên nghiêm ngặt:
  - Bắt buộc gọi `imageProxy.close()` trong `addOnCompleteListener` của `recognizer.process(...)`.
  - Giải phóng tài nguyên trong `onDestroy()`: `cameraProvider.unbindAll()`, `textAnalyzer.close()`, `analysisExecutor.shutdown()`.
- **T8:** Hiển thị danh sách kết quả nhận diện bằng `RecyclerView` + `ListAdapter` + `DiffUtil` (không dùng `TextView` nối chuỗi).
- **T9:** Quản lý Runtime Permission chuẩn bằng `ActivityResultContracts.RequestPermission()`.
- **T10:** Hỗ trợ Edge-to-Edge chuẩn Material 3 (`enableEdgeToEdge()` + `WindowInsetsCompat`).
- **T12:** Cấu hình `.gitignore` chuẩn loại bỏ `local.properties`, thư mục `build/` và `.gradle/`.

---

## 🚀 Hướng Dẫn Chạy Ứng Dụng
1. Clone hoặc mở dự án `KiemTra_DinhKy_2500114939` bằng Android Studio.
2. Thực hiện Gradle Sync và Build app (`./gradlew assembleDebug`).
3. Kết nối thiết bị thật hoặc Android Emulator có hỗ trợ Camera (Android 7.0 / API 24 trở lên).
4. Khởi chạy ứng dụng và cấp quyền truy cập Camera khi được yêu cầu.

---

## 📸 Hình Ảnh Minh Chứng (Screenshots)

Các ảnh chụp màn hình minh chứng quá trình chạy ứng dụng OCR thành công:

| Giao diện cấp quyền & Quét thời gian thực | Giao diện Tạm dừng & Danh sách kết quả |
| :---: | :---: |
| ![Giao diện quét](screenshots/img_1.png) | ![Giao diện tạm dừng và danh sách](screenshots/img.png) |
