# LỘ TRÌNH THỰC HIỆN DỰ ÁN MTEXPENSE (2 TUẦN)

Tài liệu này hướng dẫn chi tiết công việc từng ngày trong 14 ngày, bao gồm các lớp (Class) cần tạo và gợi ý tên các hàm (Method) cùng nhiệm vụ của chúng.

---

## TUẦN 1: NỀN TẢNG, CƠ SỞ DỮ LIỆU & CHỨC NĂNG CỐT LÕI

### Ngày 1: Khởi tạo dự án & Xây dựng các lớp Tiện ích (Utils)
**Mục tiêu:** Thiết lập môi trường phát triển, tạo cấu trúc package và xây dựng các hàm dùng chung cho định dạng ngày, tiền tệ, kiểm tra dữ liệu.

* **Class `DateUtils` (`utils/DateUtils.java`):**
  * `formatDateForDisplay(String dbDate)`: Chuyển chuỗi ngày từ DB (`yyyy-MM-dd`) sang định dạng hiển thị (`dd/MM/yyyy`).
  * `formatDateForDb(Date date)`: Chuyển đối tượng `Date` sang chuỗi chuẩn DB (`yyyy-MM-dd`).
  * `getCurrentDateForDb()`: Lấy ngày hiện tại theo chuẩn `yyyy-MM-dd`.
  * `getCurrentMonthYear()`: Lấy tháng và năm hiện tại (`yyyy-MM`) để truy vấn ngân sách.
  * `getStartAndEndOfWeek(Date date)`: Trả về mảng 2 chuỗi ngày (ngày đầu tuần và ngày cuối tuần) để phục vụ thống kê tuần.
  * `getStartAndEndOfMonth(int month, int year)`: Trả về ngày đầu tháng và cuối tháng để phục vụ thống kê tháng.
* **Class `CurrencyUtils` (`utils/CurrencyUtils.java`):**
  * `formatVND(double amount)`: Định dạng số tiền sang chuỗi có dấu phân cách hàng nghìn và hậu tố `VNĐ` (hoặc `₫`).
  * `parseCurrencyToDouble(String formattedAmount)`: Loại bỏ ký tự định dạng để chuyển chuỗi người dùng nhập về kiểu `double`.
* **Class `ValidationUtils` (`utils/ValidationUtils.java`):**
  * `isValidEmail(String email)`: Kiểm tra định dạng email hợp lệ.
  * `isValidPassword(String password)`: Kiểm tra độ dài mật khẩu (tối thiểu 6 ký tự).
  * `isValidAmount(String amountStr)`: Kiểm tra số tiền nhập vào có lớn hơn 0 và đúng định dạng số hay không.
* **Class `SessionManager` (`utils/SessionManager.java`):**
  * `saveUserSession(int userId, String username)`: Lưu thông tin người dùng đang đăng nhập vào `SharedPreferences`.
  * `getCurrentUserId()`: Lấy ID của người dùng hiện tại.
  * `isLoggedIn()`: Kiểm tra xem người dùng đã đăng nhập chưa.
  * `clearSession()`: Xóa dữ liệu phiên khi người dùng đăng xuất.

---

### Ngày 2: Xây dựng tầng Model (Entities)
**Mục tiêu:** Tạo các lớp đối tượng ánh xạ trực tiếp với các bảng trong cơ sở dữ liệu SQLite.

* **Class `User` (`data/model/User.java`):**
  * Khai báo thuộc tính: `userId`, `username`, `email`, `passwordHash`, `createdAt`.
  * Tạo Constructor (rỗng và đầy đủ tham số) cùng các hàm `getter` và `setter`.
* **Class `Category` (`data/model/Category.java`):**
  * Khai báo thuộc tính: `categoryId`, `name`, `type` (INCOME/EXPENSE), `iconName`.
  * Tạo Constructor, `getter`, `setter` và ghi đè `toString()` (hữu ích khi hiển thị trên Spinner).
* **Class `Transaction` (`data/model/Transaction.java`):**
  * Khai báo thuộc tính: `transactionId`, `userId`, `categoryId`, `categoryName` (dùng để hiển thị khi JOIN bảng), `categoryType`, `amount`, `note`, `transactionDate`.
  * Tạo Constructor, `getter` và `setter`.
