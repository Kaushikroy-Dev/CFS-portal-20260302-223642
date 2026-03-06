# Admin Portal – UI and Functionality

This document describes every screen, URL, and feature in the Admin Portal.

---

## 1. Access and security

| Item | Detail |
|------|--------|
| **Base URL** | `http://localhost:8081` (configurable via `server.port`) |
| **Authentication** | Email + password, then 2FA (OTP by email or static code) |
| **Session** | HTTP session; logout invalidates session |

**Roles and permissions**

| Role | Permissions | Typical use |
|------|-------------|-------------|
| **ADMIN** | CONFIG_READ, CONFIG_WRITE, USER_MANAGE | Full access: config CRUD, user management |
| **CONFIG_MANAGER** | CONFIG_READ, CONFIG_WRITE | View and edit configuration only |

---

## 2. Public screens (no login)

### 2.1 Login

| Field | Value |
|-------|--------|
| **URL** | `GET /login` |
| **Template** | `login.html` |
| **Access** | Anyone (unauthenticated) |

**UI**

- **Title:** "Admin Portal - Login"
- **Form:** POST to `/login`
  - **Email** (required)
  - **Password** (required)
  - **Sign in** button
- **Messages:**
  - `?error` → "Invalid email or password."
  - `?logout` → "You have been logged out."
  - `?denied` → "Access denied."

**Behaviour**

- Valid credentials → OTP generated and (if not using static OTP) sent by email → redirect to **OTP verification**.
- Invalid credentials → redirect to `/login?error`.

---

### 2.2 OTP verification

| Field | Value |
|-------|--------|
| **URL** | `GET /otp/verify` (show form), `POST /otp/verify` (submit OTP) |
| **Template** | `otp-verification.html` |
| **Access** | Only after successful login (session has pending 2FA user) |

**UI**

- **Title:** "OTP Verification"
- **Text:** "Enter the 6-digit code sent to your email."
- **Form (POST /otp/verify):**
  - **OTP Code** – single input, 6 digits (validation: required, length 6)
  - **Verify** button
- **Resend:** Form POST to `/otp/resend` – "Resend OTP" button
- **Messages:**
  - `error` (flash) → invalid/expired OTP or session expired
  - `message` (flash) → e.g. "A new OTP has been sent to your email." after resend

**Behaviour**

- Valid OTP → user fully authenticated → redirect to **Dashboard**.
- Invalid/expired OTP → redirect back to `/otp/verify` with error.
- Resend → new OTP generated and sent (or static code unchanged); redirect with success message.
- If session has no pending 2FA → redirect to **Login**.

**Static OTP (optional)**  
When `app.otp.static-code` is set (e.g. `123456`), that code is always accepted and no email is sent.

---

## 3. Authenticated screens (after login)

All of the following require a logged-in user. The **header** fragment shows a top bar with:

- **Dashboard** (link to `/dashboard`)
- **Configuration** (link to `/config`) – only if user has CONFIG_READ or CONFIG_WRITE
- **Property config** (link to `/config/smartler`) – only if user has role ADMIN
- **Permissions** (link to `/admin/permissions`) – only if user has role ADMIN
- **Roles** (link to `/admin/roles`) – only if user has role ADMIN
- **User Management** (link to `/admin/users`) – only if user has ADMIN or USER_MANAGE
- **Logout** (form POST to `/logout`)

---

### 3.1 Dashboard

| Field | Value |
|-------|--------|
| **URL** | `GET /dashboard` |
| **Template** | `dashboard.html` |
| **Access** | Any authenticated user |

**UI**

- **Heading:** "Dashboard"
- **Welcome:** "Welcome, \<email\>." (current user’s email)
- **Menu (role-based):**
  - "Manage Configuration" → `/config` (if CONFIG_READ or CONFIG_WRITE)
  - "Property config" → `/config/smartler` (if ADMIN)
  - "Permissions" → `/admin/permissions` (if ADMIN)
  - "Roles" → `/admin/roles` (if ADMIN)
  - "User Management" → `/admin/users` (if ADMIN or USER_MANAGE)
