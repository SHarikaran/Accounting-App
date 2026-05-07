# Smart Account Manager

Smart Account Manager is a modern, premium personal finance tracking and management Android application. It provides users with a comprehensive suite of tools to manage their transactions, monitor savings and loans, and analyze their financial health using a polished, dynamic, and intuitive interface.

## Features

- **Personalized Dashboard**: View your total balance, recent transactions, and quick access to all major modules.
- **Dynamic Theming (Dark & Light Mode)**: Enjoy a gorgeous "Black & Orange" dark theme and an elegant "Cream & Deep Orange" light theme, complete with smooth scaling and fading entry animations.
- **Transaction Management**: Add, edit, and track your daily income and expenses.
- **AI-Powered Bill Scanner**: Automatically extract Total Amounts, Dates, and Categories directly from printed receipts using Google ML Kit's OCR technology.
- **Savings Tracker**: Set financial goals and track your savings progress over time.
- **Loan & EMI Calculator**: Manage your loans, calculate accurate EMI payments, and keep track of your remaining balances.
- **Visual Analytics**: Interactive pie charts and bar charts to visually analyze your financial habits.
- **Credit Card Manager**: Store and view your credit card details securely.
- **Firebase Integration**: Secure cloud storage for all your financial data and seamless user authentication.

## Technologies Used

- **Language**: Kotlin
- **UI Toolkit**: Jetpack Compose (Material Design 3)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Backend & Auth**: Firebase Firestore & Firebase Authentication
- **AI & OCR**: Google ML Kit (Text Recognition)
- **Image Processing**: Coil
- **Charting**: Vico Charts & MPAndroidChart

## Getting Started

1. **Clone the Repository:**
   ```bash
   git clone <your-repository-url>
   ```
2. **Open in Android Studio:**
   Open the project using Android Studio (Ladybug or newer recommended).
3. **Connect Firebase:**
   Ensure your `google-services.json` file is correctly placed in the `app/` directory.
4. **Build and Run:**
   Sync the Gradle files (`Sync Project with Gradle Files`) and run the application on an emulator or physical Android device running Android 7.0 (API 24) or higher.

## License
[MIT License](LICENSE)
