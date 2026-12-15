# Watchly 📺

**A Smart Android TV Movie & TV Show Discovery Application**

Watchly is an Android TV application designed to make discovering and managing movies and TV shows easier. It combines a TV-friendly Android interface with a Kotlin-based backend, MongoDB data storage, secure authentication, and The Movie Database (TMDB) integration.

The project is built with a modular architecture, separating the Android application from the backend services.

---

## ✨ Features

### Android TV Application
- TV-optimized user interface and navigation.
- User authentication with registration and login.
- Persistent login sessions.
- Multiple user profiles.
- Profile creation and profile selection.
- Secure token storage using Android Keystore.
- Backend API integration using Retrofit.

### Backend Services
- User registration and authentication.
- JWT-based authentication and authorization.
- Account and profile management.
- Profile creation with a maximum of five profiles per account.
- Case-insensitive duplicate profile name validation.
- Active profile selection.
- Movie and TV show discovery through TMDB.
- Movie details and cast information.
- Search functionality.
- Watchlist management.
- Continue Watching functionality.
- MongoDB database integration.

---

## 🛠️ Tech Stack

| Component | Technologies |
|---|---|
| Android Application | Kotlin, Android SDK |
| UI | Jetpack Compose |
| Backend | Kotlin, Ktor |
| Database | MongoDB Atlas |
| Authentication | JWT, BCrypt |
| API Integration | Retrofit, OkHttp |
| Media Metadata | TMDB API |
| Secure Storage | Android Keystore, AES/GCM |
| Build System | Gradle |
| Version Control | Git & GitHub |

---

## 🏗️ Project Architecture

Watchly follows a client-server architecture.

```text
                  ┌──────────────────────┐
                  │    Android TV App    │
                  │                      │
                  │  Kotlin + Compose    │
                  └──────────┬───────────┘
                             │
                             │ REST API
                             │ Retrofit
                             ▼
                  ┌──────────────────────┐
                  │     Ktor Backend     │
                  │                      │
                  │ Authentication       │
                  │ Profile Management   │
                  │ Movie & TV APIs      │
                  │ Watchlist            │
                  │ Continue Watching    │
                  └───────┬────────┬─────┘
                          │        │
                   ┌──────▼───┐  ┌─▼────────┐
                   │ MongoDB  │  │  TMDB    │
                   │ Database │  │   API    │
                   └──────────┘  └──────────┘
```

### Authentication Flow

1. A user registers or logs in through the Android TV application.
2. The backend validates the credentials.
3. The backend generates an account JWT.
4. The Android application securely stores the token.
5. The authenticated user can create and retrieve profiles.
6. Selecting a profile generates a separate profile JWT.
7. Profile-specific operations use the active profile token.

---

## 📁 Repository Structure

```text
Watchly/
│
├── app/
│   └── Android TV application
│       ├── data/
│       ├── ui/
│       ├── viewmodel/
│       └── ...
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── gradle/
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradlew
│   └── Dockerfile
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## ⚙️ Getting Started

### Prerequisites

Install the following tools before running the project:

- Android Studio
- JDK 21
- Kotlin
- Gradle
- MongoDB Atlas account
- TMDB API credentials
- Android TV emulator or compatible Android TV device

### 1. Clone the Repository

```bash
git clone https://github.com/Arasavelli-Sai-Sankar/Watchly.git
```

```bash
cd Watchly
```

### 2. Configure the Backend

Navigate to the backend directory:

```bash
cd backend
```

Configure the following environment variables:

| Variable | Description |
|---|---|
| `MONGODB_URI` | MongoDB connection string |
| `TMDB_READ_ACCESS_TOKEN` | TMDB API read access token |
| `JWT_SECRET` | Secret used for JWT signing |

Do not commit environment variables, database credentials, or secret keys to GitHub.

### 3. Run the Backend

On Windows PowerShell:

```powershell
.\gradlew.bat run
```

To build the backend distribution:

```powershell
.\gradlew.bat clean installDist
```

The backend exposes its health endpoint at:

```http
GET /api/health
```

### 4. Run the Android TV Application

Open the repository in Android Studio.

1. Allow Gradle synchronization to complete.
2. Configure an Android TV emulator.
3. Select the `app` run configuration.
4. Build and run the application.

Alternatively, build the debug APK from the repository root:

```powershell
.\gradlew.bat :app:assembleDebug
```

---

## 🔌 API Endpoints

The backend exposes RESTful endpoints for authentication, profile management, movie discovery, and user-specific data.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate a user |
| GET | `/api/auth/me` | Retrieve current account details |

### Profile Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/profiles` | Create a profile |
| GET | `/api/profiles` | Retrieve user profiles |
| POST | `/api/profiles/select` | Select an active profile |
| GET | `/api/profiles/active` | Retrieve active profile details |

