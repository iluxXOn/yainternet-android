package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.dto.GroupMapItem
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.ui.mobile.compose.BrandAmber
import com.v2ray.ang.ui.mobile.compose.BrandBackground
import com.v2ray.ang.ui.mobile.compose.BrandBackgroundGlow
import com.v2ray.ang.ui.mobile.compose.BrandCard
import com.v2ray.ang.ui.mobile.compose.BrandCardBorder
import com.v2ray.ang.ui.mobile.compose.BrandLime
import com.v2ray.ang.ui.mobile.compose.BrandLimeBright
import com.v2ray.ang.ui.mobile.compose.BrandOnLime
import com.v2ray.ang.ui.mobile.compose.BrandOrange
import com.v2ray.ang.ui.mobile.compose.BrandText
import com.v2ray.ang.ui.mobile.compose.BrandTextMuted
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.ui.mobile.main.MainStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** How long the button shows «Connecting…» when the service neither starts nor reports a failure. */
private const val CONNECT_PENDING_TIMEOUT_MS = 12_000L

/** What the home screen shows about the selected server; read from storage off the main thread. */
private data class SelectedServerInfo(
    val name: String,
    val groupName: String,
    val delayMillis: Long
)

/** The dark green page background with a soft glow behind the connect button. */
fun Modifier.brandBackground(): Modifier = background(
    Brush.radialGradient(
        colors = listOf(BrandBackgroundGlow, BrandBackground),
        radius = 1400f
    )
)

@Composable
fun BrandLogo(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.app_name)
    Row(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.ya_brand_left),
            color = BrandText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )
        Image(
            painter = painterResource(R.drawable.ic_ya_apple),
            contentDescription = null,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = stringResource(R.string.ya_brand_right),
            color = BrandText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.3).sp
        )
    }
}

/**
 * The «Я Интернет» home tab: logo, the big connect button, connection status with a one-tap
 * connection check, and the selected server with a shortcut to the server list.
 */
@Composable
fun MainHomeTab(
    isRunning: Boolean,
    status: MainStatus,
    formatStatus: (MainStatus) -> String,
    selectedGuid: String?,
    groups: List<GroupMapItem>,
    onAction: (MainAction) -> Unit,
    onOpenServers: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pending by remember { mutableStateOf(false) }
    LaunchedEffect(isRunning) { pending = false }
    LaunchedEffect(pending) {
        if (pending) {
            delay(CONNECT_PENDING_TIMEOUT_MS)
            pending = false
        }
    }

    val server by produceState<SelectedServerInfo?>(null, selectedGuid, groups) {
        val guid = selectedGuid
        value = if (guid.isNullOrEmpty()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                val profile = MmkvManager.decodeServerConfig(guid) ?: return@withContext null
                val groupName = groups.firstOrNull { it.id == profile.subscriptionId }?.remarks.orEmpty()
                val delay = MmkvManager.decodeServerAffiliationInfo(guid)?.testDelayMillis ?: 0L
                SelectedServerInfo(profile.remarks, groupName, delay)
            }
        }
    }

    val connecting = pending && !isRunning
    val testing = status is MainStatus.Testing || status is MainStatus.TestProgress

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrandLogo()
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PowerButton(
                    isRunning = isRunning,
                    connecting = connecting,
                    onClick = {
                        if (!isRunning && !connecting) pending = true
                        if (connecting) pending = false
                        onAction(MainAction.ToggleService)
                    }
                )
                Text(
                    text = stringResource(
                        when {
                            isRunning -> R.string.ya_status_connected
                            connecting -> R.string.ya_status_connecting
                            else -> R.string.ya_status_disconnected
                        }
                    ),
                    color = if (isRunning) BrandLime else BrandText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                val hint = when {
                    !isRunning -> if (connecting) "" else stringResource(R.string.ya_hint_tap_to_connect)
                    status is MainStatus.ConnectionTest || testing -> formatStatus(status)
                    else -> ""
                }
                if (hint.isNotEmpty()) {
                    Text(
                        text = hint,
                        color = BrandTextMuted,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
                if (isRunning) {
                    PillButton(
                        text = stringResource(R.string.ya_check_connection),
                        iconRes = R.drawable.ic_ya_activity,
                        enabled = !testing,
                        onClick = { onAction(MainAction.TestCurrentServer) }
                    )
                }
            }
        }

        ServerCard(server = server, onOpenServers = onOpenServers)
    }
}

