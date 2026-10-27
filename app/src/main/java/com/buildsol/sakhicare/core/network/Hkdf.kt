
package com.buildsol.sakhicare.core.network

import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object Hkdf {

    private const val HMAC_ALGORITHM = "HmacSHA256"

    fun deriveKey(
        ikm: String,
        salt: String = "sakhi-secure-salt-2026",
        info: String = "sakhi-payload-enc-v1",
        length: Int = 32
    ): ByteArray {
        val ikmBytes = ikm.toByteArray(StandardCharsets.UTF_8)
        val saltBytes = salt.toByteArray(StandardCharsets.UTF_8)
        val infoBytes = info.toByteArray(StandardCharsets.UTF_8)

        val mac = Mac.getInstance(HMAC_ALGORITHM)

        // HKDF-Extract
        mac.init(SecretKeySpec(saltBytes, HMAC_ALGORITHM))
        val prk = mac.doFinal(ikmBytes)

        // HKDF-Expand
        val output = ByteArray(length)
        var previousBlock = ByteArray(0)
        var offset = 0
        var counter = 1

        while (offset < length) {
            mac.init(SecretKeySpec(prk, HMAC_ALGORITHM))
            mac.update(previousBlock)
            mac.update(infoBytes)
            mac.update(counter.toByte())

            previousBlock = mac.doFinal()

            val bytesToCopy = minOf(
                previousBlock.size,
                length - offset
            )

            System.arraycopy(
                previousBlock, 0,
                output, offset,
                bytesToCopy
            )

            offset += bytesToCopy
            counter++
        }

        return output
    }
}
