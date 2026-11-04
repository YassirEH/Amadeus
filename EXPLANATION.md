# Amadeus App: How It Works (Beginner's Guide)

This guide explains the whole project: what each file does, how the 5 screens are connected, and in particular what **Intent** and **SharedPreferences** are and why the app uses them.

---

## 1. The big picture

The app has **5 screens**. In Android, each screen is an **Activity**.

```
┌──────────────┐  Register   ┌──────────────┐   OK (all valid)   ┌──────────────┐
│ 1. Welcome   │ ──────────► │ 2. Register  │ ─────────────────► │ 3. Confirm   │
│ MainActivity │ ◄────────── │              │ ◄───────────────── │              │
└──────────────┘    Back     └──────────────┘      Cancel        └──────────────┘
      │  ▲                                                              │
Login │  │ Cancel                                                       │ OK
      ▼  │                                                              │ (save data)
┌──────────────┐ ◄──────────────────────────────────────────────────────┘
│ 4. Login     │
└──────────────┘
      │ OK (email + password correct)
      ▼
┌──────────────┐
│ 5. Hello     │  "Hello, First Last."
└──────────────┘
```

| # | Screen | Java file | Layout file |
|---|--------|-----------|-------------|
| 1 | Welcome (logo, Login, Register) | `MainActivity.java` | `activity_main.xml` |
| 2 | Registration form | `RegisterActivity.java` | `activity_register.xml` |
| 3 | Confirm your data | `ConfirmActivity.java` | `activity_confirm.xml` |
| 4 | Login | `LoginActivity.java` | `activity_login.xml` |
| 5 | Amadeus says hello | `HelloActivity.java` | `activity_hello.xml` |

---

## 2. Where everything lives

```
app/src/main/
├── AndroidManifest.xml          ← list of all screens (Activities) in the app
├── java/com/example/amadeus/    ← the Java code (the "logic")
│   ├── MainActivity.java
│   ├── RegisterActivity.java
│   ├── ConfirmActivity.java
│   ├── LoginActivity.java
│   ├── HelloActivity.java
│   ├── UserPrefs.java           ← names (keys) of the saved data
│   └── Screens.java             ← small helper for the status bar spacing
└── res/                         ← "resources": everything that is not Java code
    ├── layout/                  ← the look of each screen (XML)
    ├── values/
    │   ├── strings.xml          ← all the text shown in the app
    │   ├── colors.xml           ← the orange / black colors
    │   └── themes.xml           ← global style (buttons, text fields...)
    ├── color/box_stroke.xml     ← text field border color (orange when focused)
    ├── drawable/                ← backgrounds (gradient, framed panel)
    └── drawable-nodpi/          ← the images: amadeus_logo.png, amadeus_avatar.png
```

### Java code vs. XML layout

Every screen has two parts:

- **The layout (XML)** describes *what the screen looks like*: buttons, text fields, images, and where they go.
- **The Activity (Java)** describes *what the screen does*: what happens when you press a button, checking the form, and so on.

Java connects to the XML in two steps:

```java
setContentView(R.layout.activity_register);   // "use this XML as my screen"
Button ok = findViewById(R.id.btnOk);          // "find the view whose id is btnOk"
```

`R` is a class that Android generates automatically. Every resource gets an ID in it:
- `R.layout.activity_register` → the file `res/layout/activity_register.xml`
- `R.id.btnOk` → the view with `android:id="@+id/btnOk"`
- `R.string.err_required` → the text `<string name="err_required">` in `strings.xml`

### The Manifest

`AndroidManifest.xml` is the app's ID card. **Every Activity must be declared there**, or the app crashes when you try to open it.

```xml
<activity android:name=".MainActivity" android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
<activity android:name=".RegisterActivity" android:exported="false" />
...
```

- The `<intent-filter>` with `MAIN` + `LAUNCHER` means: *"this is the first screen, put an icon for it on the phone's home screen."* Only `MainActivity` has it.
- `exported="false"` means other apps can't open that screen. Only our own app can.

---

## 3. Intent: moving between screens and carrying data

### What is an Intent?

An **Intent** is a *message* that says **"I want to do something."** Most often that something is **"open this screen."**

Think of it like a letter:
- the **address** = which screen to open
- the **contents** = data you put inside (called **extras**)

### Why do we need it?

In Android you **never** create a screen yourself with `new RegisterActivity()`. Android creates and manages screens for you. You can only **ask** Android to open one, and the Intent is how you ask.

### Use 1: just opening a screen

From `MainActivity.java`:

```java
findViewById(R.id.btnRegister).setOnClickListener(v ->
        startActivity(new Intent(this, RegisterActivity.class)));
```

