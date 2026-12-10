package com.cjackeroo.twinspace.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest

/**
 * Tells official TwinSpace builds (signed with the maintainer's release key) apart from rebuilds
 * published elsewhere. Anyone can build the open-source code, but only official builds carry
 * this certificate.
 */
object OfficialBuild {
    /** SHA-256 of TwinSpace's release signing certificate. */
    const val CERT_SHA256 = "75052BFD22F18DA05B9C0BB4555592465E33F2D24C3A270E1058DAEF9188BFCB"

    fun isOfficial(context: Context): Boolean = runCatching {
        val pm = context.packageManager
        val certs = if (Build.VERSION.SDK_INT >= 28) {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            info.signingInfo?.apkContentsSigners.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures.orEmpty()
        }
        certs.any { sig ->
            MessageDigest.getInstance("SHA-256").digest(sig.toByteArray())
                .joinToString("") { "%02X".format(it) } == CERT_SHA256
        }
    }.getOrDefault(false)
}
