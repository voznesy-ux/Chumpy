package slop.miho.chumpy.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import slop.miho.chumpy.R
import slop.miho.chumpy.data.DnsServers

/**
 * The tunnel's DNS: ready filtering resolvers as chips, or the user's own addresses. A typed
 * value is saved on Done or when the field loses focus, never per keystroke — every save
 * that changes the servers restarts a running tunnel.
 */
@Composable
internal fun DnsRow(value: String, onChange: (String) -> Unit) {
    var text by remember(value) { mutableStateOf(value) }
    val valid = DnsServers.parse(text) != null
    val focus = LocalFocusManager.current
    fun save() {
        val entries = DnsServers.parse(text) ?: return
        val normalized = entries.joinToString(", ")
        text = normalized
        if (normalized != value) onChange(normalized)
    }
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = stringResource(R.string.dns_title),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                stringResource(R.string.dns_default) to "",
                "AdGuard" to DnsServers.ADGUARD,
                stringResource(R.string.dns_adguard_family) to DnsServers.ADGUARD_FAMILY,
                "Control D" to DnsServers.CONTROL_D,
            ).forEach { (label, servers) ->
                FilterChip(
                    selected = value == servers,
                    onClick = {
                        focus.clearFocus()
                        text = servers
                        onChange(servers)
                    },
                    label = { Text(label) },
                )
            }
        }
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            isError = !valid,
            label = { Text(stringResource(R.string.dns_custom)) },
            supportingText = {
                Text(stringResource(if (valid) R.string.dns_hint else R.string.dns_invalid))
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                save()
                focus.clearFocus()
            }),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (!it.isFocused) save() },
        )
    }
}
