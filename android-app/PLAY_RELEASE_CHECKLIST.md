# Google Play release checklist

## Required before upload

- [x] Native Android project and Play-compatible application ID
- [x] Target Android 16 / API 36
- [x] Android App Bundle task builds successfully
- [x] Offline learning path does not require sensitive permissions
- [ ] Decide whether `com.feeling.koreansigns` is the final package name
- [ ] Create and securely back up the private upload key
- [ ] Add the signed release configuration through `keystore.properties`
- [ ] Test the full flow on at least one physical Android phone
- [ ] Test 360x640dp, 390x844dp, and 412x915dp screens
- [ ] Test TalkBack and 200% font size
- [ ] Re-enable and pass release lint after the local SDK parser issue is fixed
- [ ] Prepare a 512x512 Play icon and phone screenshots
- [ ] Prepare store title, short description, full description, and support email
- [ ] Publish a privacy policy URL, even though this MVP collects no personal data
- [ ] Complete Play Console Data safety and content rating forms
- [ ] Upload first to Internal testing, then Closed testing, before Production

## Release artifact

Run `./gradlew :app:bundleRelease` after configuring the private upload key.
Only upload the resulting signed `app-release.aab` from the release output
directory. Do not upload a debug APK or an unsigned bundle.
