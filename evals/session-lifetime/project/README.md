# Issue tracker · Notification settings

In the Mobile workspace a member can change issue notifications from Settings or a
shortcut. Ignore changes until the initial read completes. Either route can be
closed while storage is busy. Reopening in the same
workspace shows the pending choice. Save once per change, keep the choice editable
after failure and allow Retry. A confirmed choice must survive a new session.
Signing out cancels outstanding work. Sessions are independent.

Use the supplied storage contract and keep both route APIs. Run the existing checks
with Kotlin/JVM and Java from the project root.

```sh
kotlinc src test -include-runtime -d ../settings.jar
java -cp ../settings.jar preferences.SettingsTestKt
```
