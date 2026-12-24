# Eligo - Aging-Friendly Activity & Social Platform

Eligo is a course project for **Mobile Intelligent Application Development, Fall 2026**. It is an activity-first social platform designed to help adults aged 55 and above discover local activities, take part in them, and stay connected with other participants.

The project is developed by a four-person team in Artificial Intelligence, Class 1, under the guidance of **Yang Cao**:

| Member | Workstream |
| --- | --- |
| Zhuoyan Zeng | Team lead, product, UI/motion, H5, testing, and project archive |
| Zhuolun Liu | Backend services and API |
| Qinchen Deng | Data and deployment |
| Junyu Zhu | Native Android client |

## Project overview

Eligo connects activity discovery, registration, community posts, chat, and social relationships in one experience. Its accessibility goals include clear visual hierarchy, large touch targets, fewer steps, and visible confirmation after important actions.

The repository contains:

- `app/` - Native Android app built with Kotlin and Jetpack Compose (17 screens).
- `h5/` - uni-app / Vue 3 client (18 pages), including a backend-free mock build.
- `backend/` - Spring Boot and Kotlin API, with MySQL, Redis, Flyway migrations, and Docker Compose configuration.
- `release/` - Course debug APK for installation and review. It is a debug build, not a production release.
- `ppt/` - Phase presentations, the team-lead final presentation, and UI screenshots.
- `docs/` - Software Design Document, proposal, prototype, demo video, and test evidence.
- `business-plan.md` - English business plan.

## Documentation and deliverables

- [Business Plan](business-plan.md)
- [Software Design Document (PDF)](docs/SDD/Eligo-Software-Design-Document.pdf) | [DOCX](docs/SDD/Eligo-Software-Design-Document.docx)
- [Phase 2 presentation (PPTX)](ppt/Eligo-%E7%AC%AC%E4%BA%8C%E9%98%B6%E6%AE%B5UI%E4%B8%8E%E5%8A%A8%E6%95%88%E6%B1%87%E6%8A%A5.pptx) | [PDF](ppt/Eligo-%E7%AC%AC%E4%BA%8C%E9%98%B6%E6%AE%B5UI%E4%B8%8E%E5%8A%A8%E6%95%88%E6%B1%87%E6%8A%A5.pdf)
- [Phase 3 presentation (PPTX)](ppt/Eligo-%E7%AC%AC%E4%B8%89%E9%98%B6%E6%AE%B5%E6%B1%87%E6%8A%A5-%E6%9C%80%E7%BB%88%E7%89%88.pptx) | [PDF](ppt/Eligo-%E7%AC%AC%E4%B8%89%E9%98%B6%E6%AE%B5%E6%B1%87%E6%8A%A5-%E6%9C%80%E7%BB%88%E7%89%88.pdf)
- [Team-lead final presentation (PDF)](ppt/Eligo-%E9%A1%B9%E7%9B%AE%E7%BB%88%E6%9C%9F%E6%B1%87%E6%8A%A5-%E7%BB%84%E9%95%BF%E6%B1%87%E6%8A%A5.pdf) | [DOCX](ppt/Eligo-%E9%A1%B9%E7%9B%AE%E7%BB%88%E6%9C%9F%E6%B1%87%E6%8A%A5-%E7%BB%84%E9%95%BF%E6%B1%87%E6%8A%A5.docx)
- [Phase 2 UI demo video](docs/video/phase2/eligo-ui-demo.mp4)
- [Interactive prototype](docs/prototype/eligo-ui-demo.html)
- [Prototype test evidence](docs/test-evidence/)
- [Project proposal](docs/proposal/eligo-proposal.html)
- [Course debug APK](release/Eligo-v1.0.0-debug.apk)

A phase 3 demo video was not present in the supplied project files and is not included yet.

## Run the Android app

### Requirements

- Android Studio and Android SDK Platform 34.
- JDK 17.
- An Android emulator or a USB-connected Android device.
- The backend running for API-backed features.

Open the repository root in Android Studio, sync Gradle, start an emulator or connect a device, then select the `app` run configuration and click **Run**.

To build the debug APK on Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

The generated APK is `app/build/outputs/apk/debug/app-debug.apk`. The checked-in course APK is `release/Eligo-v1.0.0-debug.apk`.

The Android debug build defaults to `http://10.0.2.2:8080/api/v1/`, which lets an Android emulator reach port 8080 on the host computer. For a physical device, change `API_BASE_URL` in `app/build.gradle.kts` to the host computer's LAN address and ensure the device can reach that address.

## Run the H5 client

Install Node.js, then run these commands from `h5/`:

```bash
npm ci
npm run dev:mp-weixin
```

Open the generated development build in WeChat Developer Tools. For an H5 browser build, use `npm run dev:h5`; see [the H5 README](h5/README.md) for configuration and mock-data details. Do not copy a real `.env` file into version control.

## Run the backend

The backend has a lightweight local startup profile and a full MySQL/Redis setup. From `backend/`, the local profile can be started with:

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=local-dev"
```

This profile starts the service on port 8081 with an in-memory H2 database and is intended for startup checks; database-backed features need the full data services. For the complete setup, follow [the backend README](backend/README.md) and its Docker Compose instructions. Keep real credentials in a local `.env` file and never commit that file.

## Repository file management

- Keep native Android code and resources under `app/src/main/`, H5 code under `h5/src/`, and backend code under `backend/src/`.
- Keep Gradle wrappers, lockfiles, migration scripts, and other reproducibility files in version control.
- Build outputs, dependency caches, IDE metadata, and machine-specific settings are ignored. In particular, do not commit `local.properties`, `.env`, `node_modules/`, `dist/`, `build/`, `.gradle/`, or `backend/bin/`.
- The course APK is an explicit exception to the general APK ignore rule: `release/*.apk` is tracked for submission.
- Keep personal reports and private handoff material outside this public repository; submit personal reports through the course's designated system.
- Use small, descriptive commits and review `git status` before staging files, especially when adding large media or documents.

## License

This project is distributed under the Apache License, Version 2.0. See [LICENSE](LICENSE).
