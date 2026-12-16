# Oboshor (অবসর) Android App (.apk) — Cloud Build via GitHub Actions

This repository builds a native-feeling Android `.apk` for **https://oboshor.ct.ws/** with:
- **Native Coffee-Themed Splash Screen**
- **5-Tab Native Bottom Navigation Bar** (`Home`, `Menu`, `Book Table`, `Rewards`, `Admin`) that smoothly scrolls between sections on the homepage without reloading and automatically hides the redundant top website hamburger navbar inside the app
- **Swipe-Down Pull-to-Refresh** & **Branded Offline Retry Screen**
- **Native Support** for WhatsApp (`wa.me`), Google Maps directions, camera/gallery uploads, and PDF invoice printing

---

## How to Generate `Oboshor_Cafe.apk` Free in the Cloud (No Android Studio Needed)

1. **Create a Free GitHub Account & New Repository**
   - Go to [github.com](https://github.com) and click **New repository** (e.g., `oboshor-cafe-app`).
   - Set it to **Public** or **Private** and click **Create repository**.

2. **Upload All Files from This ZIP**
   - Extract this ZIP file on your computer.
   - On your new GitHub repository page, click **uploading an existing file** (or push via Git).
   - Drag and drop all extracted files and folders—making sure the `.github/workflows/build-apk.yml` folder is included!
   - Click **Commit changes**.

3. **Download Your Compiled `.apk`**
   - Click the **Actions** tab at the top of your GitHub repository.
   - Click on the running workflow (**Build Oboshor Cafe Android APK**) and wait ~2–3 minutes until the green checkmark appears.
   - Scroll down to **Artifacts** and click **Oboshor_Cafe_APK** to download `Oboshor_Cafe.apk`.

4. **Install on Android**
   - Transfer `Oboshor_Cafe.apk` to your Android phone, tap it, allow *Install from Unknown Sources* if prompted, and launch **Oboshor (অবসর)**.
