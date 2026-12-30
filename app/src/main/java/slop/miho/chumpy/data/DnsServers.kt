package slop.miho.chumpy.data

import java.net.InetAddress

/**
 * The resolvers the tunnel hands to apps. The setting is the user's own text — addresses
 * separated by commas or spaces; blank means [DEFAULT]. Only plain IP addresses: the
 * system's VpnService takes nothing else (no host names, no DoH/DoT links).
 */
object DnsServers {
    val DEFAULT = listOf("1.1.1.1", "8.8.8.8")

    /** Public filtering resolvers, offered as one-tap choices. */
    const val ADGUARD = "94.140.14.14, 94.140.15.15"
    const val ADGUARD_FAMILY = "94.140.14.15, 94.140.15.16"
    const val CONTROL_D = "76.76.2.2, 76.76.10.2"

    private val ipv4 = Regex("""^((25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)\.){3}(25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)$""")
    private val ipv6Chars = Regex("""^[0-9A-Fa-f:.]+$""")

    /** The addresses in [text], or null when any entry is not a usable IP address. */
    fun parse(text: String): List<String>? {
        val entries = text.split(',', ';', ' ', '\n').filter(String::isNotBlank).distinct()
        return entries.takeIf { list -> list.all(::isUsable) }
    }

    /** What the tunnel should use for the stored [text]; never empty. */
    fun resolve(text: String): List<String> = parse(text)?.takeIf { it.isNotEmpty() } ?: DEFAULT

    private fun isUsable(entry: String): Boolean {
        // The shape is checked first, so getByName only ever reads a literal and never
        // goes to the network for a name.
        val literal = ipv4.matches(entry) || (':' in entry && ipv6Chars.matches(entry))
        if (!literal) return false
        val address = runCatching { InetAddress.getByName(entry) }.getOrNull() ?: return false
        return !address.isAnyLocalAddress && !address.isLoopbackAddress &&
            !address.isMulticastAddress && entry != "255.255.255.255"
    }
}
