# ClinicNow Backend (Spring Boot)

A real Spring Boot REST API for the ClinicNow healthcare app. It handles **authentication (JWT)**,
**clinics**, and the **live patient queue**, backed by a real SQL database. This is the focused
core that demonstrates a working Spring Boot backend — the rest of the ClinicNow app keeps working as-is.

---

## What you need installed

Only one thing: a **Java JDK, version 17 or newer**.

Check what you have by running this in a terminal:

```
java -version
```

If it says 17 or higher, you're good. If Java isn't installed, download **Temurin JDK 21**
from https://adoptium.net (free), install it, and check again.

You do **not** need to install Maven separately — IntelliJ has it built in.

---

## How to run it (easiest path — IntelliJ)

1. Open **IntelliJ IDEA** (Community Edition is free: https://www.jetbrains.com/idea/download).
2. **File -> Open** and select this `clinicnow-backend` folder.
3. IntelliJ detects the Maven project and downloads the dependencies automatically
   (needs internet, takes 1-2 minutes the first time). Wait for it to finish.
4. Open `src/main/java/ng/clinicnow/backend/ClinicNowBackendApplication.java`.
5. Click the green **Run** triangle next to `public static void main`.
6. When you see `Started ClinicNowBackendApplication` in the console, the server is live at
   **http://localhost:8080**.

### Alternative (terminal, if you have Maven installed)

```
cd clinicnow-backend
mvn spring-boot:run
```

---

## Verify it works in 30 seconds

Open a browser and go to: **http://localhost:8080/api/clinics**

You should see a JSON list of the five seeded Nigerian clinics. If you see that, the backend works.

You can also browse the live database at **http://localhost:8080/h2-console**
(set JDBC URL to `jdbc:h2:mem:clinicnow`, user `sa`, no password).

---

## Demo accounts (already seeded)

| Role    | Email             | Password   |
|---------|-------------------|------------|
| Patient | patient@clinicnow.ng   | password   |
| Staff   | staff@clinicnow.ng     | password   |

---

## The API endpoints

### Auth (public)
- `POST /api/auth/register` — body: `{ "fullName", "email", "password", "phone", "role" }` (role = `PATIENT` or `STAFF`)
- `POST /api/auth/login` — body: `{ "email", "password" }` -> returns `{ "token", "userId", "fullName", "email", "role" }`

### Clinics (public)
- `GET /api/clinics` — list all clinics
- `GET /api/clinics/{id}` — one clinic

### Queue (requires `Authorization: Bearer <token>` header)
- `POST /api/queue/join` — body: `{ "clinicId": 1 }` -> joins the queue, returns your number + position
- `GET /api/queue/me` — your current queue entry and live position
- `GET /api/queue/clinic/{clinicId}` — the waiting list for a clinic (for staff dashboard)
- `POST /api/queue/{entryId}/call` — staff calls a patient
- `POST /api/queue/{entryId}/done` — staff marks a patient seen
- `POST /api/queue/{entryId}/noshow` — staff marks a no-show

---

## Connecting your Flutter app

The phone talks to this backend over HTTP. Two important notes on the base URL:

- **Android emulator:** use `http://10.0.2.2:8080` (the emulator's alias for your computer's localhost).
- **Real phone on the same Wi-Fi:** use `http://YOUR-LAPTOP-IP:8080` (e.g. `http://192.168.1.5:8080`).
  Find your IP with `ipconfig` (Windows) or `ifconfig` (Mac/Linux).

Add `http` to your Flutter `pubspec.yaml` (`flutter pub add http`), then a simple API client looks like this:

```dart
import 'dart:convert';
import 'package:http/http.dart' as http;

class ClinicNowApi {
  // Android emulator -> 10.0.2.2 ; real device -> your laptop's LAN IP
  static const String baseUrl = 'http://10.0.2.2:8080';
  static String? token; // set this after login

  static Map<String, String> _headers() => {
        'Content-Type': 'application/json',
        if (token != null) 'Authorization': 'Bearer $token',
      };

  static Future<Map<String, dynamic>> login(String email, String password) async {
    final res = await http.post(
      Uri.parse('$baseUrl/api/auth/login'),
      headers: _headers(),
      body: jsonEncode({'email': email, 'password': password}),
    );
    if (res.statusCode != 200) {
      throw Exception('Login failed: ${res.body}');
    }
    final data = jsonDecode(res.body) as Map<String, dynamic>;
    token = data['token'] as String;
    return data;
  }

  static Future<List<dynamic>> getClinics() async {
    final res = await http.get(Uri.parse('$baseUrl/api/clinics'), headers: _headers());
    return jsonDecode(res.body) as List<dynamic>;
  }

  static Future<Map<String, dynamic>> joinQueue(int clinicId) async {
    final res = await http.post(
      Uri.parse('$baseUrl/api/queue/join'),
      headers: _headers(),
      body: jsonEncode({'clinicId': clinicId}),
    );
    return jsonDecode(res.body) as Map<String, dynamic>;
  }

  static Future<Map<String, dynamic>> myQueue() async {
    final res = await http.get(Uri.parse('$baseUrl/api/queue/me'), headers: _headers());
    return jsonDecode(res.body) as Map<String, dynamic>;
  }
}
```

**Live queue without WebSockets:** call `ClinicNowApi.myQueue()` on a timer every few seconds while the
patient is on the queue-status screen. That's "polling" — it looks identical to real-time in a demo.

> **Note on Android and plain HTTP:** Android blocks non-HTTPS traffic by default. For local
> testing, add `android:usesCleartextTraffic="true"` to the `<application>` tag in
> `android/app/src/main/AndroidManifest.xml`.

---

## Switching from H2 to PostgreSQL (optional, for later)

The app uses an in-memory H2 database so it runs with zero setup and resets each restart — ideal
for a demo. To use a persistent PostgreSQL database (e.g. a free one from Neon or Supabase),
swap the four `spring.datasource.*` lines in `application.properties` for your Postgres URL and
credentials, and add the PostgreSQL driver to `pom.xml`. The rest of the code does not change.

---

## What this covers vs. the full app

**In this backend:** auth + JWT, clinics, live queue (join, position, staff call/done/no-show),
seeded Nigerian clinic data and demo accounts.

**Still on the existing app / not yet migrated:** teleconsult, Paystack payments, medical records,
health card, reminders. These can be added as more Spring Boot endpoints later using the exact same
patterns shown here (an entity, a repository, a service, a controller).