### Movie & TV Discovery

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/movies/popular` | Popular movies |
| GET | `/api/movies/top-rated` | Top-rated movies |
| GET | `/api/movies/now-playing` | Now-playing movies |
| GET | `/api/movies/upcoming` | Upcoming movies |
| GET | `/api/tv/popular` | Popular TV shows |
| GET | `/api/movies/{movieId}` | Movie details |
| GET | `/api/movies/{movieId}/credits` | Movie cast and credits |
| GET | `/api/tv/{tvShowId}` | TV show details |
| GET | `/api/tv/{tvShowId}/credits` | TV show cast and credits |
| GET | `/api/search?query={query}` | Search movies and TV shows |

### Watchlist

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/watchlist` | Add an item |
| GET | `/api/watchlist` | Retrieve watchlist |
| DELETE | `/api/watchlist/{tmdbId}?mediaType=movie` | Remove an item |

### Continue Watching

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/continue-watching` | Save viewing progress |
| GET | `/api/continue-watching` | Retrieve viewing progress |

**Authentication note:** Account-level endpoints use the account JWT. Profile-specific endpoints use the active profile JWT.

---

## 🔐 Security

Watchly implements several security measures:

- JWT-based authentication.
- Password hashing using BCrypt.
- Separate account and profile authentication tokens.
- Secure token storage using Android Keystore.
- AES/GCM encryption for locally stored authentication tokens.
- Authenticated access to profile-specific resources.
- Environment-based configuration for sensitive backend credentials.

---

## 🎬 External API

Watchly uses [The Movie Database (TMDB)](https://www.themoviedb.org/) to retrieve movie and television metadata.

TMDB provides information such as:

- Movie and TV show details.
- Posters and backdrop images.
- Cast and credits.
- Popular and top-rated content.
- Search results.

This product uses the TMDB API but is not endorsed or certified by TMDB.

---

## 🧪 Testing

The backend has been tested for:

- User registration and login.
- JWT authentication.
- Profile creation and retrieval.
- Profile selection and active profile validation.
- Movie and TV metadata endpoints.
- Watchlist operations.
- Continue Watching operations.
- Authentication and authorization checks.

Android build and emulator connectivity tests have also been performed.

---

## 🚀 Future Enhancements

- Complete movie and TV browsing experience.
- Advanced search and filtering.
- Detailed movie and TV show pages.
- Profile editing and deletion with backend synchronization.
- Watchlist integration in the Android TV interface.
- Continue Watching integration.
- Improved recommendations.
- Enhanced TV navigation and user experience.
- Production deployment and release preparation.

---

## 👨‍💻 Author

**Arasavelli Sai Sankar**

B.Tech – Computer Science and Engineering

GitHub: [Arasavelli-Sai-Sankar](https://github.com/Arasavelli-Sai-Sankar)

---

## 📄 License

This project is developed as a software engineering project. Licensing terms can be added as the project is prepared for public distribution.

---

**Watchly — Discover. Explore. Watch.**
