# Admin Panel Documentation

## Overview
A comprehensive admin control panel has been added to the Disaster Management System app. This allows administrators to manage all system functions, users, disasters, help requests, and broadcast alerts.

## Admin Login Credentials
- **Email:** `admin@dms.com`
- **Password:** `Admin@123`

## Features Implemented

### 1. **Admin Dashboard** (`AdminDashboardActivity`)
Main entry point for administrators with quick access to all management functions through a grid of card buttons.

**Features:**
- Admin greeting with personalized welcome message
- Quick access buttons for all admin functions
- Logout functionality with confirmation dialog
- Material Design UI with gradient header

### 2. **Manage Disasters** (`ManageDisastersActivity`)
View and manage all disaster reports in the system.

**Features:**
- Displays all reported disasters in a list
- Shows disaster type, description, severity, and status
- Refresh functionality to reload data
- Empty state handling
- Color-coded severity levels

### 3. **Manage Help Requests** (`ManageHelpRequestsActivity`)
Track and manage all help requests from users.

**Features:**
- View all help requests
- Display request details: message, location, status
- Refresh functionality
- Request status tracking (Pending/Resolved)

### 4. **Manage Users** (`ManageUsersActivity`)
View all registered users in the system.

**Features:**
- List all users with their details
- Display: Name, Email, Phone number
- User management interface
- Refresh functionality

### 5. **Manage Helplines** (`ManageHelplinesActivity`)
Configure and manage emergency helplines.

**Features:**
- View all configured helplines
- Helpline details: Name, Phone number, Type
- Add new helpline button
- Manage helpline information

### 6. **Broadcast Alerts** (`BroadcastAlertsActivity`)
Send alerts and notifications to all users at once.

**Features:**
- Alert type selection (General, Emergency, Disaster, Safety, Maintenance)
- Alert title and message input
- Confirmation before sending
- Progress indicator during broadcast
- Clear form after successful send

**Alert Types:**
- General Alert
- Emergency Alert
- Disaster Alert
- Safety Alert
- System Maintenance

### 7. **System Settings** (`AdminSettingsActivity`)
Configure system-level settings and perform maintenance.

**Features:**
- Database Backup: Create backups of all system data
- Clear Cache: Remove cached files
- System Logs: View application logs (coming soon)
- API Settings: Configure API endpoints (coming soon)
- System Information: Display app version and build date

## How to Access Admin Panel

1. **At Login Screen:**
   - Enter admin credentials:
     - Email: `admin@dms.com`
     - Password: `Admin@123`
   - Click "Login"

2. **Admin Automatic Redirect:**
   - If a user logs in as admin, they are automatically redirected to `AdminDashboardActivity`
   - Regular users see the normal user dashboard

## Database/Backend Support

### Current Implementation:
- Activities use simulated data for demonstration
- All activities are fully structured for backend integration

### To Integrate with Backend:
1. Update API endpoints in `Constants.java`:
   ```java
   public static final String API_GET_DISASTERS_ADMIN = "get_admin_disasters.php";
   public static final String API_GET_HELP_REQUESTS_ADMIN = "get_admin_help_requests.php";
   // etc.
   ```

2. Implement API calls using Retrofit in `ApiService.java`:
   ```java
   @GET("admin/disasters")
   Call<List<Disaster>> getDisastersAdmin();
   ```

3. Replace simulated data in activities with actual API calls

## File Structure

### Activities Added:
- `AdminDashboardActivity.java`
- `ManageDisastersActivity.java`
- `ManageHelpRequestsActivity.java`
- `ManageUsersActivity.java`
- `ManageHelplinesActivity.java`
- `BroadcastAlertsActivity.java`
- `AdminSettingsActivity.java`

### Layouts Added:
- `activity_admin_dashboard.xml`
- `activity_manage_disasters.xml`
- `activity_manage_help_requests.xml`
- `activity_manage_users.xml`
- `activity_manage_helplines.xml`
- `activity_broadcast_alerts.xml`
- `activity_admin_settings.xml`
- `item_user.xml`

### Adapters Added:
- `HelpRequestAdapter.java`
- `UserAdapter.java`

### Resources Added:
- Drawable Icons: `ic_back`, `ic_refresh`, `ic_settings`, `ic_notification`, `ic_backup`, `ic_delete`, `ic_info`, `ic_next`
- Drawable Backgrounds: `bg_info`, `bg_edittext`
- Colors: Added `secondary` color
- Strings: Added alert types array

### Modified Files:
- `SessionManager.java` - Added role/admin support
- `Constants.java` - Added admin credentials and role constants
- `LoginActivity.java` - Added admin login handling
- `MainActivity.java` - Added admin redirect check
- `AndroidManifest.xml` - Added all admin activities
- `strings.xml` - Added alert types array
- `colors.xml` - Added secondary color

## Security Considerations

### Current Implementation:
- Admin credentials are hardcoded (demo only)
- No actual password hashing

### For Production:
1. Implement secure authentication with backend
2. Use JWT tokens or similar authentication mechanism
3. Store admin credentials securely in database
4. Implement role-based access control (RBAC)
5. Add encryption for sensitive data
6. Implement audit logging for admin actions

## Usage Examples

### Login as Admin:
```
Email: admin@dms.com
Password: Admin@123
```

### Access Management Functions:
1. From Dashboard, tap desired card (Manage Disasters, Users, etc.)
2. View and manage data
3. Use refresh button to reload data
4. Tap back button to return to dashboard

### Send Broadcast Alert:
1. Tap "Broadcast Alerts" card
2. Select alert type from dropdown
3. Enter alert title and message
4. Tap "Send Alert to All Users"
5. Confirmation dialog appears
6. Alert is sent to all users

## Future Enhancements

1. **User Management:**
   - Edit user information
   - Block/Unblock users
   - Assign user roles
   - Delete user accounts

2. **Disaster Management:**
   - Edit disaster reports
   - Mark as resolved
   - Assign to rescue teams
   - Track response time

3. **Analytics Dashboard:**
   - System statistics
   - Charts and graphs
   - User activity logs
   - Incident reports

4. **Advanced Settings:**
   - System configuration
   - Notification settings
   - API configuration
   - Database management

5. **Reporting:**
   - Generate reports
   - Export data
   - Audit trails
   - Performance metrics

## Testing

To test the admin panel:

1. **Build and Run** the app
2. **At Login Screen:**
   - Use admin credentials: `admin@dms.com` / `Admin@123`
3. **Verify:**
   - Admin Dashboard appears
   - All cards are clickable
   - Each management screen displays properly
   - Navigation works correctly
   - Logout functionality works

## Support

For issues or questions about the admin panel implementation:
1. Check the activity logs
2. Verify admin credentials
3. Ensure internet connection (for future backend integration)
4. Check AndroidManifest.xml for activity registration
