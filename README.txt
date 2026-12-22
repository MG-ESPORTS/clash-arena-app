CLASH ARENA — ANDROID APP PROJECT
==========================================
This is an Android Studio / Gradle SOURCE PROJECT, not a compiled APK.
The Android SDK, Gradle and a JDK are required to build it.
App opens https://misticore.site/clash-arena/ using Android WebView.
Website visitors and app users use the same live Supabase database.
The app stores its own browser profile; first-time app users enter their
name and team name once. Existing browser profiles are not silently imported.
App requires a working internet connection and compatible Android WebView.
The source targets Android 7+ (API 24), compile/target SDK 35, JDK 17,
Android Gradle Plugin 8.7.3 / Gradle 8.9. No extra app permissions requested.

QUICK TEST APK USING A PRIVATE GITHUB REPOSITORY
1. Extract this ZIP.
2. Create a new PRIVATE GitHub repository (do not put this in your public
   website repository). Initialize it with a README, then use Add file > Upload files.
   Drag the CONTENTS of the extracted folder (not the ZIP) to the repository,
   including the .github/workflows/build-apk.yml file. Commit to main.
   If the .github folder was omitted, create .github/workflows/build-apk.yml
   in GitHub manually and paste the supplied workflow code.
3. In the repo, select Actions > Build Clash Arena APK > Run workflow.
   Select test, then click Run workflow. Wait for completion.
4. Open the completed run. Download the Clash-Arena-test-APK artifact,
   unzip the artifact, and install Clash-Arena-TEST.apk on Android.
   This test APK has a different package ID and is for testing only.
5. Test matchmaking, private messages, name storage after restarting,
   online presence when backgrounding, clan links, screenshot selection,
   and Android back navigation. Do not distribute an untested app.

PRODUCTION APK (FOR WEBSITE DISTRIBUTION)
A stable private signing key is essential for updating the installed app.
Keep the key and passwords private and backed up. Do not upload the keystore
to your public website or commit it in Git.
Option A — Android Studio:
- Open this project folder in Android Studio. Install SDK Platform 35 and
  Build Tools 35.0.0, use JDK 17; sync with Gradle 8.9.
- Open Build > Generate Signed Bundle / APK > APK > Create new keystore.
  Choose a secure location outside the project and keep a private backup.
  Select the release build variant, complete the build and verify the result.
- Rename the verified signed app-release.apk to Clash-Arena.apk.

Option B — GitHub Actions (same private repo):
- Create your release keystore locally (with Android Studio or keytool).
- In GitHub Settings > Secrets and variables > Actions, create four
  repository secrets: MISTICORE_KEYSTORE_BASE64 (base64 content of the
  private keystore), MISTICORE_KEYSTORE_PASSWORD, MISTICORE_KEY_ALIAS,
  MISTICORE_KEY_PASSWORD.
- Run the same workflow with release selected. The runner creates the
  signed release APK and verifies its signature with apksigner, then removes
  the temporary signing key file. Download the release artifact.
- Increase versionCode for future binary updates. Use the SAME signing key.
  Routine website design/content updates do not require a new APK.

WEBSITE DOWNLOAD
Install the accompanying updated Misticore website files on existing hosting.
Upload the tested, signed release APK as:
  clash-arena/downloads/Clash-Arena.apk
The Get Android App link in the Arena footer opens the download page.
The page does not advertise a download until it can find a hosted APK.
No new Supabase migration is needed if the previous presence fix is installed.
Only upload production website files, never the Android source folder or private keys.

LIMITATIONS
This project has not been compiled or tested on an Android device in the
current workspace because the Android SDK/build tools are unavailable.
The GitHub workflow and Android Studio source are provided to produce and
then test a real, signed APK. The website files do not include a binary APK.
