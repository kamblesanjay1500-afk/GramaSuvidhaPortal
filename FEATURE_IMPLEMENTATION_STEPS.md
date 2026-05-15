# Grama-Suvidha Portal: Advanced Feature Implementation Steps

This guide starts from the current project and adds:

- Google Maps project view with tappable markers
- Citizen photo upload and before/after comparison
- Firebase Cloud Messaging notifications
- Dashboard analytics
- Full offline mode with sync
- Optional phone OTP login and feedback history

## 1. Project Setup

Open `GramaSuvidhaPortal` in Android Studio and confirm the current app builds:

```powershell
.\gradlew.bat assembleDebug
```

Add these dependencies in `app/build.gradle`:

```gradle
plugins {
    id("com.google.gms.google-services")
}

dependencies {
    implementation("com.google.android.gms:play-services-maps:20.0.0")
    implementation("com.google.maps.android:maps-ktx:5.2.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    implementation(platform("com.google.firebase:firebase-bom:34.7.0"))
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-storage")

    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")
}
```

Add Google Services plugin in root `build.gradle`:

```gradle
plugins {
    id("com.google.gms.google-services") version "4.4.4" apply false
}
```

Create Firebase project, add this Android app package:

```text
com.example.gramasuvidha
```

Download `google-services.json` and place it here:

```text
app/google-services.json
```

## 2. Google Maps Setup

Enable **Maps SDK for Android** in Google Cloud Console.

Add your key to `local.properties`:

```properties
MAPS_API_KEY=YOUR_REAL_MAPS_KEY
```

Expose it in `app/build.gradle`:

```gradle
android {
    defaultConfig {
        manifestPlaceholders["MAPS_API_KEY"] =
            project.findProperty("MAPS_API_KEY") ?: ""
    }
}
```

Add to `AndroidManifest.xml` inside `<application>`:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="${MAPS_API_KEY}" />
```

Extend `ProjectEntity.kt`:

```kotlin
val latitude: Double,
val longitude: Double
```

Update every object in `assets/projects.json`:

```json
"latitude": 13.1392,
"longitude": 77.4783
```

Increase Room database version:

```kotlin
@Database(
    entities = [ProjectEntity::class, FeedbackEntity::class],
    version = 2,
    exportSchema = false
)
```

For student/demo use, add a destructive migration while developing:

```kotlin
.fallbackToDestructiveMigration()
```

## 3. Map Screen

Create `res/layout/fragment_project_map.xml`:

```xml
<androidx.fragment.app.FragmentContainerView
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/map"
    android:name="com.google.android.gms.maps.SupportMapFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

Create `ui/map/ProjectMapFragment.kt`:

```kotlin
package com.example.gramasuvidha.ui.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.gramasuvidha.GramaSuvidhaApplication
import com.example.gramasuvidha.R
import com.example.gramasuvidha.data.model.ProjectEntity
import com.example.gramasuvidha.databinding.FragmentProjectMapBinding
import com.example.gramasuvidha.ui.ViewModelFactory
import com.example.gramasuvidha.ui.list.ProjectListViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch

class ProjectMapFragment : Fragment() {
    private var _binding: FragmentProjectMapBinding? = null
    private val binding get() = requireNotNull(_binding)

    private val viewModel: ProjectListViewModel by viewModels {
        ViewModelFactory((requireActivity().application as GramaSuvidhaApplication).repository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentProjectMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            collectProjects(googleMap)
        }
    }

    private fun collectProjects(map: GoogleMap) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.projects.collect { projects ->
                drawMarkers(map, projects)
            }
        }
    }

    private fun drawMarkers(map: GoogleMap, projects: List<ProjectEntity>) {
        map.clear()
        projects.forEach { project ->
            val point = LatLng(project.latitude, project.longitude)
            val marker = map.addMarker(
                MarkerOptions()
                    .position(point)
                    .title(project.name)
                    .snippet(project.status)
            )
            marker?.tag = project.id
        }

        map.setOnInfoWindowClickListener { marker ->
            val projectId = marker.tag as Int
            (requireActivity() as? ProjectSelectionHost)?.openProject(projectId)
        }

        projects.firstOrNull()?.let {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(it.latitude, it.longitude), 9f))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

Add this host interface:

```kotlin
interface ProjectSelectionHost {
    fun openProject(projectId: Int)
}
```

Let `MainActivity` implement it and reuse the same detail navigation:

```kotlin
override fun openProject(projectId: Int) {
    onProjectSelected(projectId)
}
```

Add a button or bottom navigation item from the list screen to open `ProjectMapFragment`.

## 4. Dashboard Analytics

Create this data class:

```kotlin
data class DashboardStats(
    val totalProjects: Int,
    val completedProjects: Int,
    val ongoingProjects: Int,
    val averageProgress: Int
)
```

Add to `ProjectRepository.kt`:

```kotlin
fun observeDashboardStats(): Flow<DashboardStats> =
    observeProjects().map { projects ->
        DashboardStats(
            totalProjects = projects.size,
            completedProjects = projects.count { it.status == "Completed" },
            ongoingProjects = projects.count { it.status == "Ongoing" },
            averageProgress = projects.map { it.progressPercentage }.average().toInt()
        )
    }
```

Create `DashboardViewModel.kt`:

```kotlin
class DashboardViewModel(repository: ProjectRepository) : ViewModel() {
    val stats = repository.observeDashboardStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats(0, 0, 0, 0))
}
```

UI fields to show:

```text
Total projects
Completed projects
Ongoing projects
Average progress %
```

## 5. Citizen Photo Upload

Add a local photo entity:

```kotlin
@Entity(tableName = "project_photos")
data class ProjectPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val localUri: String,
    val remoteUrl: String? = null,
    val uploadedByUserId: String? = null,
    val uploadedAt: Long = System.currentTimeMillis(),
    val syncPending: Boolean = true
)
```

Add DAO:

```kotlin
@Dao
interface ProjectPhotoDao {
    @Query("SELECT * FROM project_photos WHERE projectId = :projectId ORDER BY uploadedAt DESC")
    fun observePhotos(projectId: Int): Flow<List<ProjectPhotoEntity>>

