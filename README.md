# MedLink — Emergency Medical Ecosystem

MedLink is a comprehensive Android application designed to bridge the gap between patients, emergency responders, and healthcare providers. It provides tools for emergency reporting, offline medical data access, and health profile management.

## 🚀 Key Features

- **Personal Emergency Profile**: Secure storage of medical conditions, blood group, and emergency contacts.
- **Offline Medical QR**: Generates a secure QR code on the profile screen that contains vital medical information accessible by responders even without an internet connection.
- **Emergency Tools**:
    - **Medical QR Scanner**: Instant access to a patient's medical details.
    - **Accident Reporting**: Rapid one-tap emergency triggers.
    - **Safe Places**: Locate nearby MedLink partner hospitals and emergency centers.
- **Smart Onboarding**: Tailored setup process to ensure all critical health data is captured.
- **Secure Authentication**: Integration with Google Sign-In and standard Email/Password auth.

## 🛠️ Technical Stack

- **UI**: Jetpack Compose mixed with XML (Material Design 3).
- **Backend**: Firebase (Firestore, Auth, Storage).
- **Architecture**: MVVM with StateFlow and Coroutines.
- **Scanning**: Google ML Kit Barcode Scanning.
- **QR Generation**: ZXing library.
- **Maps**: Google Maps SDK for Android.

## 📦 Setup & Installation

### 1. Prerequisites
- Android Studio Ladybug (or newer).
- A Firebase project.

### 2. Configuration
To keep the project secure, sensitive files are excluded from this repository. You must add them manually:

1.  **Google Services**:
    - Go to [Firebase Console](https://console.firebase.google.com/).
    - Download your `google-services.json` and place it in the `app/` directory.
2.  **API Keys**:
    - Create a `.env` file in the root directory (based on the provided template).
    - Add your `GOOGLE_WEB_CLIENT_ID` for Google Authentication.
3.  **Local Properties**:
    - Ensure your `local.properties` contains your Google Maps API Key:
      `MAPS_API_KEY=your_key_here`

### 3. Build
- Sync Gradle and run the app on an emulator or physical device.
- Note: The app is currently optimized for **Light Mode**.

## 🤝 Contributing
Contributions are welcome! Please open an issue or submit a pull request for any improvements.

---
*Disclaimer: MedLink is a tool to assist in emergencies. Always call your local emergency services (e.g., 911/108) first.*
