# SpotiWeb

Abre el reproductor oficial de Spotify con Brave en Android y Windows. La interfaz, el inicio de sesión y la reproducción dependen de Spotify y de la compatibilidad del navegador.

## Android

Requiere Android 8 o posterior y Brave estable. Abre SpotiWeb para solicitar una pestaña personalizada de Brave en `https://open.spotify.com/`. Si falta Brave, el lanzador ofrece abrir su ficha en Google Play. El APK no contiene un reproductor propio ni solicita permisos de red.

Desde la versión 1.1 se solicita a Brave ocultar la barra de direcciones al deslizar hacia arriba en una página con desplazamiento. Brave controla la visibilidad de la barra. Puede permanecer visible si Spotify desplaza solo un panel interno.

### Compilar y descargar

1. Abre [SpotiWeb Android](https://github.com/AndersonAlarconDev/SpotiWeb/actions/workflows/android.yml) y elige **Run workflow** en la rama `main`.
2. Selecciona `both`, `debug` o `release`. Los cambios en Android o en el flujo que llegan a main también compilan ambas variantes.
3. En **Artifacts**, descarga y descomprime **SpotiWeb-debug** o **SpotiWeb-release**. Pueden instalarse juntos. Release desactiva la depuración.

**Firma de prueba.** Actions genera una clave temporal por compilación y verifica cada APK. Para instalar otra compilación de la misma variante con una clave diferente, primero tendrás que desinstalar la anterior. La firma temporal no sirve para distribuir actualizaciones en Play Store.

Para compilar en Linux usa JDK 17, zip, OpenSSL y Android SDK con la plataforma 35 y Build Tools 35.0.0. Define `ANDROID_HOME` y ejecuta `bash android/build.sh release` o `bash android/build.sh debug`. El resultado queda en `android/out/`. Para conservar la firma local, define `SIGNING_STORE` con una ruta absoluta a tu almacén, `SIGNING_ALIAS` y `SIGNING_PASSWORD` con la contraseña común del almacén y la clave. Mantén la clave fuera del repositorio.

## Uso en Windows

Si falla el acceso en la ventana compacta, abre **Iniciar sesion.cmd** o mantén Mayús al abrir SpotiWeb.exe. Completa el inicio de sesión en la pestaña normal de Brave. Después vuelve a la ventana compacta del mismo perfil y pulsa Ctrl + R. Si el error aparece también en la pestaña normal, el problema no es exclusivo del modo compacto.

Haz doble clic en **SpotiWeb.exe**. Si Spotify solicita iniciar sesión, hazlo en la página oficial. La sesión depende del perfil que abra Brave. SpotiWeb no lee tus credenciales ni guarda cookies propias.

La ventana solicita 900 × 640 píxeles o el área disponible si es menor. Brave puede recordar otro tamaño. Arrastra los bordes para ajustarla. Si los controles quedan cortados, pulsa Ctrl y la tecla menos para reducir el zoom. Ctrl + 0 restaura el zoom.

El ejecutable termina al abrir Brave. Para cerrar el reproductor usa la X de su ventana.

## Compilación en Windows

Desde PowerShell en esta carpeta, ejecuta:

```powershell
.\build.ps1
```

El script genera el icono y compila SpotiWeb.cs con el compilador de .NET Framework de Windows. Los archivos generados se excluyen de Git. Para comprobar que el lanzador encuentra Brave sin abrir una ventana, ejecuta:

```powershell
(Start-Process .\SpotiWeb.exe -ArgumentList '--check' -Wait -PassThru).ExitCode
```

El código 0 indica que se encontró Brave. Esta prueba no comprueba la conexión ni el audio.

Proyecto independiente sin afiliación con Spotify ni Brave.
