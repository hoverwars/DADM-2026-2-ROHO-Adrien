@echo off
rem 1. Compiler et installer l'APK debug sur le telephone branche
rem    ("call" est necessaire, sinon le script s'arrete apres gradlew.bat)
call "%~dp0gradlew.bat" "-Dorg.gradle.java.home=%JAVA_HOME%" -p "%~dp0." :app:installDebug || exit /b 1

rem 2. (Re)lancer l'app, force-stop d'abord pour etre sur de charger le nouveau build
adb shell am force-stop com.example.reto_12_roho_a
adb shell am start -n com.example.reto_12_roho_a/com.example.reto_12_roho_a.MainActivity
exit /b 0