    @Query("SELECT * FROM project_photos WHERE syncPending = 1")
    suspend fun pendingPhotos(): List<ProjectPhotoEntity>

    @Insert
    suspend fun insert(photo: ProjectPhotoEntity)

    @Query("UPDATE project_photos SET remoteUrl = :remoteUrl, syncPending = 0 WHERE id = :id")
    suspend fun markSynced(id: Int, remoteUrl: String)
}
```

Add `ProjectPhotoEntity` to `AppDatabase` entities and increase version.

In detail screen, add:

```xml
<com.google.android.material.button.MaterialButton
    android:id="@+id/uploadPhotoButton"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="Upload project photo" />
```

For a simple implementation, use Android photo picker:

```kotlin
private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
    uri ?: return@registerForActivityResult
    viewModel.saveProjectPhoto(uri.toString())
}

binding.uploadPhotoButton.setOnClickListener {
    pickImage.launch("image/*")
}
```

In `ProjectDetailViewModel`:

```kotlin
fun saveProjectPhoto(localUri: String) {
    viewModelScope.launch {
        repository.saveProjectPhoto(projectId, localUri)
    }
}
```

Show uploaded photos beside the existing before/after placeholders using a horizontal RecyclerView.

## 6. Full Offline Mode With Sync

Use Room as source of truth:

```text
UI -> ViewModel -> Repository -> Room
```

Remote sync should never block viewing local data.

Create `SyncWorker.kt`:

```kotlin
class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as GramaSuvidhaApplication
        return try {
            app.repository.syncPendingData()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
```

Add to repository:

```kotlin
suspend fun syncPendingData() {
    // 1. Upload pending feedback.
    // 2. Upload pending photos to Firebase Storage.
    // 3. Pull updated project status/progress from server.
    // 4. Save all server data back into Room.
}
```

Schedule sync when internet is available:

```kotlin
val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
    .setConstraints(
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
    )
    .build()

WorkManager.getInstance(context).enqueueUniquePeriodicWork(
    "project_sync",
    ExistingPeriodicWorkPolicy.KEEP,
    request
)
```

Call this once in `GramaSuvidhaApplication.onCreate()`.

## 7. Firebase Cloud Messaging Alerts

Add service:

```kotlin
class GramaMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send token to your backend or save locally until sync.
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: "Project update"
        val body = message.notification?.body ?: "A project status changed"
        showNotification(title, body)
    }

    private fun showNotification(title: String, body: String) {
        val channelId = "project_updates"
        val manager = getSystemService(NotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Project updates", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_status)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
```

Register in `AndroidManifest.xml`:

```xml
<service
    android:name=".notifications.GramaMessagingService"
    android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>
```

On Android 13+, request notification permission:

```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
}
```

Use FCM data payloads like:

```json
{
  "projectId": "3",
  "type": "STATUS_CHANGED",
  "status": "Completed"
}
```

When received, update the local Room project row so the UI changes offline too.

## 8. Optional Phone OTP Login

Enable **Firebase Authentication > Sign-in method > Phone** in Firebase Console.

Create `AuthRepository.kt`:

```kotlin
class AuthRepository {
    private val auth = FirebaseAuth.getInstance()

    fun currentUserId(): String? = auth.currentUser?.uid

    fun signOut() {
        auth.signOut()
    }
}
```

Start OTP:

```kotlin
val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
    .setPhoneNumber(phoneNumber)
    .setTimeout(60L, TimeUnit.SECONDS)
    .setActivity(requireActivity())
    .setCallbacks(callbacks)
    .build()

PhoneAuthProvider.verifyPhoneNumber(options)
```

Callbacks:

```kotlin
private lateinit var verificationId: String

private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
        signIn(credential)
    }

    override fun onVerificationFailed(e: FirebaseException) {
        // Show error message.
    }

    override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
        verificationId = id
        // Show OTP input.
    }
}
```

Verify OTP:

```kotlin
val credential = PhoneAuthProvider.getCredential(verificationId, otp)
FirebaseAuth.getInstance().signInWithCredential(credential)
```

Store feedback history by adding user id:

```kotlin
data class FeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val userId: String?,
    val rating: Int,
    val issue: String,
    val createdAt: Long = System.currentTimeMillis(),
    val syncPending: Boolean = true
)
```

Query user history:

```kotlin
@Query("SELECT * FROM feedback WHERE userId = :userId ORDER BY createdAt DESC")
fun observeFeedbackHistory(userId: String): Flow<List<FeedbackEntity>>
```

## 9. Suggested Build Order

1. Add project latitude/longitude and rebuild Room.
2. Add map screen and marker tap navigation.
3. Add dashboard stats from local Room data.
4. Add photo picker and local photo storage.
5. Add WorkManager sync skeleton.
6. Add Firebase project and `google-services.json`.
7. Add FCM notification service.
8. Add optional phone OTP login.
9. Add feedback history screen.

Run after each step:

```powershell
.\gradlew.bat assembleDebug
```

## 10. Important Notes

- Keep API keys out of Git. Store Maps key in `local.properties`.
- The app should always read from Room first; network sync should only update Room.
- FCM requires a real Firebase project and a device/emulator with Google Play services.
- Phone OTP requires SHA-1/SHA-256 fingerprints added in Firebase Console.
- Firebase Storage uploads need storage rules before production release.
