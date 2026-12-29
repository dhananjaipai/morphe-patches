# CallReel

- Package: `io.github.fluxism.callreel`
- APK type: APK
- Source tested: `CallReel-1.3.5.apk` (versionCode `13`, versionName `1.3.5`, compiled against upstream `https://github.com/fluxism/CallReel`)
- Supported targets (`Constants.kt`): `1.3.5`

## Patches

| Patch | Source | Target | Summary |
|---|---|---|---|
| Unlock CallReel Pro | `patches/src/main/kotlin/app/template/patches/callreel/CallReelProUnlockPatch.kt` | `com.kitsumed.shizucallrecorder.billing.BillingManager.computeEffectiveTier()` | Forces the effective subscription tier to `SubscriptionTier.PRO` |

## Anchors

### `computeEffectiveTier` entitlement gate

- Class/method: `com.kitsumed.shizucallrecorder.billing.BillingManager.computeEffectiveTier()Lcom/kitsumed/shizucallrecorder/billing/SubscriptionTier;`
- Fingerprint: `patches/src/main/kotlin/app/template/patches/callreel/CallReelProUnlockPatch.kt`
- Selectors: `definingClass`, `name = "computeEffectiveTier"`, return type `SubscriptionTier`, and strings `subscription_tier`, `is_pro_unlocked`, `free`, `pro`.
- Observed original behavior: reads the `subscription_tier` string preference, falls back to `is_pro_unlocked` (`"pro"` when true, otherwise `"free"`), maps the key case-insensitively to `SubscriptionTier`, and returns `FREE` when no key matches.
- Patch effect: prepends `sget-object v0, SubscriptionTier->PRO; return-object v0`, bypassing the preference lookup so every tier check sees `PRO`.
- Why stable: the app package and billing class/method names are unobfuscated in 1.3.5, and the preference keys are persisted app state. The patch still uses stable strings in addition to the class/method anchor.
- Drift symptoms: fingerprint finds zero methods or more than one method (`Failed to match the fingerprint`); patch build fails with a missing class/field if `SubscriptionTier.PRO` relocates.
- Why this gate: upstream `ProEntitlement.resolveTier(...)` is inlined by R8 into `BillingManager.reconcilePurchases(...)` in the APK, so it does not exist as a callable method. `computeEffectiveTier()` is the single shared entitlement gate used by `BillingManager`'s `ProState` initialization/refresh/reconcile, `currentTier()`, `hasPlusAccess()`, `hasProAccess()`, `isProUnlocked()`, `RecordingForegroundService`, and the PIN lock checks. Returning `PRO` therefore unlocks unlimited recording, Google Drive saving, AI transcription, PIN lock, and VIP support, including after a Play Billing refresh.
- Dead ends: patching `ProEntitlement.resolveTier` directly (absent from the DEX because R8 inlined it). Patching only `reconcilePurchases` would not cover initial `ProState` or `currentTier()` checks when Play Billing has not completed its query. Patching `SubscriptionTier.getHasProAccess` alone would leave the Plus gate (`hasPlusAccess`) free.
- Re-verify: extract `classes.dex`, disassemble/decompile `BillingManager`, confirm `computeEffectiveTier` reads `subscription_tier` and `is_pro_unlocked`; build the bundle, apply to `CallReel-1.3.5.apk`, then re-disassemble the patched `BillingManager` and confirm the inserted `sget-object`/`return-object` at the start of `computeEffectiveTier`.

## Verification matrix

| Version | Static | Packaging | Runtime | Notes |
|---|---|---|---|---|
| `1.3.5` | pass (`computeEffectiveTier` and strings confirmed in decompiled APK; fingerprint designed against it) | pass (bundle built and applied to the real APK; patched DEX re-disassembled to confirm the inserted `SubscriptionTier.PRO` return) | unverified (no device/emulator attached) | Unlocks all tiers at the shared effective-tier gate; billing state remains locally persisted but is ignored by the gate. |