@Composable
private fun PowerButton(isRunning: Boolean, connecting: Boolean, onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "power")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse"
    )
    val iconColor by animateColorAsState(if (isRunning) BrandOnLime else BrandLime, label = "icon")
    val label = stringResource(if (isRunning) R.string.ya_power_disconnect else R.string.ya_power_connect)

    Box(
        modifier = Modifier
            .size(212.dp)
            .border(1.dp, BrandLime.copy(alpha = 0.10f), CircleShape)
            .background(BrandLime.copy(alpha = 0.03f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isRunning) {
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .scale(1f + 0.3f * pulse)
                    .alpha(0.6f * (1f - pulse))
                    .border(2.dp, BrandLime, CircleShape)
            )
        }
        if (connecting) {
            CircularProgressIndicator(
                modifier = Modifier.size(188.dp),
                color = BrandLime,
                trackColor = BrandLime.copy(alpha = 0.12f),
                strokeWidth = 3.dp
            )
        }
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(
                2.dp,
                if (isRunning) Color(0xFFD4FF7A) else BrandLime.copy(alpha = 0.4f)
            ),
            modifier = Modifier
                .size(164.dp)
                .shadow(
                    elevation = if (isRunning) 28.dp else 10.dp,
                    shape = CircleShape,
                    ambientColor = if (isRunning) BrandLime else Color.Black,
                    spotColor = if (isRunning) BrandLime else Color.Black
                )
                .semantics { contentDescription = label }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isRunning) {
                            Brush.verticalGradient(listOf(BrandLimeBright, Color(0xFFA3DF2C)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFF131E14), Color(0xFF0F1810)))
                        }
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ya_power),
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = label.uppercase(),
                    color = iconColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun PillButton(text: String, iconRes: Int, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(24.dp),
        color = BrandLime.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, BrandLime.copy(alpha = 0.35f)),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = BrandLime,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                color = BrandLime,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ServerCard(server: SelectedServerInfo?, onOpenServers: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = BrandCard,
        border = BorderStroke(1.dp, BrandCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.ya_current_server),
                color = BrandTextMuted,
                fontSize = 14.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ya_globe_pin),
                        contentDescription = null,
                        tint = BrandLime,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = server?.name?.ifBlank { null } ?: stringResource(R.string.ya_no_server),
                        color = BrandText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (server != null) {
                        val parts = buildList {
                            if (server.groupName.isNotBlank()) add(server.groupName)
                            if (server.delayMillis > 0) add(stringResource(R.string.ya_ping_ms, server.delayMillis))
                        }
                        if (parts.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = parts.joinToString(" · "),
                                    color = BrandTextMuted,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (server.delayMillis > 0) {
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        Modifier
                                            .size(7.dp)
                                            .background(pingColor(server.delayMillis), CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
                Surface(
                    onClick = onOpenServers,
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, BrandLime.copy(alpha = 0.35f)),
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 11.dp, bottom = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                if (server == null) R.string.ya_add_subscription else R.string.ya_change_server
                            ),
                            color = BrandLime,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            painter = painterResource(R.drawable.ic_ya_chevron_right),
                            contentDescription = null,
                            tint = BrandLime,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun pingColor(delayMillis: Long): Color = when {
    delayMillis < 150 -> BrandLime
    delayMillis < 400 -> BrandAmber
    else -> BrandOrange
}
