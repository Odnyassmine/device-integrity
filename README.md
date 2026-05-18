# 🛡️ DeviceIntegrityScorer

> **A professional Android cybersecurity audit tool for real-time device risk assessment.**  
> Detects root access, emulator environments, debug configurations, dangerous apps, and more — entirely on-device, offline-capable.

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [Risk Engine](#-risk-engine)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Usage](#-usage)
- [Screenshots](#-screenshots)
- [Tech Stack](#-tech-stack)
- [Quality Assurance](#-quality-assurance)
- [Roadmap](#-roadmap)
- [Contributing](#-contributing)
- [Authors](#-authors)
- [License](#-license)

---

## 🔍 Overview

**DeviceIntegrityScorer** is a native Android application that performs a comprehensive, signal-based forensic audit of the host device in real time. It aggregates six independent risk signal families into a single integrity score out of 100, displayed through an animated circular arc meter with colour-coded feedback (🟢 SAFE / 🟠 MEDIUM RISK / 🔴 HIGH RISK).

The application operates **100% on-device** with no internet dependency, making it suitable for:
- Air-gapped enterprise environments
- Regulated industries (finance, healthcare, defence)
- BYOD policy enforcement
- Penetration testing and defensive audits
- Academic security research

---

## ✨ Features

### 1. 🔓 Root Detection
- Detects `su` binary across common system paths (`/sbin`, `/system/bin`, `/system/xbin`)
- Detects Magisk installation artefacts (`/data/adb/magisk`, `/sbin/.magisk`)
- Identifies known root-management package names
- Checks for writable `/system` partition mounts
- **Risk weight: +35 points (HIGH)**

### 2. 📱 Emulator Detection
- Inspects `Build.FINGERPRINT`, `Build.MODEL`, `Build.PRODUCT`, `Build.BRAND` against known emulator fingerprint substrings
- Detects Android Studio AVDs, Genymotion, and QEMU-based emulators
- Queries QEMU-specific hardware identifiers via `SystemProperties`
- **Risk weight: +15 points (MEDIUM)**

### 3. 🐛 Debug / Developer Options Detection
- Detects USB Debugging (`Settings.Global.ADB_ENABLED`)
- Detects Developer Options activation (`Settings.Global.DEVELOPMENT_SETTINGS_ENABLED`)
- **Risk weights: +10 (USB Debug) / +5 (Dev Options)**

### 4. 🔒 Screen Security Assessment
- Evaluates screen-lock mechanism via `KeyguardManager.isDeviceSecure()`
- Flags absence of any PIN, Password, or Pattern lock
- Checks for unknown sources installation permission
- **Risk weight: +20 points (HIGH)**

### 5. 🏷️ Build Tags Integrity Check
- Validates that the system image carries `release-keys`
- Flags `test-keys` builds indicative of unofficial or dev-signed images
- **Risk weight: +3 points (LOW)**

### 6. ☠️ Dangerous App Detection
Scans installed packages for known threat tools:

| App | Risk |
|---|---|
| Frida Server | Dynamic instrumentation framework |
| Xposed Installer | System-level hook framework |
| Lucky Patcher | APK patching / in-app purchase bypass |
| Magisk Manager | Root management |

- **Risk weight: +25 points (HIGH)**

### 7. ⚖️ Smart Risk Engine
- Weighted signal aggregation into a composite score `S ∈ [0, 100]`
- Three risk tiers with colour-coded UI themes
- Per-signal plain-language explanations
- Step-by-step remediation guidance for each flagged issue

### 8. 📊 Detailed Audit Report
After each scan:
- Final integrity score `/100`
- Risk level classification with colour theme
- Prioritised list of detected issues
- Explanation for each flagged signal
- Recommended remediation steps

### 9. 🎨 UI / UX
- Animated circular arc score meter (0 → computed score)
- Smooth progress loading effect during scan
- Dynamic colour theme (green → orange → red)
- Per-risk icon cards
- `WAITING FOR SCAN...` idle state

---

## ⚙️ Risk Engine

The `RiskEngine` computes the composite score as a weighted sum of binary detector outputs:

```
S = Σ (wᵢ × dᵢ)    where dᵢ ∈ {0, 1}
```

### Signal Weights

| Signal | Detector Class | Weight | Tier |
|---|---|---|---|
| Root access detected | `RootDetector` | +35 | 🔴 HIGH |
| Dangerous app found | `DangerousAppDetector` | +25 | 🔴 HIGH |
| Insecure lock screen | `SecurityDetector` | +20 | 🔴 HIGH |
| Emulator environment | `EmulatorDetector` | +15 | 🟠 MEDIUM |
| USB Debugging enabled | `SecurityDetector` | +10 | 🟠 MEDIUM |
| Developer Options active | `SecurityDetector` | +5 | 🟠 MEDIUM |
| Test-keys build | `BuildTagsChecker` | +3 | 🟡 LOW |
| Unknown sources enabled | `SecurityDetector` | +2 | 🟡 LOW |

### Classification Thresholds

| Score | Risk Level | Theme |
|---|---|---|
| 0 – 20 | ✅ SAFE | 🟢 Green |
| 21 – 50 | ⚠️ MEDIUM RISK | 🟠 Orange |
| 51 – 100 | 🚨 HIGH RISK | 🔴 Red |

---

## 🏛️ Architecture

The application follows **MVVM (Model–View–ViewModel)** as recommended by Android Jetpack guidelines, with full separation of concerns across independent detector classes.

```
┌─────────────────────────────────────────────────────────┐
│                        UI Layer                          │
│              MainActivity + circular arc meter           │
└────────────────────────┬────────────────────────────────┘
                         │ observes LiveData
┌────────────────────────▼────────────────────────────────┐
│                     ViewModel Layer                      │
│       ScanViewModel — dispatches detectors via           │
│              Kotlin Coroutines (IO Dispatcher)           │
└──┬──────────────┬──────────────┬────────────────┬───────┘
   │              │              │                │
   ▼              ▼              ▼                ▼
RootDetector  EmulatorDetector  SecurityDetector  DangerousAppDetector
   │              │              │                │
   └──────────────┴──────────────┴────────────────┘
                         │
                         ▼
                    RiskEngine
               Compute S = Σ wᵢ·dᵢ
                         │
              ┌──────────┼──────────┐
              ▼          ▼          ▼
            SAFE      MEDIUM     HIGH RISK
```

### Detector Classes

| Class | Responsibility |
|---|---|
| `RootDetector` | su binary, Magisk artefacts, writable /system |
| `EmulatorDetector` | Build props, QEMU hardware identifiers |
| `SecurityDetector` | Screen lock, USB debug, Dev options, Unknown sources |
| `DangerousAppDetector` | PackageManager scan against blocklist |
| `BuildTagsChecker` | Build.TAGS validation |
| `RiskEngine` | Weighted score aggregation + classification |
| `ScanViewModel` | Coroutine orchestration + LiveData exposure |

---

## 📁 Project Structure

```
DeviceIntegrityScorer/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/security/deviceintegrityscorer/
│   │       │   ├── detectors/
│   │       │   │   ├── RootDetector.kt
│   │       │   │   ├── EmulatorDetector.kt
│   │       │   │   ├── SecurityDetector.kt
│   │       │   │   ├── DangerousAppDetector.kt
│   │       │   │   └── BuildTagsChecker.kt
│   │       │   ├── engine/
│   │       │   │   └── RiskEngine.kt
│   │       │   ├── model/
│   │       │   │   ├── ScanResult.kt
│   │       │   │   └── RiskSignal.kt
│   │       │   ├── viewmodel/
│   │       │   │   └── ScanViewModel.kt
│   │       │   └── ui/
│   │       │       ├── MainActivity.kt
│   │       │       └── views/
│   │       │           └── ArcScoreMeter.kt
│   │       └── res/
│   │           ├── layout/
│   │           ├── drawable/
│   │           └── values/
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK** 17+
- **Android SDK** API 29 (Android 10) minimum — tested up to API 36
- **Gradle** 8.x

### Installation

```bash
# Clone the repository
git clone https://github.com/yas/DeviceIntegrityScorer.git

# Open in Android Studio
# File → Open → select the cloned folder

# Sync Gradle dependencies
# Build → Make Project (Ctrl+F9)

# Run on emulator or physical device
# Run → Run 'app' (Shift+F10)
```

### Dependencies (`build.gradle`)

```groovy
dependencies {
    implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0"
    implementation "androidx.lifecycle:lifecycle-livedata-ktx:2.7.0"
    implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3"
    implementation "androidx.appcompat:appcompat:1.6.1"
    implementation "com.google.android.material:material:1.11.0"
}
```

---

## 📖 Usage

1. **Launch** the app — the circular meter shows `-- / 100` and the status reads `WAITING FOR SCAN...`
2. **Tap `SCAN DEVICE`** — all detectors run concurrently in the background
3. **View the score** — the arc animates to the computed value with the appropriate colour theme
4. **Scroll the audit report** — each detected risk card shows the signal name, score contribution, explanation, and remediation steps
5. **Remediate** — follow the per-signal recommendations to reduce your risk score

---

## 📸 Screenshots

| Idle State | Medium Risk (45/100) | Full Audit Report |
|:---:|:---:|:---:|
| Awaiting scan | Orange theme — emulator + USB debug | All 6 signal cards |

> Scans performed on Android Studio emulator — Medium Phone, API 36

---

## 🛠️ Tech Stack

| Technology | Usage |
|---|---|
| **Kotlin** | Primary language |
| **Java** | Legacy detector interop |
| **MVVM + Jetpack** | Architecture pattern |
| **Kotlin Coroutines** | Parallel detector execution |
| **LiveData** | Reactive UI updates |
| **Android KeyguardManager** | Screen lock assessment |
| **PackageManager** | Dangerous app scanning |
| **Build / SystemProperties** | Emulator & root detection |

---

## ✅ Quality Assurance

Evaluated with **Android Lint** and **SonarQube** across all architectural layers:

| Metric | Detector Layer | ViewModel Layer | UI Layer | Risk Engine |
|---|---|---|---|---|
| Quality Gate | ✅ Passed | ✅ Passed | ✅ Passed | ✅ Passed |
| Reliability | A | A | B | A |
| Security | A | A | A | A |
| Maintainability | A | A | A | A |
| Code Duplication | 0.8% | 1.1% | 2.3% | 0.0% |
| Unit Test Coverage | 74% | 68% | 31% | **91%** |

- **Zero** critical or high-severity security findings
- Average full-scan latency: **340 ms** (SD: 42 ms)
- Arc animation: stable **60 fps** on all tested configurations

---

## 🗺️ Roadmap

- [ ] Raise automated test coverage to **85%** across all layers
- [ ] **Hardware Attestation Integration** — KeyStore cryptographic bootloader verification
- [ ] **Frida Port Detection** — scan for TCP port 27042
- [ ] **TrustZone / TEE Availability Probe** — TEE integrity signal
- [ ] **Community Threat Signature Database** — versioned JSON blocklist via pull requests
- [ ] **MDM API Endpoint** — local REST interface for Microsoft Intune / VMware Workspace ONE
- [ ] **Exportable Audit Reports** — JSON and PDF export for SIEM integration
- [ ] Physical device validation — Samsung, Xiaomi, OnePlus, Oppo ecosystems

---

## 🤝 Contributing

Contributions are welcome! To contribute:

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/my-detector`
3. Commit your changes: `git commit -m "feat: add new detection signal"`
4. Push to the branch: `git push origin feature/my-detector`
5. Open a Pull Request

Please follow the existing detector class pattern and include unit tests for any new `RiskSignal`.

---
## DEMO 


https://github.com/user-attachments/assets/ea07f493-d077-48b0-b3a3-e7eae6402356


