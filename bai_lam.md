# Bài làm CinemaBox – Database + Backend

Họ tên: Nguyễn Công Gia Huy
Mã sinh viên: PTIT-HN-163
Lớp: K24-CNTT2

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1

- [ ] I1  - [ ] I2  - [ ] I3  - [ ] Endpoint GET /api/rooms/{id}
- [ ] F1  - [ ] F2  - [ ] F3  - [ ] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

### Cách chống bán vượt số ghế khi nhiều người đặt cùng lúc

Mỗi lần đặt vé khóa dòng suất chiếu bằng `PESSIMISTIC_WRITE` trong transaction. Các request cùng suất phải chờ nhau; request sau đọc số ghế mới nhất rồi mới quyết định, nên không thể cùng bán những ghế cuối. Tôi đã viết test kiểm tra hoàn tác khi cổng thanh toán từ chối; kiểm thử đồng thời cần chạy được trên máy có Gradle để xác nhận đầy đủ.

### Cách bạn hoàn tác khi thanh toán lỗi

Số ghế được giảm trong transaction trước khi gọi cổng thanh toán. Nếu `PaymentFailedException` xảy ra, đây là unchecked exception nên Spring rollback transaction: thay đổi số ghế được hoàn tác và bản ghi booking chưa được lưu. Handler toàn cục chỉ chuyển exception thành HTTP 402 `PAYMENT_FAILED`.

### Test đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

- `BookingApiTest.paymentRefused_rollsBackSeatsAndBooking`: xác nhận HTTP 402, số ghế không đổi và không phát sinh booking khi thanh toán bị từ chối.
- `BookingApiTest.goldBooking_appliesDiscountAndCanBeCancelled`: xác nhận giảm 20% cho khách GOLD, payment reference, và huỷ vé hoàn lại ghế/chuyển trạng thái.
- `BookingApiTest.simultaneousRequests_neverSellMoreThanAvailable`: 8 luồng cạnh tranh 3 ghế; xác nhận chỉ 3 lượt thành công, số ghế không âm và tổng vé CONFIRMED tăng đúng 3.
- Đã chạy `gradlew.bat test`: BUILD SUCCESSFUL.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Hoàn thiện truy vấn SQL và API khách hàng theo đề | Viết các truy vấn nhóm/JOIN, DTO, validation, phân trang và xử lý lỗi chung | Giữ cấu trúc controller-service-repository; sửa SQL theo cú pháp H2/MySQL và so tiêu chí từng trường với đề. Build/test tích hợp thành công bằng Gradle. |
| 2 | Thiết kế đặt vé không bán vượt ghế và rollback khi thanh toán lỗi | Khóa ghi pessimistic theo suất chiếu, giữ lock trong transaction; chỉ lưu booking sau khi thanh toán thành công | Giữ phương án khóa dòng vì nó kiểm tra ghế mới nhất và dễ giải thích tính nguyên tử. Kiểm chứng qua test thanh toán lỗi, Gold/cancel và 8 luồng đồng thời; `gradlew.bat test` xanh. |

## Gợi ý giải thích khi phỏng vấn

- **Vì sao dùng `PESSIMISTIC_WRITE`?** Vì nhiều request cùng cập nhật một số ghế. Khóa dòng suất chiếu làm các transaction lần lượt đọc và trừ trên giá trị mới nhất, tránh lost update và overselling.
- **Điều gì xảy ra nếu thanh toán lỗi?** Exception thoát khỏi phương thức `@Transactional`; Spring rollback phần giảm ghế. Booking chỉ được insert sau khi charge thành công, vì vậy không có vé CONFIRMED mồ côi.
- **Tại sao không giữ booking PENDING?** Đề chỉ yêu cầu CONFIRMED và CANCELLED. Chưa có quy trình timeout/reconciliation cho PENDING nên lưu sau khi charge thành công là phương án gọn phù hợp phạm vi.
- **Cách tính giảm giá?** `gross * 80 / 100` trên số nguyên đồng; phép chia nguyên làm tròn xuống.
- **LEFT JOIN trong thống kê thể loại để làm gì?** Giữ cả phim/thể loại chưa có vé; `COALESCE` chuyển tổng rỗng thành 0. `COUNT(DISTINCT movie.id)` tránh đếm lặp phim do join qua suất chiếu và booking.
- **Giới hạn của giải pháp:** khóa dòng được giữ trong lúc gọi cổng thanh toán (khoảng 80 ms theo giả lập), nên giảm thông lượng nếu rất nhiều khách cùng chọn một suất; đổi lại, logic nhất quán và rollback rõ ràng trong phạm vi bài.
| 3 |  |  |  |
