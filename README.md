# FreeHtml

**Tu código, sin anuncios.**

FreeHtml es un visor y editor de archivos gratuito, libre y sin anuncios para Android. Edita HTML, Markdown, TXT, JSON, CSS y JS con resaltado de sintaxis y vista previa en vivo, y abre PDF y documentos de Word (.docx) sin salir de la app. Todo funciona en local: sin cuentas, sin rastreo y sin subir tus archivos a ningún servidor.

<p align="center">
  <img src="https://img.shields.io/badge/licencia-GPL--3.0-green" alt="Licencia GPL-3.0" />
  <img src="https://img.shields.io/badge/plataforma-Android%209%2B-blue" alt="Android 9 o superior" />
  <img src="https://img.shields.io/badge/anuncios-0-success" alt="Sin anuncios" />
  <img src="https://img.shields.io/github/v/release/bash-666/FreeHtml" alt="Última versión" />
</p>

## Descarga

Descarga el APK más reciente desde [Releases](https://github.com/bash-666/FreeHtml/releases). Requisitos: Android 9.0 (API 28) o superior. El APK pesa unos 4 MB.

Desde la v1.0.2 la app puede buscar actualizaciones por sí misma en Ajustes → Buscar actualizaciones (solo usa internet para esa comprobación y para descargar el APK si tú lo aceptas).

## Capturas

| Inicio | Editor | PDF | Word | Ajustes |
| --- | --- | --- | --- | --- |
| <img src="docs/screenshots/01-inicio.jpg" width="200" alt="Pantalla de inicio" /> | <img src="docs/screenshots/02-editor.jpg" width="200" alt="Editor de código con resaltado de sintaxis" /> | <img src="docs/screenshots/03-pdf.jpg" width="200" alt="Visor de PDF" /> | <img src="docs/screenshots/04-docx.jpg" width="200" alt="Vista previa de Word" /> | <img src="docs/screenshots/05-ajustes.jpg" width="200" alt="Ajustes" /> |

## Características

- **Editor de código** con resaltado de sintaxis para HTML, Markdown, TXT, JSON, CSS y JS.
- **Pestañas** — Ver (código resaltado), Editar y Vista previa del render.
- **Vista previa en vivo** de HTML con CSS/JS internos y externos, imágenes y `localStorage`; Markdown se renderiza con encabezados, listas, tablas, código y enlaces.
- **Deshacer y rehacer** con historial de hasta 100 pasos.
- **Buscar y reemplazar**, una coincidencia o todas de una vez, con contador de resultados.
- **«Abrir con» de Android**: FreeHtml aparece en el diálogo del sistema para abrir archivos HTML, Markdown, TXT, JSON, CSS, JS, PDF y DOCX desde cualquier gestor de archivos.
- **Visor de PDF** con botón para compartir el archivo.
- **Visor de Word (.docx)** que respeta títulos, listas, tablas, enlaces, imágenes y formato de texto.
- **Zoom del editor** configurable (50 % – 300 %), con valor por defecto en Ajustes.
- **Modo incógnito**: abre archivos sin dejarlos en el historial y sin escribir cambios en el disco.
- **Historial** de archivos recientes con borrado selectivo.
- **Modo oscuro / claro / sistema**, persistente.
- **Idiomas**: Español, Inglés, Francés, Portugués (o sigue el idioma del sistema).
- **100 % local**: tus archivos nunca salen del dispositivo.

## ¿Por qué FreeHtml?

La mayoría de editores de HTML para Android muestran anuncios, piden cuenta o limitan funciones tras un pago. FreeHtml hace lo contrario: es software libre (GPL-3.0), no tiene anuncios ni rastreadores, no pide cuenta y funciona sin conexión. Lo que editas es tuyo y se queda en tu teléfono.

## Compilar desde el código fuente

```bash
git clone https://github.com/bash-666/FreeHtml.git
cd FreeHtml
./gradlew :app:assembleRelease
```

El APK se genera en `app/build/outputs/apk/release/`. Para firmarlo, coloca tu `keystore.properties` y tu keystore en la raíz del proyecto (ver `app/build.gradle.kts`); sin ellos la build sale sin firmar.

## Estructura del proyecto

```
app/src/main/java/com/freehtml/app/
├── data/          # Preferencias (DataStore), modelos y actualizaciones
├── ui/
│   ├── editor/    # Editor, visor PDF, vista previa (WebView)
│   ├── home/      # Pantalla principal e historial
│   └── settings/  # Ajustes
└── util/          # Conversión DOCX/Markdown→HTML, resolución de recursos
```

## English summary

FreeHtml is a free, ad-free, open-source Android viewer and editor for HTML, Markdown, TXT, JSON, CSS and JS files, with syntax highlighting, live preview, undo/redo and find & replace. It also opens PDF and Word (.docx) documents, appears in Android's "Open with" dialog, and works 100% locally: no accounts, no tracking, no ads. Requires Android 9.0 or higher. Download the APK from [Releases](https://github.com/bash-666/FreeHtml/releases).

## Licencia

Copyright (C) 2026 bash-666

Este programa es software libre: puedes redistribuirlo y/o modificarlo bajo los términos de la **GNU General Public License** publicada por la Free Software Foundation, en su versión 3 (o, si lo prefieres, cualquier versión posterior).

En resumen: puedes usar, copiar, modificar y distribuir el programa, incluso cobrar por las copias. Si compartes una versión modificada, debe seguir siendo libre bajo GPL-3.0, con el código fuente disponible y avisando qué cambiaste. No puedes cerrar el código ni demandar por patentes a quien lo use. Se entrega «tal cual», sin garantía.

Consulta el archivo [LICENSE](LICENSE) para ver el texto completo de la licencia.
