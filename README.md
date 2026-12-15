# i-Wish Client

**i-Wish** is a desktop application where the user adds friends, creates their own wish list, checks their friends' wish lists, and makes their friends happy by contributing toward buying them items from their wish lists.

This repository contains the **JavaFX desktop client** (`IWish-Client`).

---

## Prerequisites & Server Setup

To run **i-Wish**, you **must** run the backend server first, as the client communicates with it over HTTP and WebSocket.

- **Server Repository:** [MAD-47-Ismailia/I-Wish-Server-Team-C](https://github.com/MAD-47-Ismailia/I-Wish-Server-Team-C)

### Startup Order
1. **Download & Start the Server first:**
   ```bash
   git clone https://github.com/MAD-47-Ismailia/I-Wish-Server-Team-C.git
   ```
   Follow the instructions in the [i-Wish Server repository](https://github.com/MAD-47-Ismailia/I-Wish-Server-Team-C) to start it and ensure it is listening on:
   - HTTP API: `http://localhost:8000`
   - WebSocket (Chat): `ws://localhost:8001`
2. **Start the Client** after the server is up and running.

### Connecting to a Server on Another Device (Same Network)
If the server is running on another machine on the same local network, replace `localhost` with that machine's local IP address (e.g., `192.168.1.10`) in both:
- [ApiClient.java](src/main/java/com/teamc/iwish/client/data/remote/clients/ApiClient.java): update `baseUrl` to `"http://<SERVER_IP>:8000"`
- [ChatWebSocketClient.java](src/main/java/com/teamc/iwish/client/data/remote/clients/ChatWebSocketClient.java): update the WebSocket URI to `"ws://<SERVER_IP>:8001"`

---

## Getting Started (Clone & Run)

### Requirements
- **Java Development Kit (JDK) 11** or higher
- **Apache Maven** 3.6+

### 1. Clone the Repository
```bash
git clone https://github.com/MAD-47-Ismailia/I-Wish-Client-Team-C.git
cd I-Wish-Client-Team-C
```

### 2. Run the Application
Make sure the **i-Wish Server** is already running, then run:
```bash
mvn clean javafx:run
```

---

## Features

- **Authentication:** Sign up, log in, log out, and live email/username availability validation.
- **My Wishlist:** Create and manage your personal wish list by adding products from the catalog or removing items.
- **Friends & Friend Requests:**
  - **Incoming Requests:** View pending friend requests with a live badge count and accept or decline them.
  - **Search People on i-Wish:** Search all users by name in real time, send friend requests, and see current status (`Add Friend`, `Pending`, or `Friends`).
- **Friends' Wishlists & Contributions ("Chip In"):** Browse your friends' wish lists and contribute money toward buying items for them.
- **Real-Time Chat:** Private 1-on-1 messaging and **Secret Chats** (group chats around a specific friend's wish item to coordinate contributions without spoiling the surprise), powered by WebSockets.
- **Notifications:** Stay updated on friend requests, contributions, and wishlist activity.
- **Profile Management:** View user profile details and manage account actions.
- **Connection Monitoring:** Automatic detection of HTTP/WebSocket disconnection with a built-in retry overlay.

---

## Architecture

The client follows a **layered architecture** separating UI, domain logic, and remote data access:

```
src/main/java/com/teamc/iwish/client/
├── App.java                        # JavaFX Application entry point & dependency wiring
├── core/
│   └── ConnectionManager.java      # Tracks HTTP & WebSocket connection health
├── domain/
│   ├── entity/                     # Domain models (User, WishItem, Friend, ChatMessage, etc.)
│   ├── repository/                 # Repository interfaces
│   ├── usecase/                    # Business use cases (e.g., SignupUseCase)
│   └── Exceptions/                 # Domain-specific exceptions (AuthException)
├── data/remote/
│   ├── *RepositoryImpl.java        # Repository implementations
│   ├── clients/
│   │   ├── ApiClient.java          # HTTP client (java.net.http.HttpClient -> localhost:8000)
│   │   ├── ApiResponse.java        # Standardized HTTP response wrapper
│   │   └── ChatWebSocketClient.java# WebSocket client (Java-WebSocket -> localhost:8001)
│   ├── request/                    # Request DTOs
│   └── response/                   # Response DTOs
└── presentation/
    ├── controller/                 # JavaFX FXML controllers (auth, home, wishlist, friends, chat, profile, notification)
    └── navigation/                 # NavigationManager, NavigationRoutes, Navigator
```

---

## Tech Stack

- **Language:** Java 11
- **UI Framework:** JavaFX 21 (`javafx-controls`, `javafx-fxml`, `javafx-media`)
- **Build Tool:** Apache Maven (`javafx-maven-plugin`)
- **JSON Serialization:** Gson
- **Networking:** `java.net.http.HttpClient` & `Java-WebSocket`

---

## Screenshots

> Add your application screenshots to `docs/screenshots/` and update the paths below if needed.

| Login / Sign Up | Home & Friends' Wishlists |
| :---: | :---: |
| ![Login Screen](screenshots/login.png) | ![Home Screen](screenshots/home.png) |

| My Wishlist | Chip In (Contribution) |
| :---: | :---: |
| ![My Wishlist](screenshots/wishlist.png) | ![Chip In Dialog](screenshots/chip-in.png) |

| Friends | Real-Time Chat |
| :---: | :---: |
| ![Friends Screen](screenshots/friends.png) | ![Chat Screen](screenshots/chat.png) |

---

## Contributors

Thanks to everyone who contributed to **i-Wish Client**:
<a href="https://github.com/MAD-47-Ismailia/I-Wish-Client-Team-C/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=MAD-47-Ismailia/I-Wish-Client-Team-C" alt="Contributors" />
</a>