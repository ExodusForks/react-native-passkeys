package expo.modules.passkeys

import android.app.Activity
import android.app.KeyguardManager
import android.os.Build
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.ReadableMap
import com.facebook.react.common.LifecycleState
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReactNativePasskeysModule internal constructor(private val context: ReactApplicationContext) :
        ReactContextBaseJavaModule(context) {

  private val mainScope = CoroutineScope(Dispatchers.Main)

  companion object {
    const val NAME = "ReactNativePasskeys"
  }

  override fun getName(): String {
    return NAME
  }

  @ReactMethod(isBlockingSynchronousMethod = true)
  fun isSupported(): Boolean {
    val minApiLevelPasskeys = 28
    val currentApiLevel = android.os.Build.VERSION.SDK_INT
    return currentApiLevel >= minApiLevelPasskeys
  }

  @ReactMethod(isBlockingSynchronousMethod = true)
  fun isAutoFillAvailable(): Boolean {
    return false
  }

  @ReactMethod
  fun create(request: ReadableMap, promise: Promise) {
    launchPasskey(PasskeyOperation.CREATE, promise) { activity, manager ->
      val options = CreatePublicKeyCredentialRequest(Gson().toJson(request.toHashMap()))
      val result = manager.createCredential(activity, options)
      (result as? CreatePublicKeyCredentialResponse)?.registrationResponseJson
    }
  }

  @ReactMethod
  fun get(request: ReadableMap, promise: Promise) {
    launchPasskey(PasskeyOperation.GET, promise) { activity, manager ->
      val option = GetPublicKeyCredentialOption(Gson().toJson(request.toHashMap()))
      val result = manager.getCredential(activity, GetCredentialRequest(listOf(option)))
      (result.credential as? PublicKeyCredential)?.authenticationResponseJson
    }
  }

  @ReactMethod
  fun getDeviceSecurityStatus(promise: Promise) {
    val status = try {
      context.getSystemService(KeyguardManager::class.java)?.isDeviceSecure
    } catch (error: RuntimeException) {
      null
    }
    promise.resolve(when (status) {
      true -> "secure"
      false -> "unsecured"
      null -> "unknown"
    })
  }

  @ReactMethod
  fun openCredentialSettings(promise: Promise) {
    mainScope.launch {
      val activity = foregroundActivity()
      if (Build.VERSION.SDK_INT < 34 || activity == null) {
        promise.resolve("unavailable")
        return@launch
      }
      val result = try {
        CredentialManager.create(activity).createSettingsPendingIntent().send()
        "opened"
      } catch (error: Exception) {
        "unavailable"
      }
      promise.resolve(result)
    }
  }

  private fun foregroundActivity() = context.currentActivity?.takeIf {
    context.lifecycleState == LifecycleState.RESUMED && !it.isFinishing && !it.isDestroyed
  }

  private fun launchPasskey(
    operation: PasskeyOperation,
    promise: Promise,
    request: suspend (Activity, CredentialManager) -> String?
  ) {
    mainScope.launch {
      val activity = foregroundActivity()
      if (activity == null) {
        reject(promise, operation, CredentialFailure("noActivity", "No foreground activity"))
        return@launch
      }
      val json = try {
        request(activity, CredentialManager.create(context))
      } catch (error: Exception) {
        reject(promise, operation, credentialFailure(error), error)
        return@launch
      }
      val response = withContext(Dispatchers.Default) { operation.parseResponse(json) }
      if (response == null) {
        reject(promise, operation, CredentialFailure("invalidResponse", "Invalid passkey response"))
      } else {
        promise.resolve(Arguments.makeNativeMap(response))
      }
    }
  }

  private fun reject(
    promise: Promise,
    operation: PasskeyOperation,
    failure: CredentialFailure,
    error: Throwable? = null
  ) {
    val userInfo = Arguments.createMap().apply {
      putString("passkeyReason", failure.reason)
      failure.domReason?.let { putString("domReason", it) }
      if (error != null) {
        putArray("nativeExceptionClasses", Arguments.fromList(nativeExceptionClasses(error)))
      }
    }
    promise.reject(operation.code, failure.message, error, userInfo)
  }
}
