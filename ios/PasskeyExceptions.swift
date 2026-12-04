import Foundation

enum AppError: Error {
  case notSupportedException
  case notConfiguredException
  case iCloudKeychainOffException
  case pendingPasskeyRequestException
  case deviceAuthenticationException
  case userCancelledException
  case invalidChallengeException
  case missingUserIdException
  case invalidUserIdException
  case missingRelyingPartyIdException
  case invalidPrfFirstValueException
  case invalidPrfSecondValueException
  case invalidLargeBlobDataException
  case passkeyRequestFailedException(Error)
  case passkeyAuthorizationFailedException(Error)
  case genericError(String)
}

extension AppError: LocalizedError {
  var errorDescription: String? {
    switch self {
      case .notConfiguredException:
        return "Your Apple app site association is not properly configured."
      case .notSupportedException:
        return "NOT_SUPPORTED: Passkeys are not supported on this iOS version. Please use iOS 15 or above."
      case .iCloudKeychainOffException:
        return "NOT_SUPPORTED: iCloud Keychain is off"
      case .pendingPasskeyRequestException:
        return "There is already a pending passkey request"
      case .deviceAuthenticationException:
        return "NOT_SUPPORTED: Device authentication is not available. Enable passcode (or biometrics)."
      case .userCancelledException:
        return "USER_CANCELLED"
      case .invalidChallengeException:
        return "The provided challenge was invalid"
      case .missingUserIdException:
        return "`userId` is required"
      case .invalidUserIdException:
        return "The provided userId was invalid"
      case .missingRelyingPartyIdException:
        return "Missing relying party ID"
      case .invalidPrfFirstValueException:
        return "Invalid base64URL encoded PRF first value"
      case .invalidPrfSecondValueException:
        return "Invalid base64URL encoded PRF second value"
      case .invalidLargeBlobDataException:
        return "Invalid base64URL encoded large blob data"
      case .passkeyRequestFailedException(let originalError):
        return "The passkey request failed: \(originalError.localizedDescription)"
      case .passkeyAuthorizationFailedException(let originalError):
        return "The passkey authorization failed: \(originalError.localizedDescription)"
      case .genericError(let message):
        return message
    }
  }
}
