package expo.modules.passkeys

import androidx.credentials.exceptions.*
import androidx.credentials.exceptions.domerrors.ConstraintError
import androidx.credentials.exceptions.domerrors.DomError
import androidx.credentials.exceptions.domerrors.NotAllowedError
import androidx.credentials.exceptions.domerrors.SecurityError
import androidx.credentials.exceptions.domerrors.TimeoutError
import androidx.credentials.exceptions.publickeycredential.CreatePublicKeyCredentialDomException
import androidx.credentials.exceptions.publickeycredential.GetPublicKeyCredentialDomException

internal data class CredentialFailure(
  val reason: String,
  val message: String,
  val domReason: String? = null
)

internal fun credentialFailure(error: Exception): CredentialFailure {
  val detail = when (error) {
    is CreateCredentialException -> error.errorMessage
    is GetCredentialException -> error.errorMessage
    else -> null
  }

  // Keep legacy messages intact. Only the fixed reason fields are safe to report.
  return when (error) {
    is CreatePublicKeyCredentialDomException -> domFailure(error.domError)
    is GetPublicKeyCredentialDomException -> domFailure(error.domError)
    is CreateCredentialCancellationException, is GetCredentialCancellationException ->
      CredentialFailure("canceled", "USER_CANCELLED")
    is CreateCredentialInterruptedException, is GetCredentialInterruptedException ->
      CredentialFailure("interrupted", "Interrupted: $detail")
    is CreateCredentialProviderConfigurationException, is GetCredentialProviderConfigurationException ->
      CredentialFailure("providerConfiguration", "NOT_SUPPORTED: NotConfigured $detail")
    is CreateCredentialUnsupportedException, is GetCredentialUnsupportedException ->
      CredentialFailure("unsupported", "NOT_SUPPORTED: $detail")
    is CreateCredentialUnknownException, is GetCredentialUnknownException ->
      CredentialFailure("unknown", "UnknownError: $detail")
    is CreateCredentialNoCreateOptionException -> CredentialFailure("noProvider", "UnhandledError: $detail")
    is NoCredentialException -> CredentialFailure("unknown", "NoCredentials: $detail")
    else -> CredentialFailure("unknown", "UnhandledError: $detail")
  }
}

private fun domFailure(error: DomError): CredentialFailure {
  val reason = when (error) {
    is ConstraintError -> "constraint"
    is NotAllowedError -> "notAllowed"
    is TimeoutError -> "timeout"
    is SecurityError -> "security"
    else -> "other"
  }
  return CredentialFailure("dom", "DomError: $error", reason)
}
