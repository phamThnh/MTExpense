# TỔNG QUAN DỰ ÁN: HỆ THỐNG QUẢN LÝ CHI TIÊU CÁ NHÂN (MTExpense)

## 1. Thông tin cơ bản về dự án
* **Tên dự án:** MTExpense (Personal Expense Management System)
* **Nền tảng:** Android (Xuất tệp cài đặt `.apk`)
* **Ngôn ngữ lập trình:** Java
* **Kiến trúc mã nguồn:** MVVM (Model - View - ViewModel)
* **Cơ sở dữ liệu:** SQLite tích hợp sẵn trên Android
* **Chức năng cốt lõi:**
  1. Đăng ký, đăng nhập và quản lý phiên người dùng.
  2. Thêm, sửa, xóa các khoản thu/chi phân loại theo danh mục.
  3. Thiết lập và theo dõi hạn mức ngân sách hàng tháng (cảnh báo khi sắp vượt/đã vượt mức).
  4. Thống kê tổng thu/chi theo tuần và theo tháng (kèm biểu đồ trực quan).
  5. Xuất báo cáo chi tiêu ra định dạng tệp Excel (`.xlsx`) hoặc CSV (`.csv`).

---

## 2. Quy ước định dạng (Patterns)
Để đảm bảo tính nhất quán giữa giao diện người dùng (UI) và cơ sở dữ liệu (SQLite), dự án áp dụng các pattern chuẩn sau:
* **Định dạng ngày hiển thị (UI):** `dd/MM/yyyy` (Ví dụ: `12/12/2026`).
* **Định dạng ngày lưu trữ (SQLite):** `yyyy-MM-dd` (Ví dụ: `2026-12-12`) để dễ dàng truy vấn, sắp xếp và lọc theo khoảng thời gian (tuần/tháng).
* **Định dạng tháng/năm (Ngân sách):** `MM/yyyy` (Hiển thị) và `yyyy-MM` (Lưu trữ).
* **Định dạng tiền tệ:** `#,### VNĐ` hoặc `#,### ₫` (Sử dụng `DecimalFormat` với Locale Việt Nam `vi-VN` để phân cách hàng nghìn bằng dấu chấm hoặc phẩy).
* **Định dạng kiểm tra hợp lệ (Regex):**
  * Email: Chuẩn `Patterns.EMAIL_ADDRESS` của Android.
  * Mật khẩu: Tối thiểu 6 ký tự, không chứa khoảng trắng.

---

## 3. Cấu trúc thư mục (Package Structure)
Cấu trúc thư mục được tổ chức rõ ràng theo mô hình MVVM, giúp dễ bảo trì và chấm điểm:

```text
com.mtexpense.app
├── data
│   ├── local
│   │   └── DatabaseHelper.java          // Quản lý khởi tạo và nâng cấp SQLite
│   ├── model
│   │   ├── User.java                    // Thực thể Người dùng
│   │   ├── Category.java                // Thực thể Danh mục (Thu/Chi)
│   │   ├── Transaction.java             // Thực thể Giao dịch thu/chi
│   │   └── Budget.java                  // Thực thể Hạn mức ngân sách tháng
│   └── repository
│       ├── UserRepository.java          // Xử lý dữ liệu User với SQLite
│       ├── CategoryRepository.java      // Xử lý dữ liệu Category
│       ├── TransactionRepository.java   // Xử lý dữ liệu Transaction & Thống kê
│       └── BudgetRepository.java        // Xử lý dữ liệu Budget
├── ui
│   ├── auth
│   │   ├── LoginActivity.java           // Màn hình Đăng nhập
│   │   ├── RegisterActivity.java        // Màn hình Đăng ký
│   │   └── AuthViewModel.java           // ViewModel cho xác thực
│   ├── main
│   │   ├── MainActivity.java            // Màn hình chính (Chứa BottomNavigation)
│   │   └── HomeFragment.java            // Tổng quan số dư & giao dịch gần đây
│   ├── transaction
│   │   ├── TransactionListFragment.java // Danh sách giao dịch
│   │   ├── AddEditTransactionActivity.java // Thêm/Sửa giao dịch
│   │   ├── TransactionAdapter.java      // Adapter cho RecyclerView
│   │   └── TransactionViewModel.java    // ViewModel quản lý giao dịch
│   ├── budget
│   │   ├── BudgetFragment.java          // Thiết lập & theo dõi ngân sách
│   │   └── BudgetViewModel.java         // ViewModel quản lý ngân sách
│   └── statistics
│       ├── StatisticsFragment.java      // Thống kê tuần/tháng & Xuất file
│       └── StatisticsViewModel.java     // ViewModel thống kê & xuất báo cáo
└── utils
    ├── DateUtils.java                   // Định dạng và tính toán ngày/tuần/tháng
    ├── CurrencyUtils.java               // Định dạng và chuyển đổi tiền tệ
    ├── ValidationUtils.java             // Kiểm tra dữ liệu đầu vào
    ├── SessionManager.java              // Lưu trạng thái đăng nhập (SharedPreferences)
    └── ExportUtils.java                 // Hỗ trợ xuất file CSV và Excel
```

