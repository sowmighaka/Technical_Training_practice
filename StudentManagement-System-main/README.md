# Student Management System

A full-stack web application to manage student records using React.js (frontend) and Spring Boot (backend) with MySQL as the database.

---

## Technologies Used

| Layer     | Technology              |
|-----------|-------------------------|
| Frontend  | React.js + Vite         |
| Backend   | Java 17 + Spring Boot 3 |
| Database  | MySQL 8                 |
| ORM       | Spring Data JPA         |
| API Test  | Postman                 |

---

## Folder Structure

```
StudentManagementSystem/
├── backend/
│   └── student-backend/
│       ├── src/main/java/com/example/student/
│       │   ├── controller/StudentController.java
│       │   ├── service/StudentService.java
│       │   ├── repository/StudentRepository.java
│       │   ├── model/Student.java
│       │   ├── exception/StudentNotFoundException.java
│       │   ├── exception/GlobalExceptionHandler.java
│       │   └── StudentApplication.java
│       ├── src/main/resources/application.properties
│       └── pom.xml
└── frontend/
    └── student-frontend/
        ├── src/
        │   ├── components/
        │   │   ├── StudentForm.jsx
        │   │   ├── StudentList.jsx
        │   │   └── StudentSearch.jsx
        │   ├── App.jsx
        │   └── main.jsx
        ├── index.html
        ├── vite.config.js
        └── package.json
```

---

## MySQL Database Setup

1. Open MySQL Workbench or MySQL CLI.
2. Run the following command to create the database:

```sql
CREATE DATABASE student_management;
```

3. Open `backend/student-backend/src/main/resources/application.properties`.
4. Replace `<YOUR_MYSQL_PASSWORD>` with your actual MySQL root password.

JPA will automatically create the `students` table on first run (`ddl-auto=update`).

---

## Backend – Run Instructions

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL running on port 3306

### Steps

```bash
cd StudentManagementSystem/backend/student-backend
mvn spring-boot:run
```

Backend starts at: http://localhost:8080

---

## Frontend – Run Instructions

### Prerequisites
- Node.js 18+
- npm

### Steps

```bash
cd StudentManagementSystem/frontend/student-frontend
npm install
npm run dev
```

Frontend starts at: http://localhost:5173

---

## API Endpoints

### Add Student
- **POST** `/students`
- Body:
```json
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "department": "Computer Science",
  "year": 2,
  "phone": "9876543210"
}
```

### Get All Students
- **GET** `/students`

### Get Student by ID
- **GET** `/students/1`

### Update Student
- **PUT** `/students/1`
- Body:
```json
{
  "name": "Alice Smith",
  "email": "alice.smith@example.com",
  "department": "Computer Science",
  "year": 3,
  "phone": "9876543210"
}
```

### Delete Student
- **DELETE** `/students/1`

### Search by Name
- **GET** `/students/search?name=alice`

### Filter by Department
- **GET** `/students/department/Computer Science`

---

## Postman Testing Instructions

1. Open Postman and create a new Collection named `Student Management`.
2. Add requests for each endpoint listed above.
3. For POST and PUT requests:
   - Set method to POST or PUT.
   - Go to **Body** → select **raw** → choose **JSON**.
   - Paste the sample JSON body.
4. Click **Send** and verify the response.

### Expected Status Codes

| Operation | Status Code        |
|-----------|--------------------|
| POST      | 201 Created        |
| GET       | 200 OK             |
| PUT       | 200 OK             |
| DELETE    | 204 No Content     |
| Not Found | 404 Not Found      |

---

## Running Both Applications

Open **two separate terminals**:

**Terminal 1 – Backend:**
```bash
cd StudentManagementSystem/backend/student-backend
mvn spring-boot:run
```

**Terminal 2 – Frontend:**
```bash
cd StudentManagementSystem/frontend/student-frontend
npm install
npm run dev
```

Then open your browser at: **http://localhost:5173**
