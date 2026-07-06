# Document Upload (Android · Jetpack Compose · MVVM)

Captures and uploads KYC-style documents (Aadhar, PAN, Voter ID, Form 16, Birth Certificate, etc.). The document list itself is data-driven — it currently comes from the dummy JSON you provided, bundled at `app/src/main/assets/document_config.json`.

## Opening the project
Open the `DocumentUpload` folder in Android Studio (Koala/2024.1+ recommended). The Gradle wrapper files (`gradlew`, `gradle-wrapper.jar/properties`) are intentionally not included — Android Studio will detect this on first open and offer to generate them for you (or run `gradle wrapper --gradle-version 8.7` yourself once, if you have Gradle installed locally). Recommended versions: AGP 8.5.2, Kotlin 1.9.24, Gradle 8.7, compileSdk/targetSdk 34, minSdk 24 — all already set in the `build.gradle.kts` files. No other setup is required; there are no real network calls yet, everything runs against the mock data source.

## Architecture
- `domain/` — `DocumentItem`, `CapturedImage`, `UploadStatus`, and the `DocumentRepository` interface. No Android dependencies.
- `data/` — `DocumentDto`/`DocumentConfigResponseDto` (raw API shape, all-string fields matching the real backend), `DocumentMapper` (String → Int/Boolean conversion), `DocumentMockDataSource` (reads the bundled JSON + simulates the upload call), `DocumentRepositoryImpl`, and `DocumentApiService` (a ready-to-use Retrofit interface for when the real endpoints exist).
- `ui/documentupload/` — `DocumentUploadViewModel` (MVVM state holder, `StateFlow<DocumentUploadUiState>`), `DocumentUploadScreen` (Compose UI), and reusable components (`DocumentListItem`, `CapturedImageGrid`, `CaptureActionButton`, `DocumentStatusIcon`).
- `di/AppContainer` + `di/ViewModelFactory` — minimal manual dependency injection (no Hilt needed at this scale).

## Behavior implemented
- Document list (Compose `LazyColumn`, the direct equivalent of a RecyclerView) shows each document's title with a green check (uploaded) or a pending icon (not yet uploaded) on the right.
- Tapping a row selects it as the active document; its captured images appear in the grid (`LazyVerticalGrid`, the Compose equivalent of GridView) at the top of the screen.
- Each grid thumbnail has a delete (×) overlay that removes it from the local list.
- A single bottom-end floating button defaults to a camera icon. Once the captured count for the selected document reaches its `doc_min`, the button switches to a tick/upload icon.
- Camera tap → requests `CAMERA` permission if needed → launches the system camera via `ActivityResultContracts.TakePicture()` writing into a `FileProvider` URI → the result is added to the grid.
- Tick tap → calls the (mocked) upload API for the selected document. On success the document is marked uploaded (green check) and the app automatically selects the next not-yet-uploaded document.

## Going live with a real API
Swap `DocumentRepositoryImpl`'s use of `DocumentMockDataSource` for a Retrofit client built against `DocumentApiService` (already defined in `data/remote/api`) — the ViewModel and UI do not need to change since they only depend on the `DocumentRepository` interface.

## Note on the sample JSON's `doc_min = 0` documents
"Other" and "Disability Certificate" have `doc_min = "0"`, so per the spec ("once min captured, show the upload tick") the button switches to the tick immediately for those rows, letting the user upload zero images to skip them. If you'd rather force at least one capture for optional documents too, change the threshold check in `DocumentUploadUiState.actionButtonMode`.