* **Class `Budget` (`data/model/Budget.java`):**
  * Khai báo thuộc tính: `budgetId`, `userId`, `monthYear`, `limitAmount`.
  * Tạo Constructor, `getter` và `setter`.

---

### Ngày 3: Xây dựng Cơ sở dữ liệu SQLite
**Mục tiêu:** Khởi tạo các bảng, khóa ngoại và dữ liệu danh mục mặc định.

* **Class `DatabaseHelper` (`data/local/DatabaseHelper.java` - kế thừa `SQLiteOpenHelper`):**
  * Khai báo các hằng số: `DATABASE_NAME`, `DATABASE_VERSION`, tên các bảng và tên các cột.
  * `getInstance(Context context)`: Áp dụng Singleton Pattern để đảm bảo chỉ có một kết nối DB duy nhất trong ứng dụng.
  * `onCreate(SQLiteDatabase db)`: Thực thi các câu lệnh SQL `CREATE TABLE` cho 4 bảng (`users`, `categories`, `transactions`, `budgets`). Gọi hàm khởi tạo danh mục mẫu.
  * `onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)`: Xử lý cập nhật phiên bản cơ sở dữ liệu.
  * `seedDefaultCategories(SQLiteDatabase db)`: Chèn sẵn các danh mục cơ bản (Ví dụ: Ăn uống, Di chuyển, Nhà cửa, Giải trí cho Chi; Lương, Thưởng cho Thu).

---

### Ngày 4: Xây dựng tầng Repository
**Mục tiêu:** Viết các hàm truy vấn CRUD (Thêm, Đọc, Sửa, Xóa) làm cầu nối giữa SQLite và ViewModel.

* **Class `UserRepository` (`data/repository/UserRepository.java`):**
  * `registerUser(User user)`: Thêm người dùng mới vào bảng `users` (trả về `long` là ID mới hoặc `-1` nếu lỗi).
  * `loginUser(String email, String passwordHash)`: Kiểm tra thông tin đăng nhập, trả về đối tượng `User` nếu đúng.
  * `isEmailExists(String email)`: Kiểm tra email đã tồn tại trong DB chưa.
* **Class `CategoryRepository` (`data/repository/CategoryRepository.java`):**
  * `getAllCategories()`: Lấy toàn bộ danh mục.
  * `getCategoriesByType(String type)`: Lấy danh mục theo loại `INCOME` hoặc `EXPENSE`.
* **Class `TransactionRepository` (`data/repository/TransactionRepository.java`):**
  * `insertTransaction(Transaction transaction)`: Thêm khoản thu/chi mới.
  * `updateTransaction(Transaction transaction)`: Cập nhật khoản thu/chi theo `transactionId`.
  * `deleteTransaction(int transactionId)`: Xóa khoản thu/chi.
  * `getTransactionsByUser(int userId)`: Lấy toàn bộ giao dịch của người dùng (JOIN với bảng `categories` để lấy tên và loại danh mục).
  * `getTransactionsByDateRange(int userId, String startDate, String endDate)`: Lọc giao dịch theo khoảng ngày (dùng cho thống kê tuần/tháng và xuất báo cáo).
  * `getTotalAmountByTypeAndRange(int userId, String type, String startDate, String endDate)`: Tính tổng thu hoặc tổng chi trong một khoảng thời gian.
* **Class `BudgetRepository` (`data/repository/BudgetRepository.java`):**
  * `setOrUpdateBudget(Budget budget)`: Thiết lập hoặc cập nhật hạn mức cho một tháng cụ thể.
  * `getBudgetByMonth(int userId, String monthYear)`: Lấy hạn mức ngân sách của người dùng theo tháng.

---

### Ngày 5: Chức năng Đăng ký & Đăng nhập
**Mục tiêu:** Hoàn thiện luồng xác thực người dùng theo mô hình MVVM.

