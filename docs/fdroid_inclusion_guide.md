# F-Droid & IzzyOnDroid Inclusion Guide for Annapurna

This document contains ready-to-use submission templates for adding Annapurna to the IzzyOnDroid repository and the official F-Droid main catalog.

---

## 1. IzzyOnDroid Submission Template

Create a new issue on the [IzzyOnDroid Submission Repository](https://gitlab.com/IzzyOnDroid/repo/-/issues/new):

### Issue Title
```text
[Inclusion Request] io.github.shashanks1011.annapurna
```

### Issue Description
```text
Application Name: Annapurna
Application ID: io.github.shashanks1011.annapurna
License: MIT
Source Code: https://github.com/ShashankS1011/Annapurna
Issue Tracker: https://github.com/ShashankS1011/Annapurna/issues
Releases: https://github.com/ShashankS1011/Annapurna/releases

Summary: Offline-first recipe vault, meal planner, and grocery assistant.

Description:
Annapurna is a 100% free, open-source, privacy-first Android recipe manager and kitchen assistant.
Features:
- Offline-first Room database (no account required).
- Material 3 Spice Themes (Kesar, Tulsi, Mitti, Masala, Haldi).
- Full Light & Dark Mode support.
- 5 localized languages (English, Hindi, Marathi, Gujarati, Tamil).
- Hands-free cooking mode with wake lock and TTS.
- Weekly meal planner and auto-grouped grocery shopping list.
- ZIP/JSON full vault backup and restore.
```

---

## 2. F-Droid Official RFP Submission Template

Create a Request for Packaging on [F-Droid RFP GitLab](https://gitlab.com/fdroid/rfp/-/issues/new):

### Issue Title
```text
RFP: io.github.shashanks1011.annapurna
```

### Build Metadata (`fdroiddata` entry)
```yaml
Categories:
  - Time
  - Sports & Health
License: MIT
AuthorName: Shashank Singh
SourceCode: https://github.com/ShashankS1011/Annapurna
IssueTracker: https://github.com/ShashankS1011/Annapurna/issues

AutoName: Annapurna
Summary: Offline-first recipe vault, meal planner, and grocery list
Description: |-
  Annapurna is a privacy-first, offline recipe vault and kitchen assistant. Save family recipes, plan weekly meals, generate grocery lists, and use hands-free cooking mode with zero data tracking.

RepoType: git
Repo: https://github.com/ShashankS1011/Annapurna.git

Builds:
  - versionName: 2.15.0
    versionCode: 31
    commit: v2.15.0
    subdir: app
    gradle:
      - yes

AutoUpdateMode: Version v%v
UpdateCheckMode: Tags ^v[0-9.]+$
```
