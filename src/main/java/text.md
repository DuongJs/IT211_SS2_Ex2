Phần 1 — text.md
# Phần 1 - Phân tích logic

## 1. Khác biệt chính giữa HTTP POST và HTTP PUT

HTTP POST chủ yếu dùng để tạo mới tài nguyên. Khi client gửi POST, server nhận dữ liệu và thường tạo một thực thể mới (ví dụ: một khách hàng với `id` được sinh tự động).

POST không đảm bảo idempotency: gửi cùng một request POST nhiều lần có thể tạo ra nhiều bản ghi giống nhau, ví dụ bấm nút "Đăng ký" lặp lại dẫn tới nhiều tài khoản trùng thông tin.

Ngược lại, HTTP PUT thường dùng để cập nhật hoặc thay thế một tài nguyên đã tồn tại và thường đi kèm với định danh trên URL, ví dụ:

```http
PUT /api/customers/1
```

PUT có tính idempotent: gửi cùng một request PUT nhiều lần với cùng dữ liệu sẽ cho kết quả cuối cùng giống nhau — tài nguyên có `id = 1` sẽ được cập nhật chứ không bị nhân bản.

## 2. Tại sao dùng POST cho cả tạo và cập nhật dễ dẫn tới trùng dữ liệu?

Trong ví dụ ban đầu, API dùng một endpoint POST cho cả tạo mới và cập nhật:

@PostMapping
public ResponseEntity<Customer> createOrUpdateCustomer(@RequestBody Customer customer)

Ý tưởng là: nếu `customer.getId() == null` thì tạo mới, còn nếu có `id` thì tìm và cập nhật.

Vấn đề xuất hiện khi client gửi một `id` nhưng server không tìm thấy bản ghi tương ứng. Thay vì trả lỗi, code lại thêm bản ghi mới:

customers.add(customer);
return new ResponseEntity<>(customer, HttpStatus.CREATED);

Hậu quả là thao tác cập nhật có thể vô tình tạo thêm bản ghi, dẫn tới dữ liệu bị nhân đôi khi người dùng gửi nhiều request hoặc thao tác không đúng theo chuẩn REST.

Gốc rễ của lỗi là không phân tách rõ trách nhiệm giữa tạo mới và cập nhật. Thực tế tốt hơn là:
- Dùng `POST` chỉ để tạo mới.
- Dùng `PUT` để cập nhật tài nguyên đã tồn tại.

Nếu `PUT` được gọi với một `id` không tồn tại, server nên trả `HTTP 404 Not Found` thay vì tạo mới.

Tóm lại, giữ hai endpoint riêng rẽ giúp kiểm soát luồng dữ liệu, tránh trùng lặp và phù hợp hơn với nguyên tắc REST.