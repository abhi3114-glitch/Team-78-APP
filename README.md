# Team78 Application

## Overview
Team78 is a native Android application developed using Kotlin and Jetpack Compose. It serves as a comprehensive productivity and community platform where users can log tasks, earn points, track their progress via leaderboards, and view detailed statistics. The application relies on Supabase for authentication, database management, and real-time updates.

## Architecture
The application follows the Model-View-ViewModel (MVVM) architecture pattern to ensure separation of concerns and testability.

- **UI Layer**: Built entirely with Jetpack Compose, implementing Material 3 design principles for a modern dark-themed interface.
- **Data Layer**: Utilizes the Supabase Kotlin SDK for backend interactions (Postgrest, Auth, Storage).
- **Navigation**: Implemented using Jetpack Navigation Compose.
- **Dependency Injection**: Manual dependency injection is used via factory patterns (e.g., `ViewModelFactory`).

## Features

### Authentication
- Custom login and sign-up flows.
- Session persistence and automatic token refreshment.

### Task Management
- **Logging**: Users can select task categories and upload proof images directly from their device gallery or camera.
- **Verification**: Tasks are automatically processed, and points are awarded via database triggers.

### Gamification
- **Points System**: Users earn points for completed tasks.
- **Leaderboards**: Real-time weekly and all-time rankings.
- **Streaks**: Daily activity tracking to encourage consistency.
- **Badges**: Automated badge awarding system based on criteria such as streak length, total tasks, and time of activity.

### Social
- **Global Feed**: A timeline displaying recent activities from all users.
- **Public Profiles**: Users can view profile details, statistics, and earned badges of other community members.
- **Activity Graph**: A visual bar chart representing user activity over the past year.

## Setup Instructions

### Prerequisites
- Android Studio Ladybug or newer.
- JDK 17.
- A Supabase project.

### Configuration
1. Clone the repository.
2. Open the project in Android Studio.
3. specific Supabase credentials must be configured. creating a file named `Constants.kt` in `app/src/main/java/com/team78/app/utils/` is required:

```kotlin
package com.team78.app.utils

object Constants {
    const val SUPABASE_URL = "YOUR_SUPABASE_URL"
    const val SUPABASE_ANON_KEY = "YOUR_SUPABASE_ANON_KEY"
}
```

### Database Setup
The application requires a specific database schema and server-side logic in Supabase. Execute the provided SQL scripts in the following order:

1.  **Schema and Policies**: Sets up the `users`, `tasks`, `badges`, and `user_badges` tables along with Row Level Security (RLS) policies.
2.  **Triggers**: `points_trigger.sql` (for point accumulation) and `badge_triggers.sql` (for badge automation).
3.  **Scheduled Jobs**: `weekly_reset.sql` (requires `pg_cron` extension) to reset weekly leaderboards every Monday.
4.  **RPC Functions**: `fix_graph.sql` to enable secure public access to activity statistics.

## Permissions
The manifest includes the following permissions:
- `INTERNET`: For backend communication.
- `CAMERA`: For capturing task proof.
- `READ_EXTERNAL_STORAGE`: For gallery access.

## Build
select the `app` configuration and run on an emulator or physical device running Android 10 (API Level 29) or higher.
