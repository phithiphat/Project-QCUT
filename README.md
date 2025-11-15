# QCut: แพลตฟอร์มจองคิวร้านตัดผม (Backend API)

"QCut" คือระบบ Backend API สำหรับแพลตฟอร์มจองคิวร้านตัดผม สร้างขึ้นเพื่อแก้ปัญหาการจัดการคิว เชื่อมต่อลูกค้า, ช่างตัดผม และเจ้าของร้านเข้าด้วยกัน

## ปัญหาที่แก้ไข (Problem Statement)
ปัจจุบันร้านตัดผมจำนวนมากยังใช้การจองผ่าน Line หรือโทรศัพท์ ทำให้การจัดการคิวซับซ้อน, ข้อมูลตกหล่น, และลูกค้าไม่เห็นภาพรวมว่าเวลาไหนว่างบ้าง โปรเจกต์นี้จะช่วยให้ร้านค้ามีระบบจัดการการจองที่เป็นระบบ และลูกค้าสามารถจองบริการได้เอง 24 ชั่วโมง

## Tech Stack
*   **Framework:** Spring Boot (Web, Data JPA, Security)
*   **Language:** Java 17
*   **Database:** PostgreSQL 15
*   **Authentication:** JWT (JSON Web Token)
*   **Build Tool:** Maven

## Features (ฟีเจอร์หลัก)
*   **ระบบยืนยันตัวตน:** Login/Register สำหรับลูกค้าและเจ้าของร้าน (ผ่าน Spring Security)
*   **ระบบจองคิว:** ลูกค้าสามารถเลือก ช่าง, บริการ และ ช่วงเวลาที่ว่าง (Time Slot) ได้
*   **ระบบค้นหา:** ค้นหาช่องเวลาว่างของช่างแต่ละคนแบบ Real-time
*   **ระบบจัดการคิว (Dashboard):** ช่าง/เจ้าของร้าน สามารถ ยืนยัน(Confirm), ปฏิเสธ(Reject) คิว และ บล็อกเวลา(Block Time) ของตัวเองได้
*   **ระบบจัดการร้าน:** เจ้าของร้านสามารถ เพิ่ม/ลบ/แก้ไข บริการ และ ช่างตัดผม ในร้านของตนเองได้

## Project Structure
*   **Backend (Spring Boot):**
    *   `src/main/java/com/example/demo/`: Core Java source code.
        *   `controller/`: REST API endpoints (Auth, Services, Barbers, Bookings, TimeSlots).
        *   `model/`: JPA Entities (User, Role, Service, Barber, TimeSlot, Booking, BookingStatus).
        *   `repository/`: Spring Data JPA repositories.
        *   `service/`: Business logic.
        *   `config/`: Spring Security and JWT configuration.
        *   `dto/`: Data Transfer Objects for requests/responses.
    *   `src/main/resources/`: Application properties and static resources.
    *   `pom.xml`: Maven project configuration and dependencies.
*   **Frontend (React - Planned):**
    *   `frontend/`: React application source code (will be created).

## Setup and Run Instructions

### Prerequisites
*   Java Development Kit (JDK) 17
*   Maven
*   PostgreSQL 15
*   (For Frontend) Node.js and npm/yarn

### Backend Setup

1.  **Clone the repository:**
    ```bash
    git clone <repository_url>
    cd <project_directory>
    ```
2.  **Database Configuration:**
    *   Ensure PostgreSQL 15 is running.
    *   Create a new database (e.g., `qcut_db`).
    *   Update `src/main/resources/application.properties` with your PostgreSQL credentials:
        ```properties
        spring.datasource.url=jdbc:postgresql://localhost:5432/qcut_db
        spring.datasource.username=your_username
        spring.datasource.password=your_password
        spring.jpa.hibernate.ddl-auto=update
        spring.jpa.show-sql=true
        jwt.secret=your_jwt_secret_key_replace_with_a_stronger_one
        jwt.expiration=3600000
        ```
3.  **Run the Backend:**
    ```bash
    ./mvnw spring-boot:run
    ```
    The backend API will be accessible at `http://localhost:8080`.

### Frontend Setup (Planned)

1.  **Navigate to the frontend directory:**
    ```bash
    cd frontend
    ```
2.  **Install dependencies:**
    ```bash
    npm install
    # or yarn install
    ```
3.  **Run the Frontend:**
    ```bash
    npm start
    # or yarn start
    ```
    The frontend application will typically open in your browser at `http://localhost:3000`.

## API Endpoints (Backend)

### Authentication
*   `POST /api/auth/register`: Register a new user.
*   `POST /api/auth/login`: Authenticate user and get JWT token.

### Services (Requires `SHOP_OWNER` role for POST, PUT, DELETE)
*   `GET /api/services`: Get all services.
*   `GET /api/services/{id}`: Get service by ID.
*   `POST /api/services`: Create a new service.
*   `PUT /api/services/{id}`: Update an existing service.
*   `DELETE /api/services/{id}`: Delete a service.

### Barbers (Requires `SHOP_OWNER` role for POST, PUT, DELETE)
*   `GET /api/barbers`: Get all barbers.
*   `GET /api/barbers/{id}`: Get barber by ID.
*   `POST /api/barbers`: Create a new barber.
*   `PUT /api/barbers/{id}`: Update an existing barber.
*   `DELETE /api/barbers/{id}`: Delete a barber.

### Time Slots (Requires `SHOP_OWNER` or `BARBER` role for POST, PUT, DELETE, and availability update)
*   `GET /api/time-slots`: Get all time slots.
*   `GET /api/time-slots/{id}`: Get time slot by ID.
*   `POST /api/time-slots`: Create a new time slot.
*   `PUT /api/time-slots/{id}`: Update an existing time slot.
*   `DELETE /api/time-slots/{id}`: Delete a time slot.
*   `GET /api/time-slots/search`: Search for available time slots.
    *   Parameters: `barberId`, `startTime`, `endTime`
*   `PUT /api/time-slots/{id}/availability`: Update time slot availability (block/unblock).
    *   Parameter: `isAvailable` (boolean)

### Bookings (Requires `CUSTOMER` role for POST, `SHOP_OWNER` or `BARBER` for status update)
*   `GET /api/bookings`: Get all bookings.
*   `GET /api/bookings/{id}`: Get booking by ID.
*   `POST /api/bookings`: Create a new booking.
    *   Parameters: `barberId`, `serviceId`, `timeSlotId`
*   `PUT /api/bookings/{id}/status`: Update booking status.
    *   Parameter: `status` (PENDING, CONFIRMED, REJECTED, COMPLETED, CANCELLED)
