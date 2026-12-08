# Barcode Generator (student specimen project)

Native Android, pure Java, no Gradle, no third-party libraries.

Files
- Code128.java: Code 128 (subset B) encoder with checksum
- BarcodeRenderer.java: draws bars + text into a Bitmap
- MainActivity.java: UI (input, Generate, preview, Download PNG, Copy)

Build: `bash build.sh` (needs Android SDK + JDK 17), or push to GitHub and run the "Build APK" workflow.
Download PNG saves to Pictures/Barcodes. Copy puts the value text on the clipboard.