Read it as: *"When Register is clicked, create an Intent that goes from **this** screen to **RegisterActivity**, and start it."*

- `new Intent(this, RegisterActivity.class)`: `this` = where we are now, `RegisterActivity.class` = where we want to go.
- `startActivity(intent)`: tells Android to open it.

This is called an **explicit Intent**, because we name the exact screen we want.

### Use 2: sending data to the next screen (extras)

The Confirm screen has to show what the user typed on the Register screen. But each screen is separate, so Confirm can't read Register's text fields. **We have to send the data inside the Intent.**

In `RegisterActivity.java` (sending):

```java
Intent intent = new Intent(this, ConfirmActivity.class);
intent.putExtra(UserPrefs.FIRST_NAME, firstName);   // key, value
intent.putExtra(UserPrefs.LAST_NAME, lastName);
intent.putExtra(UserPrefs.EMAIL, email);
intent.putExtra(UserPrefs.PASSWORD, password);
intent.putExtra(UserPrefs.GENDER, gender);
intent.putStringArrayListExtra(UserPrefs.LANGUAGES, languages);  // a list of strings
startActivity(intent);
```

In `ConfirmActivity.java` (receiving):

```java
Intent data = getIntent();                                   // the Intent that opened me
String firstName = data.getStringExtra(UserPrefs.FIRST_NAME); // read by the same key
ArrayList<String> languageList = data.getStringArrayListExtra(UserPrefs.LANGUAGES);
```

Extras work like a dictionary: you store a value under a **key** (a name), and the other screen reads it back **using the same key**. That's why the keys are written once in `UserPrefs.java`:

```java
static final String FIRST_NAME = "first_name";
static final String EMAIL = "email";
...
```

If you typed `"first_name"` in one file and `"firstname"` in another, you'd get `null` and the data would silently disappear. Using constants prevents that typo.

The same thing happens two more times in the app:
- **Confirm → Login**: sends the email so the Login field is already filled in.
- **Login → Hello**: sends the first and last name so Amadeus can say "Hello, Rintaro Okabe."

### Use 3: going back (the "back stack")

Android keeps the open screens in a **stack**, like a pile of plates. Opening a screen puts a new plate on top. Going back removes the top plate.

```
Open Welcome            → [Welcome]
Press Register          → [Welcome, Register]
Press OK                → [Welcome, Register, Confirm]
Press Cancel (finish()) → [Welcome, Register]      ← the form is still filled in!
```

**`finish()`** closes the current screen (removes the top plate). That's why:
- **Cancel** on Confirm is just `finish()`: you land back on Register **with everything still typed in**, because Register was never closed.
- **Back** on Register is `finish()`: you land back on Welcome.

### Use 4: Intent flags (jumping back several screens)

When you press **OK** on Confirm, we want to go to Login, but we don't want Register and Confirm left in the stack behind it. Otherwise pressing the phone's back button on Login would take you back into the form.

From `ConfirmActivity.java`:

```java
Intent home = new Intent(this, MainActivity.class)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
Intent login = new Intent(this, LoginActivity.class)
        .putExtra(UserPrefs.EMAIL, email);
startActivities(new Intent[]{home, login});
```

- **`FLAG_ACTIVITY_CLEAR_TOP`**: "if Welcome is already in the stack, go back to it and **close everything above it**."
- **`FLAG_ACTIVITY_SINGLE_TOP`**: "reuse the existing Welcome screen instead of creating a second one."
- **`startActivities(...)`** opens several screens in order: first back to Welcome (clearing Register + Confirm), then Login on top.

```
Before: [Welcome, Register, Confirm]
After:  [Welcome, Login]
```

The **Cancel** button on Login and the **Disconnect** button on Hello use the same `CLEAR_TOP | SINGLE_TOP` trick to return to Welcome.

---

## 4. SharedPreferences: saving data permanently

### The problem

Intent extras only live **while you move between screens**. As soon as the app is closed, they're gone.

But Login needs to know the email and password the user registered with, maybe **days later**, after the phone was restarted. We need to **store** the data somewhere permanent.

### What is SharedPreferences?

**SharedPreferences** is Android's simplest way to **save small pieces of data on the phone**. It's a little **key → value** storage, like a notebook:

```
first_name → "Rintaro"
last_name  → "Okabe"
email      → "okabe@lab.jp"
password   → "elpsy"
gender     → "Male"
languages  → "English, Japanese"
```

Behind the scenes Android saves it as a small XML file inside the app's private folder (`/data/data/com.example.amadeus/shared_prefs/amadeus_user.xml`). It stays there after the app is closed, until the app is uninstalled or its data is cleared.

### Saving (in `ConfirmActivity.java`, when you press OK)

