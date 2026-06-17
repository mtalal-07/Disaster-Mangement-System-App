# Supabase Integration Setup Guide

This guide will help you integrate Supabase with your Disaster Management System Android app.

## 🚀 Step 1: Create a Supabase Project

1. Go to [supabase.com](https://supabase.com) and sign up/login
2. Click "New Project"
3. Fill in your project details:
   - **Name**: Disaster Management System
   - **Database Password**: Choose a strong password
   - **Region**: Select the closest region to your users
4. Click "Create new project"

## 🗄️ Step 2: Set Up Database Schema

1. In your Supabase dashboard, go to **SQL Editor**
2. Copy the contents of `supabase_schema.sql` from your project root
3. Paste it into the SQL Editor
4. Click **Run** to execute the schema

This will create all necessary tables, policies, and sample data.

## 🔑 Step 3: Get Your Project Credentials

1. In your Supabase dashboard, go to **Settings** > **API**
2. Copy the following values:
   - **Project URL**: `https://your-project-id.supabase.co`
   - **anon/public key**: The public anonymous key

## 📱 Step 4: Update Android App Configuration

1. Open `app/src/main/java/com/dms/app/utils/Constants.java`
2. Replace the placeholder values:

```java
// Replace these with your actual Supabase credentials
public static final String SUPABASE_URL = "https://your-project-id.supabase.co";
public static final String SUPABASE_ANON_KEY = "your-anon-key-here";
```

## 🔧 Step 5: Build and Test

1. Build the app:
```bash
cd "d:\Disaster Mangement System\App"
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH
.\gradlew clean assembleDebug
```

2. Install on your device:
```bash
.\gradlew installDebug
```

## 📋 What Was Added

### Dependencies (in `build.gradle`)
- Supabase PostgREST client
- Supabase Auth client
- Supabase Realtime client
- Supabase Storage client
- Ktor HTTP client

### New Classes
- `SupabaseClient.java` - Main Supabase client configuration
- `SupabaseService.java` - Database operations service

### Configuration
- Updated `Constants.java` with Supabase settings
- Created `supabase_schema.sql` for database setup

## 🔄 Migration from PHP Backend

Your app currently uses Retrofit with a PHP backend. The Supabase integration provides:

- **Authentication**: Sign up/sign in with email/password
- **Database**: PostgreSQL with real-time capabilities
- **Security**: Row Level Security (RLS) policies
- **Real-time**: Live updates for disasters and help requests

### To Switch to Supabase:
1. Replace Retrofit calls with `SupabaseService` methods
2. Update your activities to use coroutines for async operations
3. Handle authentication state with Supabase Auth

Example migration in `LoginActivity.java`:

```java
// Instead of Retrofit
apiService.loginUser(email, password).enqueue(new Callback<ApiResponse>() {
    // ... callback code
});

// Use Supabase
lifecycleScope.launch {
    val user = SupabaseService.getInstance().signInUser(email, password)
    if (user != null) {
        // Handle success
    } else {
        // Handle error
    }
}
```

## 🆘 Troubleshooting

### Build Errors
- Ensure all dependencies are downloaded: `.\gradlew build --refresh-dependencies`
- Check for Java compatibility (JDK 11+ recommended)

### Runtime Errors
- Verify your Supabase URL and keys are correct
- Check Supabase dashboard for any policy or permission issues
- Enable Row Level Security if authentication fails

### Database Issues
- Run the schema SQL again if tables are missing
- Check Supabase logs in the dashboard for any errors

## 📚 Additional Resources

- [Supabase Android Documentation](https://supabase.com/docs/guides/getting-started/quickstarts/android)
- [Supabase Auth Guide](https://supabase.com/docs/guides/auth)
- [Supabase Database Guide](https://supabase.com/docs/guides/database)

## 🎯 Next Steps

1. Test user registration and login
2. Verify disaster reporting works
3. Test real-time updates (optional)
4. Consider adding file storage for disaster images

Need help? Check the Supabase community forums or create an issue in your project repository.