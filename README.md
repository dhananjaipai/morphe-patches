# Custom Patches

Morphe patches for some android apps. These patches are not affiliated with the app developers and may violate their terms of service. Use at your own risk.

## How to use

Add this repository URL as a patch source in Morphe Manager, or apply the released `patches-*.mpp` bundle with Morphe Desktop.

## Patches

> **Note:** The PocketPal patch is not needed for Android APKs downloaded from [PocketPal's GitHub](https://github.com/a-ghorbani/pocketpal-ai) releases, which are already ungated. It was added only to learn and test the agentic patch-generation setup.

<!-- PATCHES_START -->
| Patch | Description | App | Version |
|---|---|---|---|
| **Unlock PocketPal Plus** | Unlocks PocketPal Plus premium features (hands-free voice mode and local API server). | `com.pocketpalai` | `1.25.1` |
<!-- PATCHES_END -->


## Building locally

```bash
./gradlew buildAndroid
```

The built bundle is written to `patches/build/libs/patches-*.mpp`. Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) and [patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md) for more information.

## License

PocketPal Patches are licensed under the [GNU General Public License v3.0](LICENSE).