- **Flash messages:** Success/error if present

**Functionality**

- Entry point after login.
- Links shown/hidden via Thymeleaf Security (`sec:authorize`).

---

### 3.2 Configuration list

| Field | Value |
|-------|--------|
| **URL** | `GET /config` |
| **Template** | `configuration.html` |
| **Access** | CONFIG_READ or CONFIG_WRITE |

**UI**

- **Heading:** "Configuration"
- **Add button** → `/config/new` (only for ADMIN)
- **Table columns:**
  - Key  
  - Value  
  - Description  
  - **Actions** (Edit) – only if CONFIG_WRITE  
  - **Delete** – only if ADMIN (form with confirmation)
- **Link:** "Back to Dashboard" → `/dashboard`
- **Flash:** `message` (e.g. "Configuration created/updated/deleted.")

**Functionality**

- Lists all **App Configuration** entries (key, value, description).
- **Edit** → `/config/{id}/edit`.
- **Delete** → POST `/config/{id}/delete` (ADMIN only); confirm dialog before submit.

---

### 3.3 Property config (config-smartler.xml)

| Field | Value |
|-------|--------|
| **URL** | `GET /config/smartler` (view/edit), `POST /config/smartler` (save or validate) |
| **Template** | `smartler-config.html` |
| **Access** | ADMIN only |

**UI**

- **Heading:** "Property configuration"
- **Text:** Explains that this is config-smartler.xml (property-wide RMS configuration) and that the Smartler RMS application must be restarted to apply changes.
- **Form (POST /config/smartler):**
  - **config-smartler.xml** – single large textarea with XML content (or empty if file is missing/unreadable)
  - **Validate** button – checks well-formed XML only; shows success or "Invalid XML: not well-formed."
  - **Save** button – validates, optionally backs up current file (e.g. `config-smartler.xml.bak.<timestamp>`), then writes content; on success: "Configuration saved. Restart the Smartler RMS application to apply changes."
  - **Back to Dashboard** link
- **Messages:** `loadError` if file is not found or not readable; `error` for validation/save failures; `message` for success (saved or XML valid).

**Functionality**

- **GET** – Loads file from path derived from the active profile’s config root: `{smartler.location.config.dir}/config-smartler.xml` (from `application-dev.properties` or `application-live.properties` per `spring.profiles.active`). Optional override: if `smartler.config.xml.path` is set, that full path is used instead. If file is missing or unreadable, shows message and empty textarea.
- **POST (Save)** – Validates well-formed XML, backs up existing file, then saves. Access restricted to ADMIN.
- **POST (Validate)** – Only checks well-formed XML; does not save.

---

### 3.4 Configuration form (create / edit)

| Field | Value |
|-------|--------|
| **URL** | `GET /config/new` (create), `GET /config/{id}/edit` (edit) |
| **Template** | `configuration-form.html` |
| **Access** | Create: ADMIN only. Edit: CONFIG_WRITE. |

**UI**

- **Heading:** "New Configuration" or "Edit Configuration"
- **Form:**
  - **Key** – text (required); read-only when editing
  - **Value** – textarea
  - **Description** – text
  - **Submit:** "Create" or "Update"
- **Link:** "Back to list" → `/config`
- **Validation:** Key required; errors shown per field.

**Functionality**

- **Create:** POST `/config` – new configuration (key must be unique). ADMIN only.
- **Edit:** POST `/config/{id}` – update value and description only. CONFIG_WRITE.
- `updatedBy` and `updatedAt` set on save.

---

### 3.5 User management

| Field | Value |
|-------|--------|
| **URL** | `GET /admin/users` |
| **Template** | `user-management.html` |
| **Access** | ADMIN or USER_MANAGE |

