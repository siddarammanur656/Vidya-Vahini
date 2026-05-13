# Vidya-Vahini (Student Commute Buddy) 🚌

**Bridging the Accessibility Gap for Rural Education through Smart Transport Tracking.**

Vidya-Vahini (meaning *Carrier of Knowledge*) is a professional-grade, mission-driven transport tracking application designed to ensure student safety and consistency in education. By leveraging crowdsourced real-time data and low-bandwidth optimizations, Vidya-Vahini provides a reliable lifeline for students commuting from remote villages to educational hubs.

---

## ✨ Core Features

### 📍 Intelligent Real-Time Tracking
- **Crowdsourced Pings**: Real-time bus location updates powered by student "pings" to the Firebase Realtime Database.
- **Accurate ETA Engine**: Dynamic calculation of arrival times at every stop, with auto-scaling UI to ensure visibility on all screen sizes.
- **Offline Persistence**: Full support for cached data via Room Database, allowing students to view the last known route status even without an active internet connection.

### 🛡️ Safety & Reliability
- **Persistent Action Panel**: Sticky bottom controls for critical actions: "I See The Bus", "Safe-Reach" (SMS alerts), and "Report Issue" (Breakdowns).
- **Route Progress View**: A visual vertical timeline showing the bus's journey through multiple villages.
- **Automated Breakdown Alerts**: Real-time notifications for students and administrators when a vehicle issue is reported.

### 🌐 Universal Accessibility (Multi-Language)
Native support for **10 Indian Languages** to ensure no student is left behind due to language barriers:
- English, हिन्दी (Hindi), ಕನ್ನಡ (Kannada), தமிழ் (Tamil), తెలుగు (Telugu), മലയാളം (Malayalam), मराठी (Marathi), বাংলা (Bengali), ગુજરાતી (Gujarati), ਪੰਜਾਬੀ (Punjabi).

### 🔑 Administrator Control
- **Dynamic Route Management**: Admins can create, update, and delete routes and stops in real-time.
- **Incident Oversight**: View live status pings and manage breakdown reports from a dedicated management panel.

---

## 🎨 UI/UX Excellence
- **Premium Material 3 Design**: A modern, high-contrast interface designed for maximum legibility in outdoor environments.
- **Edge-to-Edge Experience**: Full utilization of the mobile screen with robust status bar and navigation bar inset handling.
- **Dynamic Theming**: Optimized for visibility on both high-end and budget-friendly devices.

---

## 🛠 Technical Stack

- **Language**: Kotlin (100% Modern Android Development)
- **UI Framework**: XML Layouts with Material Design 3 Components
- **Architecture**: MVVM (Model-View-ViewModel) inspired architecture
- **Local Database**: Room Persistence Library for offline caching
- **Backend**: Firebase Realtime Database (Live Tracking), Firebase Auth (Admin Security)
- **Background Tasks**: WorkManager for periodic network health checks
- **Internationalization**: Android Locale Manager with support for 10+ locales

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug or higher
- Android SDK 34 (UpsideDownCake)
- A Firebase Project (Realtime Database & Authentication enabled)

### Installation
1. **Clone the repository**:
   ```bash
   git clone https://github.com/yourusername/vidya-vahini.git
   ```
2. **Open in Android Studio**:
   - File -> Open -> Select the project folder.
3. **Connect Firebase**:
   - Place your `google-services.json` in the `app/` directory.
   - Configure the Realtime Database rules as provided in `database.rules.json`.
4. **Build and Run**:
   - Connect an Android device or emulator (API 26+).
   - Click **Run** in Android Studio.

---

## 📊 Project Impact & Scaling
Vidya-Vahini is designed to be highly scalable. Key performance metrics include:
- **ETA Accuracy Feedback**: A loop for students to rate info accuracy.
- **Low Data Footprint**: Optimized JSON structures to minimize mobile data consumption.
- **Anomaly Detection**: Filters for impossible pings (e.g., "teleporting" buses) to ensure data integrity.

---

## 🤝 Contribution & License
This project is dedicated to improving rural education accessibility.
- **Lead Developer**: SIDDU
- **Version**: 2.0.0 (Native Android)

*Vidya-Vahini: Empowering every student to reach their full potential.*
