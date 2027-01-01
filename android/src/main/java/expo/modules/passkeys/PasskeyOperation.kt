package expo.modules.passkeys

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken

internal enum class PasskeyOperation(val code: String) {
  CREATE("Passkey Create"),
  GET("Passkey Get");

  fun parseResponse(json: String?): Map<String, Any>? {
    if (json.isNullOrBlank()) return null
    val credential: Map<String, Any> = try {
      Gson().fromJson<Map<String, Any>?>(json, credentialType) ?: return null
    } catch (error: JsonParseException) {
      return null
    }
    if (credential["type"] != "public-key" || !credential.hasText("id") || !credential.hasText("rawId")) return null
    val response = credential["response"] as? Map<*, *> ?: return null
    if (!response.hasText("clientDataJSON")) return null
    return credential.takeIf {
      when (this) {
        CREATE -> response.hasText("attestationObject")
        GET -> response.hasText("authenticatorData") && response.hasText("signature")
      }
    }
  }
}

private val credentialType = TypeToken.getParameterized(Map::class.java, String::class.java, Any::class.java).type

private fun Map<*, *>.hasText(key: String) = !(get(key) as? String).isNullOrBlank()
