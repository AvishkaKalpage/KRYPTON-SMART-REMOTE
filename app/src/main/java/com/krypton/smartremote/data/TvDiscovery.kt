package com.krypton.smartremote.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket

data class DiscoveredTv(
    val host: String,
    val friendlyName: String,
    val model: String?,
    val manufacturer: String?,
) {
    val label: String get() = friendlyName.ifBlank { model ?: "Android TV ($host)" }
}

/** Finds Android/Google TVs by checking the Android TV Remote v2 pairing port. */
class TvDiscovery(private val context: Context) {
    suspend fun discover(): List<DiscoveredTv> = withContext(Dispatchers.IO) {
        val local = NetworkInterface.getNetworkInterfaces().asSequence()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { it.interfaceAddresses.asSequence() }
            .firstOrNull { it.address is Inet4Address && !it.address.isLoopbackAddress }
            ?: return@withContext emptyList()
        val addr = local.address as Inet4Address
        val prefix = local.networkPrefixLength.toInt()
        if (prefix !in 22..30) return@withContext emptyList()
        val octets = addr.address
        val base = octets.foldIndexed(0L) { i, acc, b -> acc or ((b.toLong() and 255) shl (8 * (3-i))) }
        val mask = (0xFFFFFFFFL shl (32-prefix)) and 0xFFFFFFFFL
        val network = base and mask
        val broadcast = network or (mask.inv() and 0xFFFFFFFFL)
        val hosts = ((network+1) until broadcast).map { v ->
            "${(v shr 24) and 255}.${(v shr 16) and 255}.${(v shr 8) and 255}.${v and 255}"
        }.filter { it != addr.hostAddress }
        coroutineScope {
            hosts.chunked(48).flatMap { batch ->
                batch.map { host -> async(Dispatchers.IO) {
                    val open = runCatching {
                        Socket().use { it.connect(InetSocketAddress(host, 6467), 350); true }
                    }.getOrDefault(false)
                    if (open) DiscoveredTv(host, "Android / Google TV", null, null) else null
                } }.awaitAll().filterNotNull()
            }
        }
    }
}
