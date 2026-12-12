# SpotiWeb

## SpotiWeb Player para Android

La versión 2.0 abre el reproductor web oficial de Spotify en Android System WebView sin barra del navegador. Requiere Android 8 o posterior, WebView actualizado y conexión a Internet. Se instala junto al lanzador de Brave 1.1 con un identificador diferente.

Inicia sesión directamente en Spotify dentro de Player, preferiblemente por correo. Las cookies persistentes y el almacenamiento web se guardan en el perfil privado de la aplicación. No se importan las sesiones de Brave. Spotify puede pedir una nueva autenticación. Borrar los datos o desinstalar Player elimina el perfil. Los accesos de proveedores externos y el audio protegido dependen de la compatibilidad de Spotify con WebView. Se permite el identificador de medios protegidos solo para el reproductor de Spotify.

### Compilar y descargar

1. Abre [SpotiWeb Android](https://github.com/AndersonAlarconDev/SpotiWeb/actions/workflows/android.yml) y elige **Run workflow** en main.
2. Selecciona both, debug o release. Los cambios en Android o en el flujo que llegan a main también compilan ambas variantes.
3. En **Artifacts**, descarga y descomprime SpotiWeb-release. Instala las nuevas versiones sobre la anterior para conservar los datos de Player.

Release usa la firma estable de SPOTIWEB_RELEASE_SIGNING en GitHub Actions y verifica el certificado. Debug tiene firma temporal y datos separados. No publiques el almacén de claves ni su contraseña.

Para compilar en Linux usa JDK 17, zip, OpenSSL y Android SDK con plataforma 35 y Build Tools 35.0.0. Define ANDROID_HOME y ejecuta bash android/build.sh debug. Para release define SIGNING_STORE con una ruta absoluta, SIGNING_ALIAS y SIGNING_PASSWORD con la contraseña común del almacén y la clave. Ejecuta bash android/build.sh release. El resultado queda en android/out/.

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

