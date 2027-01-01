package expo.modules.passkeys

import androidx.credentials.exceptions.*
import androidx.credentials.exceptions.domerrors.*
import androidx.credentials.exceptions.publickeycredential.CreatePublicKeyCredentialDomException
import androidx.credentials.exceptions.publickeycredential.GetPublicKeyCredentialDomException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CredentialFailureTest {
  @Test
  fun keepsLegacyMessagesAndUsesOnlyFixedReasons() {
    fun check(reason: String, message: String, vararg errors: Exception) {
      for (error in errors) assertEquals(CredentialFailure(reason, message), credentialFailure(error))
    }

    check("canceled", "USER_CANCELLED",
      CreateCredentialCancellationException(), GetCredentialCancellationException())
    check("interrupted", "Interrupted: null",
      CreateCredentialInterruptedException(), GetCredentialInterruptedException())
    check("providerConfiguration", "NOT_SUPPORTED: NotConfigured null",
      CreateCredentialProviderConfigurationException(), GetCredentialProviderConfigurationException())
    check("unsupported", "NOT_SUPPORTED: null",
      CreateCredentialUnsupportedException(), GetCredentialUnsupportedException())
    check("unknown", "UnknownError: detail",
      CreateCredentialUnknownException("detail"), GetCredentialUnknownException("detail"))
    check("noProvider", "UnhandledError: null", CreateCredentialNoCreateOptionException())
    check("unknown", "NoCredentials: null", NoCredentialException())
  }

  @Test
  fun classifiesDomErrorsWithoutUsingTheirText() {
    for ((error, reason) in listOf(
      ConstraintError() to "constraint", NotAllowedError() to "notAllowed",
      TimeoutError() to "timeout", SecurityError() to "security", AbortError() to "other"
    )) {
      val expected = CredentialFailure("dom", "DomError: $error", reason)
      assertEquals(expected, credentialFailure(CreatePublicKeyCredentialDomException(error)))
      assertEquals(expected, credentialFailure(GetPublicKeyCredentialDomException(error)))
    }
  }

  @Test
  fun rejectsMissingMalformedAndIncompleteResponsesForEachOperation() {
    val registration = """{"id":"a","rawId":"a","type":"public-key","response":{"clientDataJSON":"b","attestationObject":"c"}}"""
    val authentication = """{"id":"a","rawId":"a","type":"public-key","response":{"clientDataJSON":"b","authenticatorData":"d","signature":"s"}}"""
    for (operation in PasskeyOperation.entries) {
      for (json in listOf(null, "", "null", "{", "[]", "{}", """{"id":"a","response":{}}""")) {
        assertNull(operation.parseResponse(json))
      }
    }
    assertEquals("a", PasskeyOperation.CREATE.parseResponse(registration)?.get("id"))
    assertEquals("a", PasskeyOperation.GET.parseResponse(authentication)?.get("id"))
    assertNull(PasskeyOperation.CREATE.parseResponse(authentication))
    assertNull(PasskeyOperation.GET.parseResponse(registration))
  }
}
