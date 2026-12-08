# Barcode Generator

A student specimen project: a native Android app written in plain Java that turns any text into a **Code 128** barcode. No Gradle, no third-party libraries. The barcode encoder is written from scratch.

![Barcode Generator poster](docs/poster.png)

## Screenshot

<img src="docs/screenshot.jpg" alt="Barcode Generator screenshot" width="300">

## Features

- Type a value (default `PRD-1001`) and tap **Generate**
- Barcode drawn with the value printed underneath
- **Download PNG** saves the image to `Pictures/Barcodes`
- **Copy** puts the value text on the clipboard
- Input check: empty or unsupported characters show a message instead of crashing

## Tested

The exported PNG files were scanned back with a separate QR/barcode reader app to confirm the encoder and checksum are correct.

| Value | Source scanned | Result |
|-------|----------------|--------|
| `Genes Acenas` | on-screen barcode | read back exactly |
| `The quick brown fox crawl` | exported PNG file | read back exactly |

Example of an exported PNG (25 characters):

<img src="docs/long-text-example.png" alt="Exported barcode for The quick brown fox crawl" width="500">

Tip: long values make thinner bars. Keep values short (about 30 characters or fewer) if the barcode will be shown small or printed small.

## How it works

The app follows four blocks, each taking an input and producing an output:

| Block | File | Input | Output |
|-------|------|-------|--------|
| 1. Encode | `Code128.java` | text | list of bar and space widths (with start code, checksum and stop code) |
| 2. Render | `BarcodeRenderer.java` | widths + text | `Bitmap` of the barcode |
| 3. Screen | `MainActivity.java` | user taps | preview, PNG file, clipboard text |
| 4. Build | `build.sh` | source files | signed `BarcodeGenerator.apk` |

**Code 128 (subset B)** supports ASCII characters 32 to 126. The checksum is the start value (104) plus each character's value multiplied by its position, taken modulo 103.

## Project structure

```
AndroidManifest.xml
build.sh                      build script (Android SDK tools only)
res/                          app name, colors, launcher icon
src/com/bainamigo/barcodegen/
    Code128.java
    BarcodeRenderer.java
    MainActivity.java
.github/workflows/build.yml   builds the APK on GitHub
docs/poster.png               promo poster
docs/screenshot.jpg           app screenshot
docs/long-text-example.png    exported PNG example
```

## Build

On a computer with the Android SDK and JDK 17:

```
bash build.sh
```

The APK is written to `build/BarcodeGenerator.apk`.

On GitHub: pushing to `main` runs the **Build APK** workflow, and the APK is attached to the run as an artifact.

## Releases

Push a version tag to publish an installable APK on the **Releases** page:

```
git tag v1.1
git push origin v1.1
```

## Requirements

- Android 10 (API 29) or newer
- No permissions needed

## License

See `LICENSE`.
