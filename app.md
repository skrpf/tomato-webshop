# Tomato Webshop Architecture

This document explains how the full-stack Tomato application functions, from the user's browser down to the database.

## The Three Layers (Model-View-Controller)

Our application is built on a modern 3-Tier Architecture:

### 1. The Client (Frontend / View)
* **File:** `src/main/resources/static/index.html`
* **Technologies:** HTML, CSS, Vanilla JavaScript.
* **Role:** This is what the user sees in their browser. It acts as a "Single Page Application" (SPA).
* **How it works:** It stores temporary state (like the shopping `cart` array) in the browser's memory. When it needs data or wants to submit an order, it uses the JavaScript `fetch()` API to send asynchronous HTTP requests over the network to the Backend.

### 2. The Server (Backend / Controller)
* **Files:** `Main.java`, `MenuController.java`, `OrderController.java`, `models/*.java`
* **Technologies:** Java 17, Spring Boot, JDBC.
* **Role:** The "Brain" of the operation. It acts as a bridge between the blind Frontend and the Database.
* **How it works:** Spring Boot listens on port `8080`. When an HTTP request arrives, the `@RestController` catches it. The backend executes business logic (like calculating the ETA based on the address), converts JSON data into Java Objects (DTOs), and securely prepares data for the database.

### 3. The Database (Data Layer / Model)
* **File:** `webshop.db`
* **Technologies:** SQLite, SQL.
* **Role:** The permanent memory storage.
* **How it works:** It stores tables for `Restaurants`, `MenuItems`, and `WebOrders`. It ensures that even if the Java server crashes or restarts, no data is ever lost.

---

## Data Flow: The Request Lifecycle

What exactly happens when a user clicks "Confirm Order"?

1. **User Action (Frontend):** The user types their address and clicks "Confirm".
2. **Serialization (Frontend):** JavaScript bundles the name, address, and cart total into a JSON object and sends an HTTP `POST` request to `/api/orders`.
3. **Deserialization (Backend):** The `OrderController` receives the JSON and automatically maps it to the `OrderRequest.java` model.
4. **Business Logic (Backend):** The Java code reads the address and calculates the ETA (e.g., "15 Minutes for IIT").
5. **Persistence (Backend -> DB):** Java opens a JDBC connection and executes an `INSERT INTO WebOrders` SQL command to save the order to `webshop.db`.
6. **Response (Backend -> Frontend):** The Java server sends a JSON response back to the browser containing the confirmed ETA.
7. **UI Update (Frontend):** JavaScript reads the response and triggers a browser `alert()` showing the user their ETA, then resets the cart.