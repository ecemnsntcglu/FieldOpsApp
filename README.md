# 📍 FieldOps: Smart Field Operation Management
FieldOps is a location-verification-based task management platform designed to digitize the workflow between field personnel and headquarters. It modernizes traditional paper-based processes with real-time location tracking, photographic evidence, and dynamic task lists.

## Target Audience
FieldOps is strategically designed for businesses and organizations that rely on high-precision field activities. The platform serves as a vital tool for technical service providers, facility management firms, logistics coordinators, and field sales teams who require real-time verification of on-site operations. By bridging the gap between field personnel and headquarters, it provides a reliable solution for any industry that demands accountable task execution, location-verified attendance, and photographic evidence of completed work.

## Key Features
🌍 Multi-language Support: Full localization for English and Turkish, automatically adapting to the device's system language for a global user experience.

📍 Location-Based Check-in/Out: A secure visit logging system that verifies the start and end of field tasks using GPS coordinates.

📸 Photographic Evidence: Capability to capture task-related photos, featuring a gallery grid view and full-screen inspection mode for proof of work.

✅ Dynamic Checklist: An intelligent task manager that breaks down complex field operations into smaller steps, including "Select All" and "Clear All" actions.

📅 Smart Filtering: An organized home screen that categorizes tasks as "Today," "Upcoming," and "Completed" based on priority and deadlines (dueAt).

🗺️ Targeted Map Visualization: Displays the designated task location—defined by manually assigned coordinates—alongside the user's real-time position to ensure operational accuracy (Powered by OpenStreetMap integration).

📂 Data Management (Backup/Restore): Advanced features to export the entire database as a JSON file, restore from backups, and a "Danger Zone" for a one-tap data reset.

## Technical Stack
Language: Kotlin

UI: Jetpack Compose (Modern & Declarative UI)

Architecture: MVVM (Clean Architecture)

Database: Room Database (Offline-first approach with Foreign Key constraints)

Dependency Injection: Hilt

Asynchronous Operations: Kotlin Coroutines & Flow

Map Engine: OpenStreetMap (OSM) / Osmdroid

Image Handling: Coil

Data Serialization: GSON

Location: Android Location API / GPS provider
