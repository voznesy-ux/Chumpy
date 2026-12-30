package slop.miho.chumpy.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DnsServersTest {
    @Test
    fun blankMeansDefault() {
        assertEquals(DnsServers.DEFAULT, DnsServers.resolve("  "))
    }

    @Test
    fun readsAddressesAndDropsRepeats() {
        assertEquals(
            listOf("94.140.14.14", "2a10:50c0::ad1:ff"),
            DnsServers.parse("94.140.14.14, 2a10:50c0::ad1:ff 94.140.14.14"),
        )
    }

    @Test
    fun rejectsNamesLinksAndUnusableAddresses() {
        listOf("dns.adguard.com", "https://dns.adguard-dns.com/dns-query", "256.1.1.1",
            "1.1.1", "127.0.0.1", "0.0.0.0", "::1", "224.0.0.1", "1.1.1.1, abc")
            .forEach { assertNull(it, DnsServers.parse(it)) }
    }
}
