package eu.mokrzycki.viewowl.core.data.update

import android.content.pm.PackageManager
import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Test

class SignerFlagsTest {

    @Test
    fun legacyDevicesUseSignatureFlag() {
        // minSdk is 26, so Android 8.0 and 8.1 still read the plain signatures array.
        assertEquals(PackageManager.GET_SIGNATURES, SignerFlags.forSdk(Build.VERSION_CODES.O))
        assertEquals(PackageManager.GET_SIGNATURES, SignerFlags.forSdk(Build.VERSION_CODES.O_MR1))
    }

    @Test
    fun pieAndNewerUseSigningInfo() {
        assertEquals(PackageManager.GET_SIGNING_CERTIFICATES, SignerFlags.forSdk(Build.VERSION_CODES.P))
        assertEquals(PackageManager.GET_SIGNING_CERTIFICATES, SignerFlags.forSdk(36))
    }
}
