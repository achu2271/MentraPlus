# Mentra+ 🚀

**An Elite Student Growth & Wellness Companion Powered by Jetpack Compose & Gemini API**

---

## 🎨 Design System & Aesthetic Vision

Mentra+ is designed with a high-fidelity visual layer influenced by elite modern workspace products like **Linear.app**, **Arc Browser**, and **Headspace**. It moves beyond generic UI templates into a sleek, immersive dark-space portal engineered with consistent density, tactile interactions, and robust typography hierarchy.

- **Deep Space Palette**: Seamless combination of `#050816` (Deep Navy Background) and `#0D122B` (Navy Solid Surfaces) contrasted against luminous electric purple accents (`#8B5CF6`) and cyberpunk neon cyan highlights (`#06B6D4`).
- **Glassmorphism**: Soft glass navigation elements utilizing backdrop blend alpha layers (`60-80%` opacity) bordered with subtle electric neon lines.
- **Micro-interactions**: Enhanced Material 3 tactile indicators matching high-end native interactions.

---

## ✨ Features & Functionality

1. **Daily Brief (Dashboard)**: Immersive, quick-to-scan summary of your current mental clarity, dynamic metrics, and personalized wellness suggestions.
2. **Reflection (Workspace)**: A private journal tracking daily triumphs, situational stressors, and active focus benchmarks.
3. **Growth Journey**: Elevate your level as you build mindful streaks and maintain your daily mental flow!
4. **AI Coach Chat (Integrates Gemini Pro)**: Direct companion chat to analyze your journals, contextualize stress drivers, and offer tailored support.
5. **Community Circles**: Supportive spaces to connect, read, and share anonymous feedback or insights with peers.
6. **Wellness Insights**: Data-driven breakdowns of stressors, energy levels, and focused study blocks.

---

## 🛠️ Configuration & Gemini Integration

To unlock the **AI Coach Companion**, you need to provide a valid **Gemini API Key**.

### Setup Instructions via AI Studio:
1. Locate the **Secrets Panel** in your AI Studio interface.
2. Create a new variable named `GEMINI_API_KEY`.
3. Paste your official key from Google AI Studio and click **Save**.
4. The Gradle workspace will securely inject the key via `BuildConfig` during the automated compilation cycle!

---

## 🏗️ Technical Stack

- **UI Framework**: 100% Jetpack Compose (Kotlin)
- **Design Paradigm**: Material Design 3 (M3) as a base layer customized with bespoke themes
- **State Management**: Kotlin Coroutines, architectural MVVM patterns, and safe state flows
- **AI Logic**: RESTful Gemini Client wrapper executing clean asynchronous networking

---

## 📂 Project Structure

```text
/app/src/main/java/com/example/
├── api/
│   └── GeminiApi.kt            # Gemini chat/analysis integration
├── data/
│   └── (Models, DB, and persistent structures)
└── ui/
    ├── theme/
    │   ├── Color.kt            # Premium theme colors
    │   ├── Theme.kt            # Global theme provider forcing dark mode
    │   └── Type.kt             # Design system typography
    ├── JournalScreen.kt        # Reflection hub & journaling
    ├── JourneyScreen.kt        # Streak progress mapping
    ├── MentraUi.kt             # Navigation container & core dashboard
    ├── MentraViewModel.kt      # State orchestrator & business logic
    └── ProfileScreen.kt        # Settings & personal preferences
```

---

## 🛡️ License

This project is licensed under the MIT License - see the `LICENSE` file for details.
