# 📦 GitHub Repo Setup — Copy/Paste Guide

Everything you need to publish FitCore. Just copy these into GitHub's "New repository" form.

## Repository name
```
FitCore
```

## Description (short — goes in the repo header)
```
🏃 FitCore — a fully offline Android health & fitness tracker. Background step counting, BMI/BMR/TDEE analysis, progress charts & water tracking. Built with Kotlin, Jetpack Compose, Material 3, MVVM, Hilt & Room.
```

## Topics / Tags (add under repo → ⚙️ Settings → Topics)
```
android
kotlin
jetpack-compose
material3
mvvm
hilt
room
fitness-tracker
health-app
step-counter
offline-first
coroutines
flow
android-app
```

## Recommended settings
- Visibility: **Public** (for portfolio) — or Private if you prefer
- ✅ Add README (already included — `README.md`)
- ✅ Add .gitignore (already included)
- ✅ License: MIT (already included — `LICENSE`)

---

## 🚀 Push commands (run inside the FitCore folder)

```bash
git init
git add .
git commit -m "Initial commit — FitCore v1.0.0 (offline health & fitness tracker)"
git branch -M main
git remote add origin https://github.com/<your-username>/FitCore.git
git push -u origin main
```

Replace `<your-username>` with your GitHub handle.

---

## 📸 Before publishing (optional but recommended)
- Add 2-3 screenshots to a `/screenshots` folder and embed them in the README
- Take shots of: Dashboard (step ring), Health Analysis, Progress charts, Settings (with the watermark)

## 💡 Portfolio note
This is your **first shipped product** — feature it prominently. Mention:
- Fully offline / privacy-first design
- Background foreground-service architecture
- 34 passing unit tests on the health calculators
- Clean MVVM + Hilt + Room architecture
