# Apps Directory

Place your application binaries here before running tests.

## Android
- Place `.apk` file here
- Update `app.path` in `src/test/resources/config/android.properties`
- Example: `app.path=/Users/abhishek/Documents/AppiumMobileFramework/apps/app-debug.apk`

## iOS
- Place `.app` (Simulator) or `.ipa` (Real Device) file here
- Update `app.path` in `src/test/resources/config/ios.properties`
- Example: `app.path=/Users/abhishek/Documents/AppiumMobileFramework/apps/MyApp.app`

## Using Installed Apps (without re-installing)
### Android
Comment out `app.path` and set:
```properties
app.package=com.example.myapp
app.activity=com.example.myapp.ui.MainActivity
```

### iOS
Comment out `app.path` and set:
```properties
bundle.id=com.example.myapp
```
