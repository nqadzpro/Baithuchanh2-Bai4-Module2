# UML Audit Report - SmartLogis

## Mục tiêu

Phân tích các lỗi trong thiết kế UML cũ của hệ thống SmartLogis và đề xuất thiết kế mới theo đúng nguyên tắc lập trình hướng đối tượng (OOP).

---

# 1. Lỗi 1 - Thiết kế kế thừa không hợp lý

## Thiết kế cũ

```text
          NhanVien
        --------------
        hoTen
        maSoBHXH
        diChuyenHang()

              ▲
              |
      RobotXepDo
      ----------
      dungLuongPin
```

Trong thiết kế cũ:

- `RobotXepDo` kế thừa `NhanVien`.
- Robot bị thừa hưởng các thuộc tính:
  - `hoTen`
  - `maSoBHXH`

Điều này không phản ánh đúng nghiệp vụ vì robot không phải là nhân viên.

### Hậu quả

- Robot mang các thuộc tính không cần thiết.
- Thiết kế khó mở rộng.
- Vi phạm nguyên tắc **Liskov Substitution Principle (LSP)** trong SOLID.

---

# 2. Lỗi 2 - Quan hệ Composition sai

## Thiết kế cũ

```text
KhoHang
   ♦────── DonHang
```

Trong constructor của `KhoHang`:

```java
danhSachDonHang.add(new DonHang("DH001"));
```

Kho tự tạo Đơn hàng.

Điều này khiến vòng đời của `DonHang` phụ thuộc hoàn toàn vào `KhoHang`.

Nếu `KhoHang` bị hủy thì các `DonHang` cũng mất theo.

Trong thực tế logistics điều này không đúng.

---

# Thiết kế UML mới

Các đối tượng cùng có khả năng vận chuyển hàng sẽ triển khai một interface chung thay vì sử dụng kế thừa sai.

Quan hệ giữa Kho và Đơn hàng được chuyển thành Aggregation.

## PlantUML

```plantuml
@startuml

interface VanChuyenHang {
    +diChuyenHang()
}

class NhanVien {
    -hoTen : String
    -maSoBHXH : String
    +diChuyenHang()
}

class RobotXepDo {
    -dungLuongPin : int
    +diChuyenHang()
}

class DonHang {
    -maDon : String
}

class KhoHang {
    -tenKho : String
    -danhSachDonHang : List<DonHang>
    +themDonHang(d: DonHang)
    +hienThiDonHang()
}

VanChuyenHang <|.. NhanVien
VanChuyenHang <|.. RobotXepDo

KhoHang o-- DonHang

@enduml
```

---

# Giải thích thiết kế mới

## Interface

`VanChuyenHang` mô tả khả năng vận chuyển hàng.

Cả `NhanVien` và `RobotXepDo` đều triển khai interface này bằng từ khóa `implements`.

Nhờ đó:

- Không còn kế thừa sai.
- Dễ mở rộng thêm các loại phương tiện khác như:
  - XeNang
  - Drone
  - RobotAGV

---

## Aggregation

Quan hệ giữa `KhoHang` và `DonHang` là Aggregation.

`KhoHang` chỉ quản lý danh sách đơn hàng.

Đơn hàng được tạo ở bên ngoài rồi truyền vào bằng:

```java
kho.themDonHang(donHang);
```

Kho không chịu trách nhiệm tạo hay hủy đơn hàng.

---

## Dependency Injection

`KhoHang` không sử dụng:

```java
new DonHang(...)
```

Bên ngoài sẽ tạo đối tượng:

```java
DonHang dh = new DonHang("DH001");
```

sau đó truyền vào:

```java
kho.themDonHang(dh);
```

Đây là một dạng **Dependency Injection (Method Injection)**.

---

# Kiểm chứng vòng đời

Đã thực hiện chương trình kiểm thử:

```java
DonHang dh = new DonHang("DH001");

KhoHang kho = new KhoHang("Kho Hà Nội");

kho.themDonHang(dh);

kho = null;

System.out.println(dh.getMaDon());
```

Kết quả:

```
Trước khi hủy kho
Kho: Kho Hà Nội
- DH001

Sau khi hủy kho

Đơn hàng vẫn tồn tại: DH001
```

Điều này chứng minh:

- `KhoHang` có thể bị Garbage Collector thu hồi khi không còn tham chiếu.
- `DonHang` vẫn tồn tại vì còn được biến `dh` tham chiếu.
- Quan hệ giữa hai lớp là **Aggregation**, không phải Composition.

---

# Kết luận

Sau khi refactor:

- Đã loại bỏ kế thừa không hợp lý.
- Áp dụng Interface để mô tả hành vi chung.
- Chuyển Composition sang Aggregation đúng nghiệp vụ.
- Áp dụng Dependency Injection đơn giản bằng cách truyền đối tượng từ bên ngoài.
- Thiết kế mới tuân thủ các nguyên tắc OOP và dễ mở rộng, bảo trì hơn.