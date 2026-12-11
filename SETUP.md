# Prism CI & APK Setup Guide

You do not need Android Studio or a PC to build or install Prism. GitHub Actions builds every commit and tag for you.

---

## 1. Create a Signing Keystore (Using Termux on Android)

Signing both debug and release builds with the same keystore lets every new APK install cleanly over the previous one without uninstalling.

1. Install **Termux** (from F-Droid or GitHub) and open it.
2. Install OpenJDK 17:
   ```bash
   pkg update && pkg install -y openjdk-17
   ```
3. Generate your keystore (replace the passwords with your own strong passwords):
   ```bash
   keytool -genkeypair -v \
     -keystore prism-release.jks \
     -alias prism \
     -keyalg RSA \
     -keysize 2048 \
     -validity 10000
   ```
4. Convert the keystore to a single-line base64 string:
   ```bash
   base64 -w 0 prism-release.jks > prism-base64.txt
   cat prism-base64.txt
   ```
5. Copy that entire base64 string (no line breaks).

> **Important:** Back up `prism-release.jks`, your alias, and both passwords in a password manager or encrypted cloud drive. If you lose this keystore, Android will refuse to install future updates over your existing Prism app without uninstalling first.

---

## 2. Add the 4 GitHub Secrets

Open your repository on GitHub in your mobile browser:

1. Tap **Settings** → **Secrets and variables** → **Actions** → **New repository secret**.
2. Add these 4 secrets:
   - `KEYSTORE_BASE64`: the single-line base64 output from step 4.
   - `KEYSTORE_PASSWORD`: the keystore password you entered.
   - `KEY_ALIAS`: `prism` (or whatever alias you chose).
   - `KEY_PASSWORD`: the key password you entered.

*(Note: If you have not added the secrets yet, debug builds still succeed using the runner's default debug key—just uninstall before switching to your permanent key later.)*

---

## 3. Download & Install a Build on Your Phone

1. Open your repo on GitHub → tap the **Actions** tab.
2. Tap the latest **Build & Release Prism** run.
3. Scroll down to **Artifacts** and tap **Prism-debug-\<run_number\>** to download the `.zip`.
4. Open the `.zip` in your phone's Files app to extract `app-debug.apk`.
5. Tap the `.apk` file and confirm **Install** / **Update**.

---

## 4. Publish a Release (`v*` Tag)

Push a version tag to build `Prism-vX.Y.Z.apk` and publish a GitHub Release automatically:

```bash
git tag v1.0.0
git push origin v1.0.0
```

- Tags containing `beta` or `rc` (for example `v1.0.0-beta.1` or `v1.0.0-rc1`) are automatically marked as **Pre-release**.
- Download the `.apk` directly from the **Releases** page on GitHub (no unzipping needed).