```java
getSharedPreferences(UserPrefs.FILE, MODE_PRIVATE)   // open the "amadeus_user" notebook
        .edit()                                      // start writing
        .putString(UserPrefs.FIRST_NAME, firstName)
        .putString(UserPrefs.LAST_NAME, lastName)
        .putString(UserPrefs.EMAIL, email)
        .putString(UserPrefs.PASSWORD, password)
        .putString(UserPrefs.GENDER, gender)
        .putString(UserPrefs.LANGUAGES, languages)
        .apply();                                    // save!
```

- `getSharedPreferences("amadeus_user", MODE_PRIVATE)`: opens (or creates) the storage file. `MODE_PRIVATE` means only this app can read it.
- `.edit()`: you can't write directly; you first get an **editor**.
- `.putString(key, value)`: writes a value. There are also `putInt`, `putBoolean`, `putFloat`, `putLong`, `putStringSet`.
- `.apply()`: **saves**. Without it, nothing is saved. (`apply()` saves in the background. `commit()` does the same thing but waits until it's finished, which can freeze the screen briefly. Prefer `apply()`.)

Languages are a list, so before saving we join them into one string: `"English, Japanese"`.

### Reading (in `LoginActivity.java`, when you press OK)

```java
SharedPreferences prefs = getSharedPreferences(UserPrefs.FILE, MODE_PRIVATE);
String savedEmail = prefs.getString(UserPrefs.EMAIL, null);
String savedPassword = prefs.getString(UserPrefs.PASSWORD, null);
```

`getString(key, defaultValue)`: the second value is what you get **if nothing was saved yet**. We use `null` so we can detect "nobody has registered":

```java
if (savedEmail == null) {
    Toast.makeText(this, R.string.err_no_account, Toast.LENGTH_SHORT).show();
    return;
}
```

Then we compare what the user typed with what was saved:

```java
if (savedEmail.equalsIgnoreCase(email) && savedPassword != null
        && savedPassword.equals(password)) {
    // correct → open the Hello screen
} else {
    tilPassword.setError(getString(R.string.err_login));   // "Incorrect email or password"
}
```

- Emails are compared with `equalsIgnoreCase`, so `Okabe@Lab.jp` = `okabe@lab.jp`.
- Passwords are compared with `equals` (exact match, case matters).
- ⚠️ In Java, always compare text with `.equals(...)`, **never** with `==`. `==` checks whether it's the same object in memory, not the same text.

### Important: this app stores only ONE user

Each new registration **overwrites** the previous one, because it's always the same keys in the same file. That's fine for this exercise. A real app with many users would use a database (SQLite / Room) or a server.

### ⚠️ Security note

The password is saved **as plain text**. That's OK for learning, but a real app should **never** do this. Real apps send passwords to a server, which stores a *hash* (a scrambled version that can't be reversed).

---

## 5. Intent vs. SharedPreferences: when to use which?

| | **Intent extras** | **SharedPreferences** |
|---|---|---|
| Purpose | Pass data **to the next screen** | **Save** data on the phone |
| How long it lives | Only while moving between screens | Until the app is uninstalled or data is cleared |
| Survives closing the app? | ❌ No | ✅ Yes |
| Example in this app | Register → Confirm (show the form data) | Confirm saves the account, Login checks it |
| Analogy | A note you hand to someone | A notebook you keep in a drawer |

**Why use both?**
- Register → Confirm uses an **Intent**, because the data isn't confirmed yet. If the user presses Cancel, nothing should be saved.
- Confirm (OK) → **SharedPreferences**, because now the user has confirmed and we want to keep the account.
- Login reads from **SharedPreferences**, because the registration could have happened long ago.
- Login → Hello uses an **Intent** again, just to pass the name to display.

---

## 6. Each screen, step by step

### Screen 1: Welcome (`MainActivity`)
Shows the logo and two buttons. Each button opens a screen with an Intent. That's all it does.

### Screen 2: Register (`RegisterActivity`)

When you press **OK**, `onOkClicked()` runs:

1. **Reads the text** from each field. `.trim()` removes spaces at the start and end, so a field containing only spaces counts as empty.
2. **Checks that nothing is empty** with the helper `require(...)`. If a field is empty, it shows "This field is required" under it (`setError`).
3. **Checks the email format** with Android's built-in `Patterns.EMAIL_ADDRESS`.
4. **Checks password == confirmation** with `.equals(...)`.
5. **Gender (RadioGroup)**: `rgGender.getCheckedRadioButtonId()` returns `-1` if no radio button is selected. A RadioGroup automatically allows only one choice.
6. **Languages (CheckBoxes)**: loops over all 6 checkboxes and keeps the checked ones. At least one is required. Unlike radio buttons, several checkboxes can be checked at once.
7. If something is wrong → shows a **Toast** (the small popup at the bottom) and stops (`return`).
8. If everything is OK → packs the data into an **Intent** and opens Confirm.