* **Class `AuthViewModel` (`ui/auth/AuthViewModel.java`):**
  * Khai báo `MutableLiveData<Boolean> loginSuccess`, `registerSuccess`, `MutableLiveData<String> errorMessage`.
  * `login(String email, String password)`: Gọi `ValidationUtils`, băm mật khẩu (ví dụ MD5/SHA-256), gọi `UserRepository.loginUser()`, lưu phiên bằng `SessionManager` và cập nhật `LiveData`.
  * `register(String username, String email, String password, String confirmPassword)`: Kiểm tra hợp lệ, kiểm tra trùng email, gọi `UserRepository.registerUser()`.
  * `hashPassword(String password)`: Hàm phụ trợ mã hóa mật khẩu trước khi lưu/so sánh.
* **Class `LoginActivity` (`ui/auth/LoginActivity.java`):**
  * `initViews()`: Ánh xạ các thành phần giao diện.
  * `setupObservers()`: Lắng nghe `LiveData` từ `AuthViewModel` để chuyển sang `MainActivity` hoặc hiện thông báo lỗi.
  * `handleLoginClick()`: Lấy dữ liệu từ EditText và gọi `authViewModel.login()`.
* **Class `RegisterActivity` (`ui/auth/RegisterActivity.java`):**
  * `initViews()`, `setupObservers()`, `handleRegisterClick()`: Tương tự `LoginActivity`.

---

### Ngày 6: Màn hình chính & Danh sách giao dịch
**Mục tiêu:** Xây dựng khung điều hướng chính và hiển thị danh sách các khoản thu/chi.

* **Class `MainActivity` (`ui/main/MainActivity.java`):**
  * `setupBottomNavigation()`: Cấu hình chuyển đổi giữa các Fragment (`HomeFragment`, `TransactionListFragment`, `BudgetFragment`, `StatisticsFragment`).
  * `loadFragment(Fragment fragment)`: Thay thế Fragment trong `FrameLayout`.
* **Class `TransactionViewModel` (`ui/transaction/TransactionViewModel.java`):**
  * Khai báo `LiveData<List<Transaction>> transactionList`, `LiveData<Double> totalIncome`, `LiveData<Double> totalExpense`.
  * `loadTransactions(int userId)`: Lấy danh sách giao dịch từ `TransactionRepository` và tính toán tổng thu/chi.
  * `deleteTransaction(int transactionId, int userId)`: Xóa giao dịch và gọi lại `loadTransactions()` để làm mới UI.
* **Class `TransactionAdapter` (`ui/transaction/TransactionAdapter.java`):**
  * `setTransactions(List<Transaction> list)`: Cập nhật dữ liệu cho RecyclerView.
  * `onBindViewHolder(...)`: Hiển thị tên danh mục, ghi chú, ngày (dùng `DateUtils`), số tiền (dùng `CurrencyUtils`, tô màu xanh cho Thu và đỏ cho Chi).
  * Định nghĩa interface `OnTransactionClickListener` với 2 hàm `onEditClick(Transaction t)` và `onDeleteClick(Transaction t)`.
* **Class `TransactionListFragment` (`ui/transaction/TransactionListFragment.java`):**
  * `setupRecyclerView()`: Gắn Adapter và LayoutManager.
  * `observeViewModel()`: Lắng nghe danh sách giao dịch và cập nhật lên Adapter.

---

### Ngày 7: Chức năng Thêm / Sửa / Xóa giao dịch
**Mục tiêu:** Cho phép người dùng nhập liệu giao dịch mới hoặc chỉnh sửa giao dịch cũ.

* **Class `AddEditTransactionActivity` (`ui/transaction/AddEditTransactionActivity.java`):**
  * `checkEditMode()`: Kiểm tra Intent xem đang ở chế độ Thêm mới hay Sửa giao dịch (nếu sửa thì đổ dữ liệu cũ lên các ô nhập).
  * `setupCategorySpinner(String type)`: Tải danh sách danh mục tương ứng khi người dùng chọn RadioButton Thu hoặc Chi.
  * `showDatePickerDialog()`: Mở lịch chọn ngày và hiển thị theo định dạng `dd/MM/yyyy`.
  * `handleSaveTransaction()`: Kiểm tra dữ liệu bằng `ValidationUtils`, tạo đối tượng `Transaction` và gọi `TransactionViewModel.saveTransaction()`.
