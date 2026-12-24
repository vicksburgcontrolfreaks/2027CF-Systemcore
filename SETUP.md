# New Member Setup

This guide gets a Windows 11 computer ready to work on the robot code. It takes about an hour, mostly waiting for downloads. Do the steps in order. If a step fails, stop and ask a mentor. Don't skip ahead.

**You need:**
- A 64-bit Windows 11 computer. WPILib 2027 doesn't run on Windows 10.
- About 10 GB of free disk space.
- Internet access. School Wi-Fi sometimes blocks downloads, so home internet may work better for steps 3 and 4.

Our robot runs on **Systemcore**, the new 2027 FRC controller. Use only **2027** tools for this repo. Older (2026 and earlier) WPILib and the NI Driver Station won't work with it.

---

## 1. Make a GitHub account

1. Go to <https://github.com/signup> and make a free account. Use a username you'd be fine with a future employer seeing.
2. Send your GitHub **username** to a mentor so they can add you to the **vicksburgcontrolfreaks** organization.
3. Accept the invite. It arrives by email and also shows at <https://github.com/vicksburgcontrolfreaks>.

You can't push code until you've accepted the invite.

## 2. Install Git

Git tracks every change to the code and lets many people work on it at once.

1. Download **Git for Windows** from <https://git-scm.com/downloads/win>. Choose the 64-bit installer.
2. Run it and click **Next** through every screen. The defaults are fine.
3. Open **PowerShell** from the Start menu and type the lines below, using your own name and the email on your GitHub account:
   ```
   git config --global user.name "Your Name"
   git config --global user.email "you@example.com"
   ```
   To keep your email private, use the no-reply address shown at <https://github.com/settings/emails> instead.
4. Check it worked:
   ```
   git --version
   ```
   You should see something like `git version 2.5x`.

## 3. Install WPILib 2027

WPILib is the FRC programming library. Its installer also sets up a special copy of VS Code and Java.

1. Go to <https://github.com/wpilibsuite/allwpilib/releases> and find the newest **2027** release. During the 2026–27 preseason it's a **beta** (for example `v2027.1-1.0-beta`).
2. Download the **Windows x64 ISO**. It's about 2.3 GB.
3. Right-click the ISO and choose **Mount**, then run **WPILibInstaller.exe**.
   - If Windows SmartScreen appears, click **More info**, then **Run anyway**.
4. Click **Start**, then **Install for this User**.
5. For VS Code, choose **Download for this computer only**, then click **Next**.
6. Wait for it to finish, then click **Finish**.

You now have a desktop shortcut called **2027 WPILib VS Code**. **Always open the robot code with this shortcut**, not a regular VS Code.

## 4. Install the robot tools (drive team and anyone testing on the robot)

Skip this step if you only write code and test it in simulation.