The **Back** button simply calls `finish()`.

### Screen 3: Confirm (`ConfirmActivity`)
1. Reads the data from the Intent (`getIntent().getStringExtra(...)`) and puts it into the TextViews.
2. The password is shown as dots (`mask(...)` replaces each character with `•`).
3. **Cancel** → `finish()`: back to the form, still filled in.
4. **OK** → saves to **SharedPreferences**, then goes to Login (see the Intent flags section).

### Screen 4: Login (`LoginActivity`)
1. If an email was sent in the Intent (coming from Confirm), it's pre-filled.
2. **Cancel** → back to Welcome.
3. **OK** → checks the fields aren't empty, reads SharedPreferences, compares. If correct, it opens Hello with the name in the Intent and calls `finish()`, so the back button doesn't return to the Login screen.

### Screen 5: Hello (`HelloActivity`)
1. Reads the first and last name from the Intent.
2. Builds the message from `strings.xml`: `Hello, %1$s %2$s.` where `%1$s` is replaced by the first name and `%2$s` by the last name.
3. **Typewriter effect**: a `Handler` shows one more letter every 35 milliseconds (`postDelayed`). Tapping the text shows it all at once.
4. In `onDestroy()` we stop the Handler (`removeCallbacks`), so it doesn't keep running after the screen is closed.
5. **Disconnect** → back to Welcome.

---

## 7. The design (Steins;Gate 0 Amadeus style)

Everything visual lives in `res/`, so you can change the look **without touching Java**:

- **Colors**: `res/values/colors.xml`. Change `amadeus_orange` to change the accent everywhere.
- **Global style**: `res/values/themes.xml` defines how all buttons and text fields look (orange, sharp corners, monospace font). Because it's set in the theme, every screen gets it automatically.
- **Text**: `res/values/strings.xml`. All the text is here, never typed directly in Java or XML layouts. This makes it easy to translate the app later (for example, add `values-fr/strings.xml` for French).
- **Images**: `res/drawable-nodpi/amadeus_logo.png` and `amadeus_avatar.png`. To change an image, replace the file and keep the same name.
- **Backgrounds**: `res/drawable/bg_amadeus.xml` is the dark background with an orange glow; `bg_panel.xml` is the dark box with an orange border.

### What is `Screens.applyInsets(...)`?
Recent Android versions draw the app **behind** the status bar (clock, battery) and the navigation bar. This helper adds just enough padding so your buttons and text aren't hidden under them, or under the keyboard. You don't need to change it.

---

## 8. Glossary

| Word | Meaning |
|---|---|
| **Activity** | One screen of the app |
| **Layout** | XML file describing what a screen looks like |
| **View** | Anything on screen: button, text, image, text field... |
| **`findViewById`** | Gets a View from the layout so Java can use it |
| **Listener** (`setOnClickListener`) | Code that runs when something happens (e.g. a click) |
| **Intent** | A message asking Android to open a screen, optionally carrying data |
| **Extra** | One piece of data put inside an Intent (`putExtra` / `getStringExtra`) |
| **Back stack** | The pile of open screens; back removes the top one |
| **`finish()`** | Closes the current screen |
| **SharedPreferences** | Small permanent key → value storage on the phone |
| **`apply()`** | Saves the changes made to SharedPreferences |
| **Toast** | Small popup message at the bottom of the screen |
| **Manifest** | File listing all the Activities and app settings |
| **`R`** | Auto-generated class with an ID for every resource |
| **TextInputLayout** | Material Design text field with a floating label and error message |
| **RadioGroup** | Group of radio buttons: only one can be selected |
| **CheckBox** | A box that can be checked; several can be checked at once |

---

## 9. Try it yourself (good exercises)

1. **Add a language**: add a `<CheckBox>` in `activity_register.xml`, add its text in `strings.xml`, and add it to the `languageBoxes` array in `RegisterActivity.java`.
2. **Change the accent color**: edit `amadeus_orange` in `colors.xml`.
3. **Show the languages on the Hello screen**: read `UserPrefs.LANGUAGES` from SharedPreferences in `HelloActivity` and add it to the message.
4. **Minimum password length**: in `onOkClicked()`, add a check like `if (password.length() < 6)` and show an error.
5. **See the saved file**: in Android Studio, open **View → Tool Windows → Device Explorer**, go to `/data/data/com.example.amadeus/shared_prefs/`, and open `amadeus_user.xml` to see exactly what SharedPreferences stored.
