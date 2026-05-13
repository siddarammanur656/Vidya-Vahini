# Vidya-Vahini: The Student Commute Buddy 🚌

![Vidya-Vahini Banner](ScreenShots/Banner.png)

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg)](https://kotlinlang.org)
[![Version](https://img.shields.io/badge/Version-2.0.0-orange.svg)](https://github.com/siddarammanur656/Vidya-Vahini)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**Bridging the Accessibility Gap for Rural Education through Smart Transport Tracking.**

Vidya-Vahini (meaning *Carrier of Knowledge*) is a professional-grade, mission-driven transport tracking application designed to ensure student safety and consistency in education. By leveraging crowdsourced real-time data and low-bandwidth optimizations, Vidya-Vahini provides a reliable lifeline for students commuting from remote villages to educational hubs.

---

## 📖 Table of Contents
- [Overview](#-overview)
- [Key Features](#-key-features)
- [Technical Stack](#-technical-stack)
- [Project Architecture](#-project-architecture)
- [Getting Started](#-getting-started)
- [Usage Guide](#-usage-guide)
- [Project Structure](#-project-structure)
- [Screenshots](#-screenshots)
- [FAQ](#-faq)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🧐 Overview

In rural India, the lack of reliable transport information is a significant barrier to education. Students often wait for hours for buses that may be delayed or cancelled, leading to missed classes and safety concerns. **Vidya-Vahini** solves this by:
- **Democratizing Data**: Turning every student with a phone into a "sensor" that contributes to a shared real-time map.
- **Ensuring Safety**: Providing breakdown alerts and safe-reach notifications.
- **Inclusion**: Supporting 10+ local languages to ensure accessibility for all.

---

## ✨ Key Features

### 📍 Intelligent Real-Time Tracking
- **Crowdsourced Pings**: Live bus location updates powered by student interactions.
- **Smart ETA Engine**: Dynamic arrival time calculations adjusted for traffic and stops.
- **Offline Mode**: Local caching via Room DB ensures status visibility even in "dark zones."

### 🛡️ Safety & Incident Management
- **Sticky Action Panel**: Immediate access to "I See The Bus" and breakdown reporting.
- **Vertical Timeline**: A clear visual representation of route progress through villages.
- **Automated Alerts**: Push notifications for route changes or vehicle breakdowns.

### 🌐 Universal Accessibility
- **Multi-Language Support**: Fully localized in English, Hindi, Kannada, Tamil, Telugu, Malayalam, Marathi, Bengali, Gujarati, and Punjabi.
- **High-Contrast UI**: Material 3 design optimized for outdoor readability.

---

## 🛠 Technical Stack

| Category | Technology |
| :--- | :--- |
| **Language** | Kotlin (Modern Android Development) |
| **UI Engine** | XML with Material 3 Components |
| **Database** | Room Persistence Library (Local), Firebase Realtime DB (Remote) |
| **Authentication** | Firebase Auth (Admin Security) |
| **Architecture** | MVVM (Model-View-ViewModel) |
| **Concurrency** | Kotlin Coroutines & Flow |
| **Background** | WorkManager for network health syncing |

---

## 🏗 Project Architecture

```mermaid
graph TD
    subgraph "Frontend Layer"
        A[Student App]
        B[Admin Panel]
    end

    subgraph "Communication"
        C{Firebase Realtime DB}
    end

    subgraph "Storage & Services"
        D[(Room Database)]
        E[Cloud Functions]
    end

    A <-->|Live Pings/Sync| C
    B -->|Route Management| C
    A <-->|Offline Cache| D
    C -->|Triggers| E
    E -->|Push Notifications| A
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** Ladybug (2024.2.1) or higher.
- **JDK** 17 or higher.
- **Android SDK** API 34 (Android 14) support.
- **Firebase Project** with Realtime Database and Auth enabled.

### Installation & Setup

1. **Clone the Project**
   ```bash
   git clone https://github.com/siddarammanur656/Vidya-Vahini.git
   ```

2. **Configure Firebase**
   - Place your `google-services.json` in the `app/` directory.
   - Import the `database.rules.json` into your Firebase Console.

3. **Build the Project**
   - Open in Android Studio.
   - Sync Gradle files.
   - Run on an emulator or physical device (API 26+).

---

## 📱 Usage Guide

### For Students
1. Select your preferred language on the landing screen.
2. Search for your route or bus number.
3. Use the **Action Panel** to ping the bus location when you see it.
4. Get notified if the bus breaks down or is delayed.

### For Admins
1. Log in via the Secure Admin Panel.
2. Create new routes and define stops with coordinates.
3. Monitor active breakdown reports and dispatch notifications.

---

## 📁 Project Structure

```text
Vidya-Vahini/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/vidyavahini/
│   │   │   ├── activities/      # UI Controllers
│   │   │   ├── adapters/        # RecyclerView Adapters
│   │   │   ├── models/          # Data Entities (Room & Firebase)
│   │   │   ├── repository/      # Data Handling Logic
│   │   │   ├── utils/           # Helpers (Localization, Notifications)
│   │   │   └── viewmodels/      # MVVM Logic
│   │   └── res/
│   │       ├── layout/          # XML Layouts
│   │       └── values-*/        # Localization strings (10+ languages)
├── build.gradle.kts             # Project configuration
└── database.rules.json          # Firebase security rules
```

---

## 📸 Screenshots

### 🛡️ Onboarding & Safety First
*Ensuring every student knows how to use the app and stay safe during their commute.*

<p align="center">
  <img src="ScreenShots/1.png" width="23%" title="Role Selection" />
  <img src="ScreenShots/2.png" width="23%" title="Welcome Dialog" />
  <img src="ScreenShots/3.png" width="23%" title="Onboarding: Tracking" />
  <img src="ScreenShots/4.png" width="23%" title="Onboarding: Safety" />
</p>

---

### 📍 Real-Time Tracking & Live Status
*Dynamic route lists and vertical timelines showing real-time bus progress.*

<p align="center">
  <img src="ScreenShots/5.png" width="31%" title="Route List" />
  <img src="ScreenShots/8.png" width="31%" title="Live Progress View" />
  <img src="ScreenShots/10.png" width="31%" title="Status: Bus is Here" />
</p>

---

### 🌐 Localization & Personalization
*Support for 10+ Indian languages and emergency contact configuration.*

<p align="center">
  <img src="ScreenShots/7.png" width="31%" title="Language Selection" />
  <img src="ScreenShots/6.png" width="31%" title="Settings & Profile" />
  <img src="ScreenShots/9.png" width="31%" title="Stop Selection" />
</p>

---

### ⚠️ Incident Reporting & Safety Notifications
*Immediate alerts for breakdowns and safe-reach confirmation for parents.*

<p align="center">
  <img src="ScreenShots/11.png" width="31%" title="Safe Reach Notification" />
  <img src="ScreenShots/12.png" width="31%" title="Reporting Breakdown" />
  <img src="ScreenShots/13.png" width="31%" title="Urgent Breakdown Alert" />
</p>

---

### 🔑 Powerful Administrative Control
*A dedicated panel for managing transport logistics in real-time.*

<p align="center">
  <img src="ScreenShots/14.png" width="60%" title="Admin Management Panel" />
</p>

---

## ❓ FAQ

**Q: How does tracking work without GPS on the bus?**
A: It relies on "Crowdsourced Pings." When any student sees the bus, they tap a button that sends their current GPS location as the bus's location.

**Q: Does it work without internet?**
A: You can view the last cached route and stops, but real-time updates require a data connection (optimized for 2G/3G).

---

## 🤝 Contributing

We welcome contributions! Please follow these steps:
1. Fork the Project.
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`).
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the Branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

---

## 📜 License

Distributed under the MIT License. See `LICENSE` for more information.

---

## 💎 Credits

- **Lead Developer**: Siddarama Mallanna Manur
- **Design Inspiration**: Google Material 3 Guidelines
- **Community Support**: Contributors of the open-source community.

---
*Vidya-Vahini: Empowering every student to reach their full potential.*
