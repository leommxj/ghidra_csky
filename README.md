# A Ghidra Processor Module for C-SKY v2 ISA

## Installing the extension
* Download the built extension from GitHub
  * Visit the [Releases](../../releases) page, normally use the latest release
  * Download the built extension zip file, the name will be similar to:
    `ghidra_12.2_PUBLIC_YYYYMMDD_CSKY.zip`
  * Use the package built for your Ghidra version. Ghidra 12.2 requires JDK 25.
* Install the extension into Ghidra
  * Start Ghidra
  * Open `File->Install Extensions...`
  * Press the `+` icon found in the top right of the `Install Extensions` window
  * Navigate to the file location where you downloaded the extension zip file
    above and select it
  * Press `OK`
  * You will be prompted to restart Ghidra for the changes to take effect

## Building and releasing

With JDK 25 and Gradle 9.1.0 installed, set `GHIDRA_INSTALL_DIR` to the absolute
path of an extracted Ghidra 12.2 distribution and run from the repository root:

```sh
"$GHIDRA_INSTALL_DIR/support/sleigh" -a CSKY/data/languages
gradle -p CSKY buildExtension
```

The ZIP in `CSKY/dist` contains both compiled `.sla` files and SLEIGH sources.
Pushing a `v*` tag builds that revision and creates a GitHub Release with the ZIP
and `SHA256SUMS`. Publishing a Release manually also builds its tag and uploads
the files. The target Ghidra version is fixed in `.github/workflows/build.yml`.

## TODO List

### Instructions
see [Instructions](./Instructions.md)

## License

Licensed under the [Apache License 2.0](LICENSE).