- **FIRST Driver Station 2027:** download it from <https://github.com/wpilibsuite/FirstDriverStation-Public/releases/latest> (the `.exe`) and run it. This app enables and drives the robot. The old NI Driver Station doesn't work with Systemcore.
- **Phoenix Tuner X Preview:** install it from the [Microsoft Store](https://apps.microsoft.com/detail/9n17ns6nm06v). We use it to set up the Kraken motors, CANcoders and Pigeon 2, and to generate the swerve constants. It installs alongside the regular Tuner X.

## 5. Get the code (clone the repo)

"Cloning" downloads the repo and its history to your computer.

1. Make a folder for robot code that is **not** in OneDrive, for example `C:\Users\<you>\FRC`. WPILib builds break inside OneDrive folders.
2. Open **2027 WPILib VS Code**.
3. Open a terminal with **Terminal → New Terminal** and run:
   ```
   cd $HOME
   mkdir FRC
   cd FRC
   git clone https://github.com/vicksburgcontrolfreaks/2027CF-Systemcore.git
   ```
4. Choose **File → Open Folder**, pick the new `2027CF-Systemcore` folder, and click **Yes, I trust the authors**.

## 6. Build it once

The first build downloads the libraries the code needs, so do it **while you're on the internet**.

1. Press **Ctrl+Shift+P**, type `WPILib: Build Robot Code`, and press Enter.
2. Wait for **BUILD SUCCESSFUL** in the terminal. The first build can take 5–10 minutes.

If the build fails on a freshly cloned `main`, tell a mentor. The problem is in the repo, not something you did.

To test without a robot, use **Ctrl+Shift+P → WPILib: Simulate Robot Code**.

## 7. Make your own branch

**Never work directly on `main`.** `main` should always build and drive. Do your work on your own branch, then ask for it to be merged.

Name branches `yourname/what-youre-doing`, for example `alex/intake-subsystem`.

In the VS Code terminal:

```
git checkout main
git pull
git checkout -b alex/intake-subsystem
```

### Save and share your work

Commit often: every time something works, or at the end of each meeting.

```
git add .
git commit -m "Add intake subsystem with one roller motor"
git push -u origin alex/intake-subsystem
```

- The first time you push, a browser window asks you to sign in to GitHub. Sign in and click **Authorize**.
- After the first push, `git push` by itself is enough.
- You can also use the **Source Control** panel (the branch icon on the left side of VS Code) instead of typing commands.

### Ask for your work to be merged (pull request)

1. Go to the repo on GitHub. A yellow bar offers **Compare & pull request**; click it.
2. Write what you changed and how you tested it, for example "builds, ran in sim, drove on the cart."
3. A mentor or lead programmer reviews it and merges it into `main`.

### After your pull request is merged

A merged pull request is finished. **Anything you push to its branch afterward never reaches `main`.** The merge only takes the commits that were on the branch at the moment someone clicked merge. This has already happened to us once.

Follow these habits:

1. **Start a new branch for new work.** When your PR is merged, switch to `main`, pull, and make a new branch:
   ```
   git checkout main
   git pull
   git checkout -b alex/next-thing
   ```
2. **Check before you push to an old branch.** Look at the branch's pull request on GitHub. If it says **Merged**, don't push more to it. Make a new branch instead.
3. **If you already did.** Your commits are safe on the old branch. Make a new branch from `main`, merge the old branch into it, and open a new pull request. Ask a mentor if there are conflicts.
4. **Keep one pull request about one thing.** Small pull requests are quicker to review and easier to fix.

GitHub's **Squash and merge** is fine. It combines your commits into one tidy commit on `main`. The habits above are about timing, not about squashing.

### Get everyone else's latest work

Run this at the start of every meeting:

```
git checkout main
git pull
git checkout alex/intake-subsystem
git merge main
```

If Git reports a **merge conflict**, ask for help the first few times.

## 8. Claude Code (optional AI helper)

Claude Code is an AI assistant that can read our code, explain it, and make changes. Ask a mentor whether you should have access and which account to use.

**Install it after Git (step 2).** On Windows, Claude Code needs Git.

**Option A: inside VS Code (easiest)**
1. In **2027 WPILib VS Code**, open the **Extensions** panel (Ctrl+Shift+X).
2. Search for **Claude Code**, install the one published by **Anthropic**, and sign in when it asks.

**Option B: in the terminal**
1. In PowerShell, run:
   ```
   irm https://claude.ai/install.ps1 | iex
   ```
2. Close and reopen the terminal, `cd` into the repo folder, and run `claude`. Sign in when it asks.

**Team rules for Claude Code:**
- Work on **your own branch**, never `main`.
- **Read every change before you commit it.** You're responsible for code you push, whoever wrote it. If you can't explain a change, don't commit it.
- Build (step 6) and test in simulation before you push.
- Don't let it deploy to the robot or push to GitHub on its own. You do those steps yourself.
- Never paste passwords, API keys or team account logins into it.
- The repo's `CLAUDE.md` file tells Claude about our robot and our rules. If you learn something everyone should know, suggest an edit to it in a pull request.

## 9. Deploying to the robot

Only deploy when a mentor or lead programmer says the robot is ready.

1. Connect to the robot's network.
2. Run **Ctrl+Shift+P → WPILib: Deploy Robot Code** (or press **Shift+F5**).
3. **Don't turn the robot off while it deploys.** That can corrupt the Systemcore's storage.
4. Before running any autonomous code, check that paths and starting poses use the **2027 field coordinates**. The origin is at the center of the field and +X points toward the blue wall.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `git` isn't recognized | Close and reopen VS Code or PowerShell after installing Git. If that doesn't help, reinstall Git with the defaults. |
| Build fails with "could not resolve" or download errors | You're offline or a firewall is blocking downloads. Build on home internet once; after that it works offline. |
| Build fails inside a OneDrive folder | Move the repo to `C:\Users\<you>\FRC`. |
| The WPILib commands are missing | You opened a regular VS Code. Use the **2027 WPILib VS Code** shortcut. |
| `push` is rejected (permission denied) | You haven't accepted the GitHub org invite (step 1), or you're signed in as a different GitHub account. |
| `push` is rejected (fetch first / non-fast-forward) | Someone else pushed to your branch. Run `git pull`, then `git push`. |
| I committed to `main` by mistake | Don't push. Ask a mentor, who can move the commit to a branch. |
| I pushed to a branch whose pull request was already merged | Your commits are safe but aren't in `main`. See "After your pull request is merged" in step 7. |
