# 🐍 Snake Game — JavaFX & MySQL# 🐍 Snake Game — JavaFX & MySQL

Game Rắn Săn Mồi phát triển bằng **JavaFX** và **Scene Builder**, hỗ trợ đồ họa sprite tùy chỉnh, cơ chế thi đấu luân phiên 5 người chơi theo từng ván và lưu trữ bảng xếp hạng Top 5 qua **MySQL** (kèm chế độ dự phòng offline).

---

## ✨ Tính năng nổi bật

- **Đồ họa & Hoạt ảnh trực quan:**
  - Sử dụng bộ ảnh riêng cho đầu rắn (`facesnake.png`), thân rắn (`thansnake.png`) và mồi trứng (`eggsnake.png`).
  - Tự động xoay góc `ImageView` theo 4 hướng di chuyển cho cả đầu và từng đốt thân rắn.
  - Hiệu ứng chữ nổi `+10` mỗi khi rắn ăn mồi.
- **3 mức độ khó linh hoạt:** `Dễ`, `Trung bình`, `Khó` (tương ứng với tốc độ di chuyển tăng dần).
- **Chế độ chơi theo lượt 5 người (`Player 1` → `Player 5`):**
  - Tự động luân chuyển lượt chơi từ `Player 1` đến `Player 5` trong mỗi ván (`V1`, `V2`, ...).
  - Sau khi `Player 5` hoàn thành, hệ thống tổng kết người đạt điểm cao nhất ván và chuyển sang ván mới.
- **Bảng xếp hạng Top 5 thông minh:**
  - Tự động ẩn khi ở màn hình chờ hoặc đang trong lượt chơi để tránh xao nhãng, chỉ hiển thị sau khi kết thúc lượt.
  - Lưu giữ lịch sử xuyên suốt các ván đấu (`V1`, `V2`, ...) để so sánh kỷ lục tổng hợp.
  - Hỗ trợ lưu điểm vào cơ sở dữ liệu **MySQL** qua JDBC và tự động chuyển sang lưu trên bộ nhớ tạm (offline) nếu chưa kết nối database.

---

## 📂 Cấu trúc thư mục

