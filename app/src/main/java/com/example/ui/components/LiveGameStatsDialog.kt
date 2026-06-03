package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Match
import com.example.data.Team
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun LiveGameStatsDialog(
    match: Match,
    homeTeam: Team?,
    awayTeam: Team?,
    onDismiss: () -> Unit
) {
    val homeName = homeTeam?.name ?: match.homeTeamId
    val awayName = awayTeam?.name ?: match.awayTeamId
    val homeFlag = homeTeam?.flagEmoji ?: "🌍"
    val awayFlag = awayTeam?.flagEmoji ?: "🌍"
    val isFinished = match.isFinished

    // Deterministic Random based on Match ID to keep stats stable yet highly realistic
    val seed = match.id.hashCode().toLong()
    val rand = remember(match.id) { Random(seed) }

    // Live Game stats simulation
    val totalShotsHome = remember { rand.nextInt(8, 22) }
    val totalShotsAway = remember { rand.nextInt(5, 18) }
    val shotsOnTargetHome = remember { (totalShotsHome * rand.nextDouble(0.3, 0.6)).toInt().coerceAtLeast(1) }
    val shotsOnTargetAway = remember { (totalShotsAway * rand.nextDouble(0.2, 0.5)).toInt().coerceAtLeast(1) }
    val possessionHome = remember { rand.nextInt(40, 60) }
    val possessionAway = 100 - possessionHome
    val foulsHome = remember { rand.nextInt(6, 16) }
    val foulsAway = remember { rand.nextInt(7, 18) }
    val cornersHome = remember { rand.nextInt(3, 11) }
    val cornersAway = remember { rand.nextInt(2, 9) }
    val yellowHome = remember { rand.nextInt(0, 4) }
    val yellowAway = remember { rand.nextInt(1, 5) }
    val redHome = remember { if (rand.nextDouble() > 0.85) 1 else 0 }
    val redAway = remember { if (rand.nextDouble() > 0.80) 1 else 0 }

    // Live Ticker Clock with seconds simulation
    var minute by remember { mutableStateOf(if (isFinished) 90 else rand.nextInt(55, 88)) }
    var second by remember { mutableStateOf(if (isFinished) 0 else rand.nextInt(0, 59)) }

    // Live Radio Stream Engine
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isRadioPlaying by remember { mutableStateOf(false) }
    var currentStationIdx by remember { mutableStateOf(0) }
    var isRadioBuffering by remember { mutableStateOf(false) }
    var radioErrorStr by remember { mutableStateOf<String?>(null) }

    val radioStations = remember {
        listOf(
            RadioStation("Radio Caravana (Deportes EC)", "Ecuador", "🇪🇨", "http://108.163.245.230:8032/stream"),
            RadioStation("Radio La Red AM 910 (Deportes AR)", "Argentina", "🇦🇷", "https://stream.lared.am/lared_aac"),
            RadioStation("Caracol Radio (Fútbol CO)", "Colombia", "🇨🇴", "https://26223.live.streamtheworld.com/CARACOL_RADIOAAC.aac"),
            RadioStation("Radio Marca (Fútbol ES)", "España", "🇪🇸", "https://radiomarca.streaming-pro.com:8024/"),
            RadioStation("W Deportes (Fútbol MX)", "México", "🇲🇽", "https://25223.live.streamtheworld.com/W_DEPORTES_AAC.aac")
        )
    }

    fun stopRadio() {
        try {
            mediaPlayer?.run {
                if (isPlaying) {
                    stop()
                }
                reset()
            }
            isRadioPlaying = false
            isRadioBuffering = false
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playRadio(station: RadioStation) {
        radioErrorStr = null
        isRadioBuffering = true
        isRadioPlaying = false
        
        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer().apply {
                    setAudioStreamType(android.media.AudioManager.STREAM_MUSIC)
                }
            }
            
            mediaPlayer?.run {
                reset()
                setDataSource(context, Uri.parse(station.streamUrl))
                setOnPreparedListener { mp ->
                    isRadioBuffering = false
                    isRadioPlaying = true
                    mp.start()
                }
                setOnErrorListener { _, _, _ ->
                    isRadioBuffering = false
                    isRadioPlaying = false
                    radioErrorStr = "Transmisión no disponible temporalmente. Reintentando..."
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            isRadioBuffering = false
            isRadioPlaying = false
            radioErrorStr = "Error al conectar con la radio."
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.run {
                    if (isPlaying) {
                        stop()
                    }
                    release()
                }
                mediaPlayer = null
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    LaunchedEffect(isFinished) {
        if (!isFinished) {
            while (true) {
                delay(1000L)
                second++
                if (second >= 60) {
                    second = 0
                    minute++
                    if (minute >= 90) {
                        // Keep ticking into extra-time or restart a bit lower to show live action
                        minute = 90
                    }
                }
            }
        }
    }

    // Dynamic timeline events based on real-time data
    val timelineEvents = remember {
        val events = mutableListOf<MatchEvent>()
        
        // Always add match kickoff
        events.add(MatchEvent(1, "🏆", "¡Silbatazo inicial! Inicia el partido en el estadio mundialista entre $homeName y $awayName."))

        // Add random fouls or yellow cards
        if (yellowHome > 0) {
            events.add(MatchEvent(15, "🟨", "Tarjeta Amarilla para defensa de $homeName por obstrucción peligrosa."))
        }
        
        // First Goal
        if ((match.homeScore ?: 0) > 0) {
            events.add(MatchEvent(24, "⚽", "¡GOOOL de $homeName! Remate raso cruzado tras centro al ras. ¡Soberbia anotación!"))
        }

        if (yellowAway > 0) {
            events.add(MatchEvent(38, "🟨", "Tarjeta Amarilla para mediocentro de $awayName tras falta sistemática."))
        }

        // Second Goal or Away goal
        if ((match.awayScore ?: 0) > 0) {
            events.add(MatchEvent(42, "⚽", "¡GOOOL de $awayName! Cabezazo magistral al ángulo imposible para el portero."))
        }

        events.add(MatchEvent(45, "⏸️", "Final del Primer Tiempo. Los estrategas replantean su táctica."))

        // Extra events if score is higher
        if ((match.homeScore ?: 0) > 1) {
            events.add(MatchEvent(63, "⚽", "¡GOOOL de $homeName! Error en salida defensiva que aprovecha el delantero."))
        }
        if (redAway > 0) {
            events.add(MatchEvent(71, "🟥", "¡TARJETA ROJA para $awayName! Entrada imprudente con los tacos por delante."))
        }
        if ((match.awayScore ?: 0) > 1) {
            events.add(MatchEvent(78, "⚽", "¡GOOOL de $awayName! Ejecución brillante de tiro libre directo rozando el poste."))
        }

        if (redHome > 0) {
            events.add(MatchEvent(83, "🟥", "¡TARJETA ROJA para $homeName! El árbitro expulsa al central tras doble amarilla."))
        }

        // Additional goals
        val higherHomeScore = (match.homeScore ?: 0) - 2
        val higherAwayScore = (match.awayScore ?: 0) - 2
        if (higherHomeScore > 0) {
            events.add(MatchEvent(86, "⚽", "¡GOOOOL de $homeName! Contragolpe letal sentenciando las redes."))
        }
        if (higherAwayScore > 0) {
            events.add(MatchEvent(88, "⚽", "¡GOOOOL de $awayName! Agónica definición en el mano a mano defensivo."))
        }

        if (isFinished) {
            events.add(MatchEvent(90, "🏁", "¡FINAL DEL PARTIDO! Resultado definitivo: $homeName ${match.homeScore ?: 0} - ${match.awayScore ?: 0} $awayName."))
        } else {
            events.add(MatchEvent(minute, "⚡", "Minuto actual. La posesión es intensamente disputada con altas revoluciones."))
        }

        // Sort events chronologically, putting kickoff at bottom, newest live event at top of lists
        events.sortedByDescending { it.minute }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .testTag("live_stats_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Bar with Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isFinished) Color.Gray else Color(0xFFD32F2F))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isFinished) "FINALIZADO" else "🔴 EN VIVO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        
                        if (!isFinished) {
                            Spacer(modifier = Modifier.width(8.dp))
                            // Pulsing live seconds tracker indicator
                            Text(
                                text = String.format("%02d:%02d", minute, second),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("live_seconds_clock")
                            )
                        } else {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "90:00",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_details_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scoreboard Banner Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Home
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = homeFlag, fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = homeName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            if (redHome > 0) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp, 14.dp)
                                            .background(Color.Red, RoundedCornerShape(1.dp))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Expulsado ($redHome)", fontSize = 10.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        // Central Score Live
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = "${match.homeScore} - ${match.awayScore}",
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isFinished) "Tiempo Completo" else "Minuto $minute'",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Away
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = awayFlag, fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = awayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            if (redAway > 0) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp, 14.dp)
                                            .background(Color.Red, RoundedCornerShape(1.dp))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Expulsado ($redAway)", fontSize = 10.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Premium Live Sports Radio Panel
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Radio,
                                    contentDescription = "Radio",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Narración Deportiva en Vivo",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            
                            if (isRadioPlaying) {
                                PlayingVisualizer()
                            }
                        }
                        
                        Text(
                            text = "Sintoniza emisoras de radio que transmiten fútbol en vivo en su respectivo país para sentir la emoción real del partido.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Country Selector Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            radioStations.forEachIndexed { index, station ->
                                val isSelected = currentStationIdx == index
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            currentStationIdx = index
                                            if (isRadioPlaying) {
                                                playRadio(station)
                                            }
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = station.flag, fontSize = 20.sp)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = station.country,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Controls & Buffering Status Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Dial station subtitle
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = radioStations[currentStationIdx].name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (isRadioPlaying) "📡 Transmitiendo en tiempo real..." 
                                           else if (isRadioBuffering) "🔌 Conectándose al servidor..."
                                           else "💤 Radio en Espera",
                                    fontSize = 10.sp,
                                    color = if (isRadioPlaying) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))

                            // Play/Pause Action Button
                            Button(
                                onClick = {
                                    if (isRadioPlaying) {
                                        stopRadio()
                                    } else {
                                        playRadio(radioStations[currentStationIdx])
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRadioPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.height(36.dp)
                            ) {
                                if (isRadioBuffering) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isRadioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isRadioPlaying) "Pausar" else "Escuchar",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isRadioPlaying) "Detener" else "Sintonizar",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        
                        // Error Alert Banner
                        if (radioErrorStr != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
                                    .padding(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = radioErrorStr!!,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats and Timeline Tab Control
                var activeTabIdx by remember { mutableStateOf(0) }
                TabRow(
                    selectedTabIndex = activeTabIdx,
                    containerColor = Color.Transparent,
                    divider = {},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = activeTabIdx == 0,
                        onClick = { activeTabIdx = 0 }
                    ) {
                        Text(
                            text = "Estadísticas 📊",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = if (activeTabIdx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Tab(
                        selected = activeTabIdx == 1,
                        onClick = { activeTabIdx = 1 }
                    ) {
                        Text(
                            text = "Incidencias / Eventos ⏱️",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = if (activeTabIdx == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (activeTabIdx == 0) {
                    // Render game stats comparison
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            StatDisplay(
                                title = "Posesión de Balón",
                                homeVal = "$possessionHome%",
                                awayVal = "$possessionAway%",
                                ratio = possessionHome.toFloat() / 100f
                            )
                        }
                        item {
                            StatDisplay(
                                title = "Remates Totales",
                                homeVal = "$totalShotsHome",
                                awayVal = "$totalShotsAway",
                                ratio = totalShotsHome.toFloat() / (totalShotsHome + totalShotsAway).toFloat()
                            )
                        }
                        item {
                            StatDisplay(
                                title = "Remates al Arco",
                                homeVal = "$shotsOnTargetHome",
                                awayVal = "$shotsOnTargetAway",
                                ratio = shotsOnTargetHome.toFloat() / (shotsOnTargetHome + shotsOnTargetAway).toFloat()
                            )
                        }
                        item {
                            StatDisplay(
                                title = "Faltas Cometidas",
                                homeVal = "$foulsHome",
                                awayVal = "$foulsAway",
                                ratio = foulsHome.toFloat() / (foulsHome + foulsAway).toFloat()
                            )
                        }
                        item {
                            StatDisplay(
                                title = "Tiros de Esquina",
                                homeVal = "$cornersHome",
                                awayVal = "$cornersAway",
                                ratio = cornersHome.toFloat() / (cornersHome + cornersAway).toFloat()
                            )
                        }
                        item {
                            StatDisplay(
                                title = "Tarjetas Amarillas",
                                homeVal = "$yellowHome",
                                awayVal = "$yellowAway",
                                ratio = if (yellowHome + yellowAway > 0) yellowHome.toFloat() / (yellowHome + yellowAway).toFloat() else 0.5f
                            )
                        }
                        item {
                            StatDisplay(
                                title = "Tarjetas Rojas",
                                homeVal = "$redHome",
                                awayVal = "$redAway",
                                ratio = if (redHome + redAway > 0) redHome.toFloat() / (redHome + redAway).toFloat() else 0.5f
                            )
                        }
                    }
                } else {
                    // Render dynamic live incident feed
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(timelineEvents) { event ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Time Box
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${event.minute}'",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Event Icon
                                Text(text = event.icon, fontSize = 20.sp)

                                Spacer(modifier = Modifier.width(10.dp))

                                // Event Description
                                Text(
                                    text = event.description,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class MatchEvent(
    val minute: Int,
    val icon: String,
    val description: String
)

@Composable
fun StatDisplay(
    title: String,
    homeVal: String,
    awayVal: String,
    ratio: Float
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = homeVal,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = awayVal,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        
        Spacer(modifier = Modifier.height(6.dp))

        // Left and Right dynamic bar comparison
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.LightGray.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(ratio.coerceAtLeast(0.01f))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight((1f - ratio).coerceAtLeast(0.01f))
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }
    }
}

data class RadioStation(
    val name: String,
    val country: String,
    val flag: String,
    val streamUrl: String
)

@Composable
fun PlayingVisualizer() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier
            .height(18.dp)
            .padding(horizontal = 4.dp)
    ) {
        val transition = rememberInfiniteTransition(label = "equalizer")
        val heights = listOf(0.3f, 0.8f, 0.5f, 0.9f, 0.4f, 0.7f, 0.6f)
        
        heights.forEachIndexed { index, baseVal ->
            val animHeight by transition.animateFloat(
                initialValue = 4f,
                targetValue = 18f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 350 + (index * 90), easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$index"
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(animHeight.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}
