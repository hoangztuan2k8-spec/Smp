SMP_p 0.1.0 - BẢN SOURCE KHỞI ĐẦU
================================

Yêu cầu:
- Paper 26.1.2, build 74 (theo ảnh Aternos bạn gửi)
- Java 25
- Gradle 9.x hoặc môi trường build tương thích Java 25

TÍNH NĂNG ĐÃ CÓ TRONG BẢN SOURCE:
- /smp: menu GUI
- /shop: shop GUI mua bánh mì, thịt bò chín, cần câu
- /balance: xem số dư
- /pay <người_chơi> <số_tiền>: chuyển tiền
- /daily: nhận 100$ mỗi ngày (mốc ngày UTC)
- /fishing: xem trạng thái và menu cá
- /fishing event start|stop: bật/tắt sự kiện (OP)
- Trong sự kiện, cá câu được sẽ đổi thành cá SMP_p với 5 cấp hiếm.
- /sell: bán cá SMP_p trong túi đồ.
- Dữ liệu lưu trong plugins/SMP_p/config.yml

LƯU Ý QUAN TRỌNG:
1. Đây là SOURCE CODE, chưa phải file .jar đã biên dịch hoặc đã kiểm thử trên server.
2. Aternos không cho upload plugin .jar tự tạo nếu plugin không nằm trong thư viện nội dung Aternos.
   Bạn có thể dùng source này để phát triển/biên dịch và kiểm thử ở môi trường cho phép plugin tự tải lên.
3. Server cracked/offline-mode không xác thực danh tính Microsoft. Không nên tự viết hệ thống mật khẩu sơ sài.
   Hãy dùng một plugin xác thực đáng tin cậy có trong Aternos Content, ví dụ AuthMe Reloaded nếu có bản tương thích.
   Bản SMP_p này CHƯA tự cung cấp /register và /login; plugin.yml khai báo AuthMe là soft-dependency.
4. Economy hiện là ví tiền riêng của SMP_p. Chưa đăng ký provider Vault ở bản 0.1.0.
   Tích hợp Vault sẽ là bước phát triển tiếp theo.
5. Bản này là nền móng để thử nghiệm, chưa phải bản production. Hãy sao lưu thế giới và dữ liệu trước khi thử.

BIÊN DỊCH:
- Mở project trong môi trường Android/web có hỗ trợ Java 25 và Gradle.
- Chạy: gradle build
- File đầu ra: build/libs/SMP_p-0.1.0.jar

LỆNH:
- /smp
- /shop
- /balance
- /pay <người_chơi> <số_tiền>
- /daily
- /sell
- /fishing
- /fishing event start
- /fishing event stop