* **Cập nhật `TransactionViewModel`:**
  * `loadCategoriesByType(String type)`: Lấy danh mục cho Spinner.
  * `saveTransaction(Transaction transaction)`: Phân nhánh gọi `insertTransaction` hoặc `updateTransaction` từ Repository.

---

## TUẦN 2: NGÂN SÁCH, THỐNG KÊ, XUẤT BÁO CÁO & ĐÓNG GÓI APK

### Ngày 8: Quản lý Hạn mức Ngân sách tháng
**Mục tiêu:** Cho phép người dùng đặt hạn mức chi tiêu cho tháng hiện tại và theo dõi tiến độ.

* **Class `BudgetViewModel` (`ui/budget/BudgetViewModel.java`):**
  * Khai báo `LiveData<Budget> currentBudget`, `LiveData<Double> currentMonthExpense`, `LiveData<Integer> usagePercentage`.
  * `loadBudgetData(int userId, String monthYear)`: Lấy hạn mức từ `BudgetRepository` và tổng chi tiêu trong tháng từ `TransactionRepository`.
  * `calculateUsagePercentage(double expense, double limit)`: Tính phần trăm ngân sách đã sử dụng.
  * `saveBudgetLimit(int userId, String monthYear, double limitAmount)`: Lưu hạn mức mới và tải lại dữ liệu.
* **Class `BudgetFragment` (`ui/budget/BudgetFragment.java`):**
  * `showSetBudgetDialog()`: Mở hộp thoại cho phép người dùng nhập số tiền hạn mức tháng.
  * `updateProgressBar(int percentage)`: Cập nhật thanh tiến trình (ProgressBar) và đổi màu thanh (Xanh < 70%, Vàng 70-90%, Đỏ > 90%).

---

### Ngày 9: Tích hợp Cảnh báo Ngân sách & Màn hình Tổng quan (Home)
**Mục tiêu:** Hoàn thiện màn hình `HomeFragment` hiển thị số dư ví, thu/chi tháng này và cảnh báo vượt hạn mức.

* **Class `HomeFragment` (`ui/main/HomeFragment.java`):**
  * `observeSummaryData()`: Quan sát tổng thu, tổng chi, số dư hiện tại và trạng thái ngân sách.
  * `checkAndShowBudgetWarning(double expense, double limit)`: Hiển thị banner cảnh báo trên màn hình Home nếu chi tiêu vượt quá 80% hoặc 100% hạn mức tháng.
  * `handleLogoutClick()`: Gọi `SessionManager.clearSession()` và chuyển về `LoginActivity`.

---

### Ngày 10: Logic Thống kê theo Tuần và Tháng
**Mục tiêu:** Xây dựng tầng xử lý dữ liệu thống kê theo khoảng thời gian.

* **Class `StatisticsViewModel` (`ui/statistics/StatisticsViewModel.java`):**
  * Khai báo `LiveData<Double> periodIncome`, `LiveData<Double> periodExpense`, `LiveData<Map<String, Double>> expenseByCategory`.
  * `loadWeeklyStatistics(int userId, Date referenceDate)`: Dùng `DateUtils.getStartAndEndOfWeek()` để lấy dữ liệu giao dịch trong tuần và nhóm tổng chi theo từng danh mục.
  * `loadMonthlyStatistics(int userId, int month, int year)`: Dùng `DateUtils.getStartAndEndOfMonth()` để lấy dữ liệu trong tháng và nhóm tổng chi theo danh mục.
  * `groupTransactionsByCategory(List<Transaction> list)`: Hàm phụ trợ tính tổng số tiền cho từng danh mục để vẽ biểu đồ.

---

### Ngày 11: Giao diện Thống kê & Biểu đồ trực quan
**Mục tiêu:** Tích hợp thư viện `MPAndroidChart` để hiển thị biểu đồ chi tiêu.