---

## 4. Sơ đồ ERD (Entity Relationship Diagram)

```mermaid
erDiagram
    USERS ||--o{ TRANSACTIONS : "thực hiện"
    USERS ||--o{ BUDGETS : "thiết lập"
    CATEGORIES ||--o{ TRANSACTIONS : "phân loại"

    USERS {
        int user_id PK
        string username
        string email
        string password_hash
        string created_at
    }

    CATEGORIES {
        int category_id PK
        string name
        string type "INCOME hoặc EXPENSE"
        string icon_name
    }

    TRANSACTIONS {
        int transaction_id PK
        int user_id FK
        int category_id FK
        double amount
        string note
        string transaction_date "yyyy-MM-dd"
    }

    BUDGETS {
        int budget_id PK
        int user_id FK
        string month_year "yyyy-MM"
        double limit_amount
    }
```

---

## 5. Kiến trúc MVVM trong dự án
Mô hình **MVVM (Model - View - ViewModel)** tách biệt hoàn toàn giao diện và logic nghiệp vụ:
1. **Model (`data/model`, `data/local`, `data/repository`):**
   * Chịu trách nhiệm lưu trữ, truy xuất dữ liệu từ SQLite thông qua `DatabaseHelper`.
   * Các lớp `Repository` đóng vai trò là nguồn dữ liệu duy nhất (Single Source of Truth), cung cấp dữ liệu sạch cho ViewModel.
2. **ViewModel (`ui/.../*ViewModel.java`):**
   * Kế thừa từ `AndroidViewModel` hoặc `ViewModel`.
   * Chứa logic xử lý nghiệp vụ (tính tổng chi, kiểm tra vượt ngân sách, chuẩn bị dữ liệu xuất file).
   * Sử dụng `MutableLiveData` và `LiveData` để giữ trạng thái dữ liệu và thông báo cho View mỗi khi dữ liệu thay đổi. Không giữ tham chiếu trực tiếp đến `Activity` hay `Fragment` để tránh rò rỉ bộ nhớ (Memory Leak).
3. **View (`Activity`, `Fragment`, `Adapter`, `XML Layout`):**
   * Chỉ chịu trách nhiệm hiển thị giao diện và lắng nghe sự kiện người dùng (click nút, nhập liệu).
   * Đăng ký quan sát (`observe`) các `LiveData` từ ViewModel để tự động cập nhật giao diện khi dữ liệu thay đổi.

---

## 6. Thư viện sử dụng
* **AndroidX Core & AppCompat:** Hỗ trợ giao diện và tính tương thích ngược trên các phiên bản Android.
* **Material Components for Android:** Thiết kế giao diện hiện đại (BottomNavigationView, FloatingActionButton, TextInputLayout, CardView).
* **AndroidX Lifecycle (ViewModel & LiveData):** Triển khai chuẩn mô hình MVVM.
* **MPAndroidChart:** Vẽ biểu đồ tròn (PieChart) và biểu đồ cột (BarChart) cho chức năng thống kê theo tuần/tháng.
* **OpenCSV:** Xuất dữ liệu giao dịch ra định dạng tệp `.csv` nhanh chóng, nhẹ nhàng.
* **Apache POI (poi-ooxml):** Xuất báo cáo định dạng tệp Excel (`.xlsx`) có định dạng cột và tiêu đề.
* **JUnit:** Hỗ trợ kiểm thử đơn vị (Unit Test) cho các hàm tiện ích (định dạng tiền tệ, ngày tháng).