```text
demo/
├── .mvn/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/gamehub/snakegame/
│       │       ├── DatabaseConnection.java   # Kết nối cơ sở dữ liệu MySQL
│       │       ├── Direction.java            # Enum định nghĩa 4 hướng di chuyển
│       │       ├── Launcher.java             # Điểm khởi chạy ứng dụng JavaFX
│       │       ├── ScoreDAO.java             # Quản lý phiên chơi, lượt Player và lưu điểm
│       │       ├── SnakeController.java      # Điều khiển giao diện FXML, sự kiện phím và render
│       │       ├── Snakegame.java            # Lớp Application chính của JavaFX
│       │       └── SnakeModel.java           # Xử lý logic lưới 25x25, va chạm và điểm số
│       └── resources/
│           └── com/gamehub/snakegame/
│               ├── images/
│               │   ├── eggsnake.png          # Ảnh mồi (trứng)
│               │   ├── facesnake.png         # Ảnh đầu rắn
│               │   └── thansnake.png         # Ảnh thân rắn
│               └── snakegame.fxml            # Giao diện thiết kế bằng Scene Builder
├── pom.xml                                   # Cấu hình thư viện Maven & JavaFX
└── README.md
🛠️ Công nghệ sử dụngNgôn ngữ: Java (JDK 17+)Giao diện: JavaFX & Scene Builder (FXML)Quản lý thư viện: MavenCơ sở dữ liệu: MySQL (JDBC)🚀 Hướng dẫn cài đặt & chạy dự án1. Clone kho lưu trữBashgit clone [https://github.com/phamngocthe99/snakenew.git](https://github.com/phamngocthe99/snakenew.git)
cd snakenew
2. Cấu hình MySQL (Tùy chọn)Nếu muốn lưu điểm vào MySQL, tạo bảng scores trong database của bạn và cập nhật thông tin kết nối trong DatabaseConnection.java:SQLCREATE TABLE scores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    game_code VARCHAR(50) NOT NULL,
    score INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
(Nếu không bật MySQL, game vẫn hoạt động bình thường với bảng xếp hạng phiên chơi hiện tại).3. Chạy ứng dụngMở dự án bằng IntelliJ IDEA, chờ Maven tải xong các thư viện trong pom.xml.Mở file src/main/java/com/gamehub/snakegame/Launcher.java và nhấn Run Launcher.main() (hoặc chạy lệnh ./mvnw javafx:run trên Terminal).🎮 Phím điều khiểnPhímChức năng↑ ↓ ← → hoặc W A S DĐiều khiển hướng di chuyển của rắnSpace / EnterBắt đầu chơi / Sang lượt tiếp theo / Ván mớiPTạm dừng / Tiếp tục trò chơi

Game Rắn Săn Mồi phát triển bằng **JavaFX** và **Scene Builder**, hỗ trợ đồ họa sprite tùy chỉnh, cơ chế thi đấu luân phiên 5 người chơi theo từng ván và lưu trữ bảng xếp hạng Top 5 qua **MySQL** (kèm chế độ dự phòng offline).

---

## ✨ Tính năng nổi bật

- **Đồ họa & Hoạt ảnh trực quan:**
  - Sử dụng bộ ảnh riêng cho đầu rắn (`facesnake.png`), thân rắn (`thansnake.png`) và mồi trứng (`eggsnake.png`).
  - Tự động xoay góc `ImageView` theo 4 hướng di chuyển cho cả đầu và từng đốt thân rắn.
  - Hiệu ứng chữ nổi `+10` mỗi khi rắn ăn mồi.
- **3 mức độ khó linh hoạt:** `Dễ`, `Trung bình`, `Khó` (tương ứng với tốc độ di chuyển tăng dần).
- **Chế độ chơi theo lượt 5 người (`Player 1` → `Player 5`):**
  - Tự động luân chuyển lượt chơi từ `Player 1` đến `Player 5` trong mỗi ván (`V1`, `V2`, ...).
  - Sau khi `Player 5` hoàn thành, hệ thống tổng kết người đạt điểm cao nhất ván và chuyển sang ván mới.
- **Bảng xếp hạng Top 5 thông minh:**
  - Tự động ẩn khi ở màn hình chờ hoặc đang trong lượt chơi để tránh xao nhãng, chỉ hiển thị sau khi kết thúc lượt.
  - Lưu giữ lịch sử xuyên suốt các ván đấu (`V1`, `V2`, ...) để so sánh kỷ lục tổng hợp.
  - Hỗ trợ lưu điểm vào cơ sở dữ liệu **MySQL** qua JDBC và tự động chuyển sang lưu trên bộ nhớ tạm (offline) nếu chưa kết nối database.

---

## 📂 Cấu trúc thư mục

```text
demo/
├── .mvn/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/gamehub/snakegame/
│       │       ├── DatabaseConnection.java   # Kết nối cơ sở dữ liệu MySQL
│       │       ├── Direction.java            # Enum định nghĩa 4 hướng di chuyển
│       │       ├── Launcher.java             # Điểm khởi chạy ứng dụng JavaFX
│       │       ├── ScoreDAO.java             # Quản lý phiên chơi, lượt Player và lưu điểm
│       │       ├── SnakeController.java      # Điều khiển giao diện FXML, sự kiện phím và render
│       │       ├── Snakegame.java            # Lớp Application chính của JavaFX
│       │       └── SnakeModel.java           # Xử lý logic lưới 25x25, va chạm và điểm số
│       └── resources/
│           └── com/gamehub/snakegame/
│               ├── images/
│               │   ├── eggsnake.png          # Ảnh mồi (trứng)
│               │   ├── facesnake.png         # Ảnh đầu rắn
│               │   └── thansnake.png         # Ảnh thân rắn
│               └── snakegame.fxml            # Giao diện thiết kế bằng Scene Builder
├── pom.xml                                   # Cấu hình thư viện Maven & JavaFX
└── README.md
🛠️ Công nghệ sử dụngNgôn ngữ: Java (JDK 17+)Giao diện: JavaFX & Scene Builder (FXML)Quản lý thư viện: MavenCơ sở dữ liệu: MySQL (JDBC)🚀 Hướng dẫn cài đặt & chạy dự án1. Clone kho lưu trữBashgit clone [https://github.com/phamngocthe99/snakenew.git](https://github.com/phamngocthe99/snakenew.git)
cd snakenew
2. Cấu hình MySQL (Tùy chọn)Nếu muốn lưu điểm vào MySQL, tạo bảng scores trong database của bạn và cập nhật thông tin kết nối trong DatabaseConnection.java:SQLCREATE TABLE scores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    game_code VARCHAR(50) NOT NULL,
    score INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
(Nếu không bật MySQL, game vẫn hoạt động bình thường với bảng xếp hạng phiên chơi hiện tại).3.
 Chạy ứng dụng Mở dự án bằng IntelliJ IDEA, chờ Maven tải xong các thư viện trong pom.xml.Mở file src/main/java/com/gamehub/snakegame/Launcher.java và nhấn Run Launcher.main() (hoặc chạy lệnh ./mvnw javafx:run trên Terminal).
🎮 Phím điều khiểnPhímChức năng↑ ↓ ← → hoặc W A S D
Điều khiển hướng di chuyển của rắn Space / Enter Bắt đầu chơi / Sang lượt tiếp theo / Ván mới P Tạm dừng / Tiếp tục trò chơi