* **Class `StatisticsFragment` (`ui/statistics/StatisticsFragment.java`):**
  * `setupFilterTabs()`: Tạo nút chuyển đổi giữa chế độ xem "Theo Tuần" và "Theo Tháng".
  * `setupPieChart(Map<String, Double> categoryData)`: Đổ dữ liệu phân bổ chi tiêu theo danh mục vào biểu đồ tròn (PieChart).
  * `setupBarChart(double income, double expense)`: Hiển thị biểu đồ cột so sánh Tổng Thu và Tổng Chi trong kỳ.
  * `updateSummaryCards(double income, double expense)`: Hiển thị số liệu bằng `CurrencyUtils.formatVND()`.

---

### Ngày 12: Chức năng Xuất báo cáo Excel / CSV
**Mục tiêu:** Cho phép người dùng xuất danh sách giao dịch theo tuần/tháng ra tệp lưu trong bộ nhớ máy.

* **Class `ExportUtils` (`utils/ExportUtils.java`):**
  * `exportToCsv(Context context, List<Transaction> list, String fileName)`: Sử dụng `OpenCSV` để ghi tiêu đề cột (Ngày, Danh mục, Loại, Số tiền, Ghi chú) và dữ liệu ra thư mục `Downloads` hoặc thư mục riêng của ứng dụng.
  * `exportToExcel(Context context, List<Transaction> list, String fileName)`: Sử dụng `Apache POI` tạo Workbook, Sheet, các dòng tiêu đề và dữ liệu, sau đó lưu thành tệp `.xlsx`.
* **Cập nhật `StatisticsViewModel`:**
  * `exportReport(Context context, int userId, String startDate, String endDate, String format)`: Lấy danh sách giao dịch từ Repository và gọi hàm tương ứng trong `ExportUtils`, trả về đường dẫn tệp qua `LiveData<String> exportResult`.
* **Cập nhật `StatisticsFragment`:**
  * `checkStoragePermission()`: Kiểm tra và xin quyền ghi bộ nhớ (nếu chạy trên Android < 10) hoặc sử dụng `MediaStore`/Scoped Storage (Android 10+).
  * `showExportOptionsDialog()`: Cho phép người dùng chọn xuất file `.csv` hoặc `.xlsx`.

---

### Ngày 13: Kiểm thử (Testing) & Tối ưu hóa
**Mục tiêu:** Đảm bảo ứng dụng hoạt động ổn định, không bị crash và đúng nghiệp vụ.

* **Kiểm thử Unit Test:**
  * Tạo lớp `UtilsUnitTest` kiểm tra các hàm trong `DateUtils`, `CurrencyUtils`, `ValidationUtils`.
* **Kiểm thử chức năng (Manual Testing):**
  * Kiểm tra luồng Đăng ký -> Đăng nhập -> Thêm giao dịch -> Sửa -> Xóa.
  * Kiểm tra nhập số tiền âm, bỏ trống trường bắt buộc, nhập sai định dạng email.
  * Kiểm tra tính toán tổng chi khi vượt hạn mức ngân sách.
  * Mở thử tệp `.csv` và `.xlsx` đã xuất bằng ứng dụng Excel/Google Sheets để kiểm tra lỗi font tiếng Việt (đảm bảo dùng chuẩn UTF-8 BOM cho CSV).

---

### Ngày 14: Đóng gói tệp `.apk` & Hoàn thiện dự án
**Mục tiêu:** Xuất bản tệp cài đặt `.apk` và kiểm tra trên thiết bị thực tế.

* **Rà soát cấu hình:**
  * Kiểm tra `AndroidManifest.xml` (đảm bảo đã khai báo đủ các Activity, quyền lưu trữ nếu cần, và đặt `LoginActivity` làm màn hình khởi chạy).
  * Đặt tên ứng dụng (`MTExpense`) và thiết lập biểu tượng (App Icon).
* **Build tệp `.apk`:**
  * Tạo Keystore (nếu xuất bản Release APK) hoặc build Debug APK.
  * Thực hiện lệnh build (qua Android Studio: *Build > Build Bundle(s) / APK(s) > Build APK(s)* hoặc qua Maven `mvn clean package`).
* **Kiểm tra cuối cùng:**
  * Cài đặt tệp `.apk` lên điện thoại Android thật, chạy thử toàn bộ các chức năng cốt lõi để đảm bảo không có lỗi phát sinh.