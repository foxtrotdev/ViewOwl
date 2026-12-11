package eu.mokrzycki.viewowl.core.data.update

import android.content.pm.PackageManager
import android.os.Build

/**
 * Package flags used when reading the signer of an APK.
 *
 * `GET_SIGNATURES` still works on API 26 and 27, which are inside our `minSdk`
 * range, so both branches must stay available and covered by tests.
 */
internal object SignerFlags {

    @Suppress("DEPRECATION")
    fun forSdk(sdk: Int): Int =
        if (sdk >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
}
