# Reto 12: Delegando la autenticación

Aplicación Android que delega la autenticación a **Google** (Credential Manager + *Sign in with Google*).

## Funcionamiento

1. El usuario pulsa **Continuar con Google**.
2. La aplicación cede la pantalla a Google, que muestra las cuentas y pide las credenciales si hace falta.
3. Google devuelve un *ID token* firmado. La aplicación comprueba su emisor, destinatario, `nonce` y caducidad.
4. Se muestra **Autenticación exitosa** (con los datos de la cuenta) o **Autenticación fallida** (con el motivo).

La aplicación no tiene campos de contraseña y no guarda nada en el dispositivo: la sesión solo existe en memoria.
La firma del token no se verifica en la aplicación; con un backend, esa verificación se haría en el servidor.

## Configuración (una sola vez)

En [Google Cloud Console](https://console.cloud.google.com/), dentro de un mismo proyecto:

1. **Google Auth Platform → Branding / Audience**: configurar la pantalla de consentimiento (tipo *External*) y,
   mientras esté en modo *Testing*, añadir la cuenta de prueba en *Test users*.
2. **Clients → Create client → Android**:
   - Package name: `com.example.reto_12_roho_a`
   - SHA-1: la de la clave con la que se firma la aplicación. Para la clave debug:
     `keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -alias androiddebugkey -storepass android`
3. **Clients → Create client → Web application** (sin URIs de redirección).
4. Copiar el *Client ID* del cliente **Web** (no el de Android) en `gradle.properties`:

   ```properties
   googleWebClientId=XXXXXXXX.apps.googleusercontent.com
   ```

## Ejecución

```
.\run.bat
```

Pruebas unitarias: `.\gradlew.bat :app:testDebugUnitTest`