**UI**

- **Heading:** "User Management"
- **Button:** "Create User" → `/admin/users/new`
- **Table columns:**
  - Email  
  - Roles (comma-separated)  
  - Enabled (Yes/No)  
  - **Actions:** "Edit roles", "Enable"/"Disable" (toggle)
- **Link:** "Back to Dashboard" → `/dashboard`
- **Flash:** `message` for create/update/toggle

**Functionality**

- Lists all users with roles and enabled status.
- **Edit roles** → `/admin/users/{id}/edit-roles`.
- **Toggle enabled** → POST `/admin/users/{id}/toggle-enabled`.

---

### 3.6 Create user form

| Field | Value |
|-------|--------|
| **URL** | `GET /admin/users/new` |
| **Template** | `user-form.html` |
| **Access** | ADMIN or USER_MANAGE |

**UI**

- **Heading:** "Create User"
- **Form (POST /admin/users):**
  - **Email** (required, valid email)
  - **Password** (required, min 6 characters)
  - **Roles** – checkboxes (one per role: ADMIN, CONFIG_MANAGER)
  - **Create** button
- **Link:** "Back to list" → `/admin/users`
- **Validation:** Email and password required; password length; duplicate email error.

**Functionality**

- Creates user with BCrypt-encoded password and selected roles.
- Redirects to user management list with success message.

---

### 3.7 Edit user roles form

| Field | Value |
|-------|--------|
| **URL** | `GET /admin/users/{id}/edit-roles` |
| **Template** | `user-roles-form.html` |
| **Access** | ADMIN or USER_MANAGE |

**UI**

- **Heading:** "Edit roles for \<email\>"
- **Form (POST /admin/users/{id}/roles):**
  - Checkboxes for each role (ADMIN, CONFIG_MANAGER); current roles pre-checked
  - **Update roles** button
- **Link:** "Back to list" → `/admin/users`
- **Flash:** `message` after update

**Functionality**

- Updates only the roles for that user (no password change).
- Submit → POST `/admin/users/{id}/roles` with selected `roleIds`.

---

### 3.8 Permissions (RBAC)

| Field | Value |
|-------|--------|
| **URL** | `GET /admin/permissions` (list), `GET /admin/permissions/new` (create), `GET /admin/permissions/{id}/edit` (edit) |
| **Templates** | `permissions.html`, `permission-form.html` |
| **Access** | ADMIN only |

**UI**

- **List:** Table with Name, Description, Internal (Yes/No), Actions (Edit, Delete). Button "Add Permission". Links to User Management, Roles, Dashboard.
- **Form (create/edit):** Name (required), Description, Internal (checkbox). Create → POST `/admin/permissions`. Update → POST `/admin/permissions/{id}`.
- **Delete:** POST `/admin/permissions/{id}/delete` with confirmation. Fails if permission is assigned to any role.

**Behaviour**

- Permissions have optional description and internal flag (system-defined). Delete only allowed when no role has the permission.

---

### 3.9 Roles (RBAC)

| Field | Value |
|-------|--------|
| **URL** | `GET /admin/roles` (list), `GET /admin/roles/new` (create), `GET /admin/roles/{id}/edit` (edit) |
| **Templates** | `roles.html`, `role-form.html` |
| **Access** | ADMIN only |

**UI**

- **List:** Table with Name, Description, Internal, # Permissions, Actions (Edit, Delete). Button "Add Role". Links to User Management, Permissions, Dashboard.
- **Form (create/edit):** Name (required), Description, Internal (checkbox), Permissions (checkboxes for all permissions). Create → POST `/admin/roles`. Update → POST `/admin/roles/{id}`.
- **Delete:** POST `/admin/roles/{id}/delete` with confirmation. Fails if any user has the role.

**Behaviour**

- Roles have optional description and internal flag. Multiple permissions can be assigned per role. User management uses these roles for assignment (multiple roles per user).

