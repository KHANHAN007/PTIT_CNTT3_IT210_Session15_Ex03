# I. Phân tích Input / Output

## 1. Input (Query Parameters từ URL)

Controller nhận các tham số từ URL:

| Tham số     | Kiểu   | Mặc định  | Ý nghĩa             |
| ----------- | ------ | --------- | ------------------- |
| `page`      | int    | 1         | Trang hiện tại      |
| `size`      | int    | 10        | Số đơn mỗi trang    |
| `status`    | String | ALL       | Lọc theo trạng thái |
| `sortBy`    | String | createdAt | Cột sắp xếp         |
| `direction` | String | desc      | asc / desc          |

**Ví dụ URL:**

```bash
/orders?page=2&status=PROCESSING&sortBy=totalAmount&direction=asc
```

## 2. Output (Data truyền xuống View)

Controller sẽ đưa dữ liệu vào `Model`:

| Tên           | Kiểu        | Ý nghĩa                |
| ------------- | ----------- | ---------------------- |
| `orders`      | List<Order> | Danh sách đơn hàng     |
| `currentPage` | int         | Trang hiện tại         |
| `totalPages`  | int         | Tổng số trang          |
| `status`      | String      | trạng thái đang filter |
| `sortBy`      | String      | cột đang sort          |
| `direction`   | String      | hướng sort             |

# II. Đề xuất giải pháp

Sử dụng các thành phần của **Spring Data JPA**:

### 1. `Page`

* Đại diện cho 1 trang dữ liệu
* Chứa:

  * `content` (danh sách)
  * `totalPages`
  * `totalElements`

### 2. `Pageable`

* Đại diện cho yêu cầu phân trang
* Bao gồm:

  * page (trang)
  * size (số phần tử)
  * sort
  
### 3. `Sort`

* Dùng để sắp xếp dữ liệu
* Hỗ trợ:

  * ASC (tăng dần)
  * DESC (giảm dần)

## → Lý do chọn

* Không cần viết SQL thủ công
* Tối ưu sẵn từ Spring
* Code ngắn gọn, dễ bảo trì

# III. Thiết kế luồng xử lý

## Luồng tổng quát:

```
Trình duyệt (URL)
        ↓
Controller (nhận param)
        ↓
Service (validate + xử lý bẫy)
        ↓
Repository (query DB bằng Pageable)
        ↓
Service (trả Page)
        ↓
Controller (đưa vào Model)
        ↓
View (Thymeleaf hiển thị)
```


## Chi tiết từng bước

### Bước 1: Trình duyệt gửi request

Ví dụ:

```bash
/orders?page=1&status=ALL
```

### Bước 2: Controller nhận tham số

* Lấy `page`, `status`, `sortBy`, `direction`
* Gửi xuống Service

### Bước 3: Service xử lý logic

#### ✔ Bẫy 1 – Page lỗi

* Nếu `page < 1` → set = 1
* Nếu `page > totalPages` → set = last page

#### ✔ Bẫy 2 – sortBy sai

* Nếu không thuộc:

```text
createdAt, totalAmount
```

→ dùng mặc định `createdAt`

### Bước 4: Tạo Pageable

```java
PageRequest.of(page, size, Sort.by(...))
```

### Bước 5: Repository truy vấn

* Có filter:

```java
findByUserIdAndStatus(...)
```

* Không filter:

```java
findByUserId(...)
```

### Bước 6: Controller đưa dữ liệu vào Model

```java
model.addAttribute(...)
```

### Bước 7: View hiển thị

* Table đơn hàng
* Pagination (1,2,3…)
* Filter dropdown
* Sort link


# IV. Xử lý 2 Bẫy dữ liệu

Bẫy 1 – Page không hợp lệ

| Input lỗi     | Xử lý             |
| ------------- | ----------------- |
| `page = -5`   | → set = 1         |
| `page = 9999` | → set = last page |


Bẫy 2 – sortBy không tồn tại

| Input lỗi              | Xử lý              |
| ---------------------- | ------------------ |
| `sortBy=cot_linh_tinh` | → dùng `createdAt` |
