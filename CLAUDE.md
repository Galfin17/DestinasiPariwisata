# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview
DestinasiPariwisata is a native Android application written in Kotlin for managing Indonesian tourism destinations. The app uses Firebase (Firestore and Storage) as the backend, allowing users to browse, add, edit, and delete tourism destination information with features like rating, categorization, image upload, and detailed descriptions.

## Key Commands

### Build and Development
```bash
# Clean and build the project
./gradlew clean
./gradlew build

# Build debug APK
./gradlew assembleDebug

# Build release APK  
./gradlew assembleRelease

# Install debug APK to connected device/emulator
./gradlew installDebug

# Run unit tests
./gradlew test

# Run instrumentation tests
./gradlew connectedAndroidTest

# Check for lint issues
./gradlew lint
```

### Testing
```bash
# Run specific test class
./gradlew test --tests ExampleUnitTest

# Run instrumentation tests
./gradlew connectedAndroidTest --tests ExampleInstrumentedTest
```

## Architecture Overview

### Core Components
- **MainActivity**: Entry point displaying list of tourism destinations using RecyclerView
- **TambahEditDestinasiActivity**: Form activity for adding/editing destinations with validation and image upload
- **DetailDestinasiActivity**: Shows detailed information about selected destinations with images
- **FirebaseRepository**: Firebase Firestore and Storage management with CRUD operations
- **DestinasiAdapter**: RecyclerView adapter for displaying destination list items with image loading
- **Destinasi**: Data class representing tourism destination entity with Firebase compatibility

### Firebase Backend
The app uses Firebase services:
- **Firestore**: NoSQL database with collection `destinasi`
- **Image Storage**: Base64 encoded images stored directly in Firestore (cost-effective)
- **Authentication**: Ready for future implementation

#### Firestore Document Structure:
- `id` (Long): Legacy ID field
- `nama` (String): Destination name
- `lokasi` (String): Location/address
- `deskripsi` (String): Description
- `harga` (Double): Entry price (0.0 for free)
- `rating` (Float): Rating out of 5.0
- `kategori` (String): Category (Alam, Sejarah, Budaya, Bahari, Kuliner, Adventure)
- `gambar` (String): Base64 encoded image data URL (data:image/jpeg;base64,...)
- `latitude` (Double): GPS latitude coordinate (optional)
- `longitude` (Double): GPS longitude coordinate (optional)
- `documentId` (String): Firestore document ID

### Key Features
- **Full CRUD Operations**: Create, Read, Update, Delete functionality for destinations via Firebase
- **Real-time Search**: Live search with debouncing across name, location, and category
- **Smart Sorting**: Newest destinations shown first (descending by creation time)
- **Image Processing**: Convert images to Base64 with automatic resizing (800px) and compression (70% quality)
- **Image Loading**: Glide library for efficient image loading (supports Base64) with placeholder support
- **Maps Integration**: View location in Google Maps app or web browser with GPS coordinates
- **Location Input**: Manual latitude/longitude input with validation
- **Smart Maps Fallback**: Opens Maps app if available, otherwise falls back to web browser
- **Loading States**: Progress indicators and empty state messages
- **Error Handling**: Graceful error handling with user-friendly messages
- **Categorization**: Six predefined categories with corresponding icons
- **Rating System**: 5-star rating system using RatingBar
- **Price Formatting**: Indonesian Rupiah currency formatting
- **Sample Data**: Auto-initialization of sample data with real coordinates on first run
- **Offline Support**: Firebase offline persistence for improved UX

## File Structure
```
app/src/main/
├── java/com/galfinilhami/destinasipariwisata/
│   ├── MainActivity.kt - Main list view activity with Firebase integration
│   ├── TambahEditDestinasiActivity.kt - Add/edit form activity with image upload
│   ├── DetailDestinasiActivity.kt - Detail view activity with image display
│   ├── FirebaseRepository.kt - Firebase Firestore and Storage operations
│   ├── DestinasiAdapter.kt - RecyclerView adapter with Glide image loading
│   ├── Destinasi.kt - Data class model with Firebase compatibility
│   └── DatabaseHelper.kt - Legacy SQLite helper (deprecated)
├── res/
│   ├── layout/ - XML layout files for activities and list items
│   ├── drawable/ - Icons and graphics
│   └── values/ - Strings, colors, themes
└── AndroidManifest.xml - App configuration and activity declarations
```

## Development Notes

### Firebase Operations
- FirebaseRepository handles all backend operations asynchronously
- Sample data automatically initialized on first app run
- All operations use Kotlin coroutines for non-blocking execution
- Image uploads generate unique filenames and return download URLs
- Search functionality filters locally (consider Firebase Extensions for full-text search)

### UI Components
- Uses Material Design components (FloatingActionButton, Toolbar, Cards)
- RecyclerView with LinearLayoutManager for destination list
- Category-based image selection for visual identification
- Input validation for required fields in add/edit forms

### Target Configuration
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 35 (Android 15)
- **Compile SDK**: 35
- **Kotlin Version**: 2.0.21
- **AGP Version**: 8.10.1

### Dependencies
Main dependencies include:
- AndroidX Core, AppCompat, Material Design
- RecyclerView, CardView, ConstraintLayout
- Firebase BOM, Firestore-ktx, Storage-ktx, Auth-ktx
- Glide for image loading and caching
- Kotlin Coroutines for asynchronous operations
- JUnit for unit testing, Espresso for UI testing

### CRUD Operations Guide

**Create (C)**:
- Tap FAB (+) → Fill form → Save
- Auto-generates createdAt timestamp
- Images converted to Base64 before saving

**Read (R)**:
- Main list shows all destinations (newest first)
- Search bar filters by name, location, category
- Tap item to view full details

**Update (U)**:
- Detail view → Edit menu → Modify → Save
- Uses documentId for updates
- Updates updatedAt timestamp

**Delete (D)**:
- Detail view → Delete menu → Confirm
- Removes document from Firestore

### Maps Integration Guide

**Adding Coordinates**:
- Form view → Coordinate section → Enter lat/lng manually
- Tip provided: Use Google Maps tap & hold to copy coordinates
- Validation: Lat (-90 to 90), Lng (-180 to 180)

**Viewing Location**:
- Detail view → "📍 Lihat di Maps" button (appears only if coordinates exist)
- Priority: Google Maps app → Web browser fallback
- URL formats: `geo:lat,lng?q=lat,lng(name)` for app, `https://google.com/maps?q=lat,lng` for web

### Common Development Tasks
When working with this codebase:
1. Use FirebaseRepository methods rather than direct Firestore calls
2. Always handle Firebase operations with proper error handling and loading states
3. Follow the established naming conventions for activities (Activity suffix)
4. Maintain the existing package structure under `com.galfinilhami.destinasipariwisata`
5. Use the predefined categories when adding new destinations
6. Ensure proper input validation following existing patterns
7. Test Firebase operations thoroughly, considering network conditions
8. Use Glide for all image loading to ensure consistent caching and placeholder behavior
9. Handle image uploads with proper compression and error states
10. Remember that Firestore operations are asynchronous - use lifecycleScope for UI updates
11. Search uses local filtering with 300ms debounce for performance
12. Images are auto-resized to 800px max and compressed to 70% quality
13. Maps integration uses Intent with fallback mechanism for maximum compatibility
14. Coordinate validation ensures valid GPS ranges and prevents invalid data
15. Sample data includes real coordinates for Indonesian tourist destinations