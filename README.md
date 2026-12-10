# YouTube Playlist App (Android)

Ứng dụng phát playlist YouTube với các nút: chọn video (danh sách), Play/Pause, Next, Prev.

## Build APK bằng GitHub Actions
1. Tạo repo mới trên GitHub, upload toàn bộ nội dung thư mục này (giữ nguyên thư mục `.github`).
2. Vào tab **Actions** -> workflow **Build APK** sẽ tự chạy (hoặc bấm **Run workflow**).
3. Khi xong, mở lần chạy đó -> mục **Artifacts** -> tải `app-debug-apk` -> giải nén lấy `app-debug.apk` và cài lên điện thoại.

## Đổi playlist
Dán link hoặc ID playlist vào ô trên cùng của app rồi bấm **Tải**, hoặc sửa `defaultPlaylistId` trong `MainActivity.kt`.
Lưu ý: playlist phải công khai/unlisted và video phải cho phép nhúng.