---

## 4. Error page

| Field | Value |
|-------|--------|
| **URL** | Shown when an unhandled error or validation/access error is rendered |
| **Template** | `error.html` |

**UI**

- **Heading:** "Error"
- **Message:** e.g. "An unexpected error occurred. Please try again." or validation/access message
- **Status:** e.g. "Status: 500" or 400
- **Links:** "Back to Dashboard", "Login"

**Functionality**

- Used by global exception handler for validation errors, access denied, and generic exceptions.

---

## 5. URL reference (quick list)

| Method | URL | Purpose |
|--------|-----|---------|
| GET | `/login` | Show login form |
| POST | `/login` | Process login (Spring Security) |
| GET | `/otp/verify` | Show OTP form |
| POST | `/otp/verify` | Validate OTP and complete login |
| POST | `/otp/resend` | Resend OTP |
| GET | `/dashboard` | Dashboard home |
| GET | `/config` | List configurations |
| GET | `/config/smartler` | Property config (config-smartler.xml) view/edit |
| POST | `/config/smartler` | Save or validate property config (ADMIN only) |
| GET | `/config/new` | New configuration form |
| POST | `/config` | Create configuration |
| GET | `/config/{id}/edit` | Edit configuration form |
| POST | `/config/{id}` | Update configuration |
| POST | `/config/{id}/delete` | Delete configuration |
| GET | `/admin/users` | User management list |
| GET | `/admin/users/new` | Create user form |
| POST | `/admin/users` | Create user |
| GET | `/admin/users/{id}/edit-roles` | Edit user roles form |
| POST | `/admin/users/{id}/roles` | Update user roles |
| POST | `/admin/users/{id}/toggle-enabled` | Enable/disable user |
| GET | `/admin/permissions` | List permissions |
| GET | `/admin/permissions/new` | New permission form |
| POST | `/admin/permissions` | Create permission |
| GET | `/admin/permissions/{id}/edit` | Edit permission form |
| POST | `/admin/permissions/{id}` | Update permission |
| POST | `/admin/permissions/{id}/delete` | Delete permission |
| GET | `/admin/roles` | List roles |
| GET | `/admin/roles/new` | New role form |
| POST | `/admin/roles` | Create role |
| GET | `/admin/roles/{id}/edit` | Edit role form |
| POST | `/admin/roles/{id}` | Update role |
| POST | `/admin/roles/{id}/delete` | Delete role |
| POST | `/logout` | Logout (Spring Security) |

---

## 6. Templates and layout

| Template | Purpose |
|----------|---------|
| `fragments/header.html` | Head (title, CSS), nav bar (Dashboard, Configuration, Permissions, Roles, User Management, Logout) with `sec:authorize` |
| `fragments/footer.html` | Footer (e.g. copyright) |
| `fragments/layout.html` | Optional layout with head, header, main, footer |
| `login.html` | Login page |
| `otp-verification.html` | OTP verification page |
| `dashboard.html` | Dashboard |
| `configuration.html` | Configuration list |
| `configuration-form.html` | Create/edit configuration |
| `smartler-config.html` | Property config (config-smartler.xml) raw XML editor |
| `user-management.html` | User list and actions |
| `user-form.html` | Create user |
| `user-roles-form.html` | Edit user roles |
| `permissions.html` | Permission list |
| `permission-form.html` | Create/edit permission |
| `roles.html` | Role list |
| `role-form.html` | Create/edit role (with permission checkboxes) |
| `error.html` | Generic error page |

Static assets (e.g. `static/css/style.css`) are used for basic styling.

---

## 7. Default credentials (after first run)

| Field | Value |
|-------|--------|
| **Email** | `admin@example.com` |
| **Password** | `admin123` |
| **OTP (if static OTP enabled)** | `123456` |

Change the default password after first login. For production, remove or leave empty `app.otp.static-code` so only email OTP is used.
