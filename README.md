# Grama-Suvidha Portal

Grama-Suvidha Portal is a Kotlin-based Android application designed to bring transparency and efficiency to rural government project tracking. It allows citizens to stay informed about local development projects, view their progress, and provide feedback directly through the app.

## 🚀 Key Features

- **Project Dashboard**: A visual summary of ongoing, completed, and pending projects.
- **Project List & Details**: Browse through various rural projects with detailed information, including budget, status, completion dates, and before/after photos.
- **Interactive Map**: View project locations on an integrated Google Maps interface.
- **Bilingual Support**: Full support for both **English** and **Kannada**, with a runtime language toggle.
- **Citizen Feedback**: Submit ratings (1-5 stars) and issue reports for projects.
- **Offline Mode**: Projects and feedback are cached using Room database, ensuring the app works even without a stable internet connection.
- **Progress Tracking**: Real-time progress bars for each project based on official data.
- **Photo Uploads**: Support for capturing and uploading project-related photos using CameraX.

## 🛠 Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel) with Repository pattern.
- **UI Components**: 
    - ViewBinding for type-safe layout interaction.
    - RecyclerView and CardView for list displays.
    - Material Design Components.
- **Jetpack Libraries**:
    - **Room**: Local database for offline storage and caching.
    - **Lifecycle**: ViewModel and StateFlow for reactive UI updates.
    - **CameraX**: Integration for camera functionalities.
    - **WorkManager**: Background tasks for data synchronization.
- **External APIs**:
    - **Google Maps SDK**: For spatial project tracking.
    - **GSON**: For JSON parsing from assets and APIs.

## 📂 Project Structure

- `ui/`: Contains Fragments and ViewModels organized by feature (Dashboard, List, Detail, Map, Login).
- `data/`: Includes Room entities, DAOs, Database definition, and Repository classes.
- `assets/`: Contains `projects.json` for initial mock data seeding.
- `res/`:
    - `values/strings.xml`: English strings.
    - `values-kn/strings.xml`: Kannada strings.

## ⚙️ Setup & Installation

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/yourusername/GramaSuvidhaPortal.git
   ```

2. **Open in Android Studio**:
   - Open the `GramaSuvidhaPortal` folder.
   - Allow Gradle to sync dependencies.

3. **Google Maps API Key**:
   - The project includes a placeholder/test key in `AndroidManifest.xml`. For production, replace it with your own API key from the [Google Cloud Console](https://console.cloud.google.com/).

4. **Run the App**:
   - Select the `app` configuration.
   - Run on a physical device or an emulator (API 23 or higher).

## 🌍 Localization

The app supports runtime language switching.
- To toggle between English and Kannada, use the language icon in the toolbar.
- The app uses `AppCompatDelegate.setApplicationLocales` for seamless language updates without activity restarts where possible.

## 🛡 License

This project is licensed under the MIT License - see the LICENSE file for details.

---
*Developed for rural development and transparency.*
