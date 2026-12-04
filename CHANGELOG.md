# react-native-passkeys

## 0.3.3-exodus.11

### Fixed

- Reject iOS passkey failures with Apple's `ASAuthorizationError` number as the error code instead of its error domain.
- Report iCloud Keychain off on iOS (Apple's error 1010, or 1004 with Apple's `Syncing platform authenticator` text) as `NOT_SUPPORTED: iCloud Keychain is off`, and an Apple error 1004 that says the app is not associated with the domain as the app site association error.

## 0.3.3-exodus.10

### Fixed

- Preserve Android Credential Manager exception classes and up to five cause classes on JavaScript errors without copying native cause messages.

## 0.3.2

### Patch Changes
- 7eca9ea: Fix iOS Safari crashing due to largeBlob empty object

  iOS Safari crashes when requesting a largeBlob credential with an empty object
  using the `get()` method.

  This patch passes undefined if the request does not include a largeBlob object.

## 0.3.1

### Minor Changes

- 739b73b: Adds `getPublicKey` method
  Fixes Android support for Expo SDK 51
  Fixes default attestation preference to `none` on iOS

## 0.2.3

- [Remove expo from iOS](https://github.com/ExodusMovement/react-native-passkeys/pull/1)
- [Publish only needed files](https://github.com/ExodusMovement/react-native-passkeys/pull/2)

## 0.1.6

### Patch Changes

- update client extension types

## 0.1.5

### Patch Changes

- fix AuthenticatorSelectionCriteria input

## 0.1.4

### Patch Changes

- remove only-allow preinstall

## 0.1.3

### Patch Changes

- update types to extend simplewebauthn

## 0.1.2

### Patch Changes

- 8aab9e3: Initial iOS and web implementation
