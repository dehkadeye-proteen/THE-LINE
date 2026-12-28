# Self-hosted Windows Runner Setup

This repository is public. The Android workflow intentionally uses **workflow_dispatch only** and a self-hosted Windows x64 runner. Do not add `pull_request` or public `push` triggers to this workflow while it targets a personal computer.

## 1. Prepare the Windows computer

Use the trusted Windows 10/11 x64 computer. Install:

- Git for Windows.
- A 64-bit JDK 17 (the workflow also configures JDK 17 for each run).
- Android SDK command-line tools or Android Studio.
- Android SDK Platform 35.
- Android SDK Build-Tools 35.0.0.
- Android SDK Platform-Tools.

Set a stable SDK location, for example `C:\\Android\\Sdk`, and define a system environment variable:

```powershell
ANDROID_HOME=C:\\Android\\Sdk
ANDROID_SDK_ROOT=C:\\Android\\Sdk
```

Make sure the SDK directory contains `platforms\\android-35` and `build-tools\\35.0.0`.

## 2. Register the runner

1. Open this repository on GitHub.
2. Go to **Settings → Actions → Runners → New self-hosted runner**.
3. Select **Windows** and **x64**.
4. Follow GitHub's displayed download and configuration commands in PowerShell.
5. Keep the registration token private. It is temporary and must never be pasted into chat, a file, or a commit.
6. During configuration, keep the default labels, including `self-hosted`, `Windows`, and `X64`.
7. Start the runner with `run.cmd` for the first verification. A Windows service can be configured later if desired.

Do not run the runner under an administrator account unless required. Keep the computer locked when unattended.

## 3. Verify and build

- Confirm the runner appears as **Idle** under repository Settings → Actions → Runners.
- Open **Actions → Android debug build → Run workflow** and select `main`.
- The job should run on the self-hosted runner. If it is offline, the job will wait; it will not fall back to a GitHub-hosted runner.
- On success, download the short-lived `the-line-debug-apk` artifact.

## Safety and cost

- This workflow has only a manual `workflow_dispatch` trigger.
- Never add public pull-request execution on this runner.
- No GitHub-hosted runner minutes are used by this job. Local electricity, bandwidth, and hardware use still apply.
- Do not store runner registration tokens or Android signing keys in the repository.
