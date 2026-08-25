# Java Webshop

A full-stack food ordering web application built with Java Spring Boot (backend) and vanilla HTML/CSS/JavaScript (frontend). Users can browse a menu, add items to a cart, and place orders with an estimated delivery time.

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2, JDBC |
| Frontend | HTML, CSS, Vanilla JavaScript |
| Database | SQLite |
| Build Tool | Maven |

---

## ✨ Features

- Browse restaurant menu items
- Add/remove items from cart
- Place an order with name and delivery address
- Get an estimated delivery time based on location

---

## 📁 Project Structure

```
JavaBasedWebshop/
│
├── src/main/
│   ├── java/com/tomato/
│   │   ├── Main.java                  # Spring Boot entry point
│   │   ├── MenuController.java        # REST endpoint: GET /api/menu
│   │   ├── OrderController.java       # REST endpoint: POST /api/orders
│   │   └── models/                    # DTOs and data models
│   │
│   └── resources/
│       ├── static/
│       │   └── index.html             # Frontend (SPA)
│       └── application.properties     # App config
│
├── webshop.db                         # SQLite database
├── pom.xml                            # Maven dependencies
├── app.md                             # Architecture deep-dive
└── README.md
```

---

## ⚙️ Prerequisites

Make sure you have the following installed:

- [Java 17+](https://adoptium.net/)
- [Maven 3.6+](https://maven.apache.org/install.html)

Check your versions:
```bash
java -version
mvn -version
```

---

## 🚀 Setup & Running Locally

### 1. Clone the repository
```bash
git clone https://github.com/skrpf/JavaBasedWebshop.git
cd JavaBasedWebshop
```

### 2. Build the project
```bash
mvn clean install
```

### 3. Run the app
```bash
mvn spring-boot:run
```

### 4. Open in browser
```
http://localhost:8080
```

The SQLite database (`webshop.db`) is included in the repo and already has menu data seeded — no extra setup needed.

---

## 🔌 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/menu` | Returns all menu items |
| POST | `/api/orders` | Places a new order |

### POST `/api/orders` — Request Body
```json
{
  "name": "John",
  "address": "IIT",
  "total": 450
}
```

### POST `/api/orders` — Response
```json
{
  "eta": "15 Minutes"
}
```

---

## 🏗️ Architecture

For a detailed breakdown of how the 3-tier architecture works and the full request lifecycle, see [app.md](./app.md).

---

## ⚠️ Limitations

- SQLite does not handle concurrent writes well — this app is intended for **local/demo use only**, not production deployment.
- Delivery ETA is estimated based on address keywords, not real geolocation.

---

## 🔮 Future Improvements

- Migrate to PostgreSQL + Spring Data JPA
- Replace browser `alert()` with a styled order confirmation UI
- Add user authentication
- Add unit and integration tests
