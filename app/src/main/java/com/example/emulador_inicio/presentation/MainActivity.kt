package com.example.emulador_inicio.presentation

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import com.example.emulador_inicio.R
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartwatchApp()
        }
    }
}

// ---------------------------------------------------------
// CONTENEDOR PRINCIPAL Y NAVEGACIÓN
// ---------------------------------------------------------
@Composable
fun SmartwatchApp() {
    // -1: Bloqueo, 0: Ajustes rápidos, 1: Carátula (Inicio), 2: Menú de Apps, 3: App Salud, 4: MultiInfo, 5: MiniJuego, 6: Calculadora, 7: Música
    var currentScreenIndex by remember { mutableIntStateOf(-1) }

    when (currentScreenIndex) {
        -1 -> LockScreen(onUnlock = { currentScreenIndex = 1 })
        0 -> QuickSettingsScreen(onNavigate = { currentScreenIndex = it })
        1 -> WatchFaceScreen(onNavigate = { currentScreenIndex = it })
        2 -> SquareSmartwatchHome(
            onNavigate = { currentScreenIndex = it },
            onOpenWorkingApp = { currentScreenIndex = 3 },
            onOpenGame = { currentScreenIndex = 5 },
            onOpenCalculator = { currentScreenIndex = 6 },
            onOpenMusic = { currentScreenIndex = 7 }
        )
        3 -> WorkingAppHealth(onNavigateBack = { currentScreenIndex = 2 })
        4 -> MultiInfoScreen(onNavigate = { currentScreenIndex = it })
        5 -> FitnessKidsWatchApp(onExit = { currentScreenIndex = 2 })
        6 -> CalculatorScreen(onExit = { currentScreenIndex = 2 })
        7 -> MusicPlayerScreen(onExit = { currentScreenIndex = 2 })
    }
}

// ---------------------------------------------------------
// 0. PANTALLA DE BLOQUEO
// ---------------------------------------------------------
@Composable
fun LockScreen(onUnlock: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.fondo_smartwatch),
                contentScale = ContentScale.Crop
            )
            .clickable { onUnlock() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.size(16.dp))
        Text(text = "Toca para desbloquear", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

// ---------------------------------------------------------
// 1. CARÁTULA DEL RELOJ (HORA REAL)
// ---------------------------------------------------------
@Composable
fun WatchFaceScreen(onNavigate: (Int) -> Unit) {
    var timeText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val calendar = Calendar.getInstance()
            timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)
            dateText = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(calendar.time).replaceFirstChar { it.uppercase() }
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.fondo_smartwatch),
                contentScale = ContentScale.Crop
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.height(16.dp)) {}

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(text = timeText, color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = dateText, color = Color.LightGray, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        NavigationDots(currentIndex = 1, onNavigate = onNavigate)
    }
}

// ---------------------------------------------------------
// VISTA: AJUSTES RÁPIDOS (USANDO ToggleChip)
// ---------------------------------------------------------
// ---------------------------------------------------------
// CLASE PARA AJUSTES RÁPIDOS
// ---------------------------------------------------------
class AjusteRapido(val icono: ImageVector, val nombre: String, val color: Color)

// ---------------------------------------------------------
// VISTA: AJUSTES RÁPIDOS
// ---------------------------------------------------------
@Composable
fun QuickSettingsScreen(onNavigate: (Int) -> Unit) {
    val listState = rememberLazyListState()

    // Lista usando la clase normal
    val settings = listOf(
        AjusteRapido(Icons.Filled.Wifi, "Wi-Fi", Color(0xFF4FC3F7)),
        AjusteRapido(Icons.Filled.Bluetooth, "BT", Color(0xFF5C6BC0)),
        AjusteRapido(Icons.Filled.BrightnessHigh, "Brillo", Color(0xFFFFD54F)),
        AjusteRapido(Icons.Filled.DoNotDisturbOn, "DND", Color(0xFFE57373)),
        AjusteRapido(Icons.Filled.TheaterComedy, "Cine", Color(0xFFBA68C8)),
        AjusteRapido(Icons.Filled.BatteryChargingFull, "Bat", Color(0xFF81C784))
    )

    // Estado para los ToggleChips
    var toggleStates by remember { mutableStateOf(List(settings.size) { it % 2 == 0 }) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.fondo_smartwatch),
                contentScale = ContentScale.Crop,
                alpha = 0.6f
            )
            .background(Color.Black.copy(alpha = 0.4f))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "Ajustes", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 24.dp)
        ) {
            items(settings.size) { index ->
                val setting = settings[index]

                Button(
                    onClick = {
                        val newList = toggleStates.toMutableList()
                        newList[index] = !toggleStates[index]
                        toggleStates = newList
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (toggleStates[index]) Color(0xFF4CAF50).copy(alpha = 0.3f) else Color.DarkGray.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Usamos las propiedades de la clase
                            Icon(imageVector = setting.icono, contentDescription = null, tint = setting.color, modifier = Modifier.size(18.dp))
                            Text(text = setting.nombre, color = Color.White, fontSize = 12.sp)
                        }
                        Text(text = if (toggleStates[index]) "ON" else "OFF", color = Color.White, fontSize = 10.sp)
                    }
                }
            }
        }

        NavigationDots(currentIndex = 0, onNavigate = onNavigate)
    }
}
// ---------------------------------------------------------
// VISTA: MULTI-INFO (USANDO Card)
// ---------------------------------------------------------
@Composable
fun MultiInfoScreen(onNavigate: (Int) -> Unit) {
    var currentInfoIndex by remember { mutableIntStateOf(0) } // 0: Clima, 1: Pasos, 2: Calorías

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                when (currentInfoIndex) {
                    0 -> Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF0277BD)))
                    1 -> Brush.verticalGradient(listOf(Color(0xFF66BB6A), Color(0xFF2E7D32)))
                    else -> Brush.verticalGradient(listOf(Color(0xFFFFA726), Color(0xFFE65100)))
                }
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = when (currentInfoIndex) {
                0 -> "Clima"
                1 -> "Pasos"
                else -> "Salud"
            },
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        // IMPLEMENTACIÓN DE Card
        Card(
            onClick = { currentInfoIndex = (currentInfoIndex + 1) % 3 },
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (currentInfoIndex) {
                    0 -> {
                        Icon(imageVector = Icons.Filled.WbSunny, contentDescription = null, tint = Color.Yellow, modifier = Modifier.size(40.dp))
                        Text(text = "28°C", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = "Soleado", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                    1 -> {
                        Icon(imageVector = Icons.Filled.DirectionsWalk, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        Text(text = "8,432", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = "Meta: 10k", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                    else -> {
                        Icon(imageVector = Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        Text(text = "450", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = "kcal", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                }
            }
        }

        NavigationDots(currentIndex = 4, onNavigate = onNavigate)
    }
}

// ---------------------------------------------------------
// 2. PANTALLA DE APPS (USANDO Chip)
// ---------------------------------------------------------
// ---------------------------------------------------------
// CLASE PARA APLICACIONES
// ---------------------------------------------------------
class InfoAplicacion(val icono: Int, val nombre: String)

// ---------------------------------------------------------
// 2. PANTALLA DE APPS (USANDO IMÁGENES DESDE DRAWABLE)
// ---------------------------------------------------------
@Composable
fun SquareSmartwatchHome(
    onNavigate: (Int) -> Unit,
    onOpenWorkingApp: () -> Unit,
    onOpenGame: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenMusic: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    // Lista usando la clase normal y R.drawable
    val apps = listOf(
        InfoAplicacion(R.drawable.salud, "Salud"),
        InfoAplicacion(R.drawable.juegp, "MiniJuego"),
        InfoAplicacion(R.drawable.calculadora, "Calculadora"),
        InfoAplicacion(R.drawable.ytmusic, "Música"),
        InfoAplicacion(R.drawable.insta, "Instagram"),
        InfoAplicacion(R.drawable.youtube, "YouTube"),
        InfoAplicacion(R.drawable.tiktok, "TikTok"),
        InfoAplicacion(R.drawable.spotify, "Spotify"),
        InfoAplicacion(R.drawable.strava, "Strava"),
        InfoAplicacion(R.drawable.gpay, "Google Pay"),
        InfoAplicacion(R.drawable.calendario, "Calendario"),
        InfoAplicacion(R.drawable.alarma, "Alarmas"),
        InfoAplicacion(R.drawable.temporizador, "Temporizador"),
        InfoAplicacion(R.drawable.cronometro, "Cronómetro"),
        InfoAplicacion(R.drawable.llamada, "Teléfono"),
        InfoAplicacion(R.drawable.mensajes, "Mensajes"),
        InfoAplicacion(R.drawable.ajustes, "Ajustes"),
        InfoAplicacion(R.drawable.mapas, "Mapas"),
        InfoAplicacion(R.drawable.ytmusic, "YouTube Music"),
        InfoAplicacion(R.drawable.contactos, "Contactos"),
        InfoAplicacion(R.drawable.clima, "Clima"),
        InfoAplicacion(R.drawable.linterna, "Linterna"),
        InfoAplicacion(R.drawable.asistente, "Asistente")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.fondo_smartwatch),
                contentScale = ContentScale.Crop,
                alpha = 0.5f
            )
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 30.dp)
        ) {
            items(apps.size) { index ->
                val app = apps[index]

                val scale by remember {
                    derivedStateOf {
                        val currentItemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                        if (currentItemInfo != null) {
                            val viewportCenter = listState.layoutInfo.viewportEndOffset / 2
                            val itemCenter = currentItemInfo.offset + (currentItemInfo.size / 2)
                            val distance = abs(viewportCenter - itemCenter).toFloat()
                            val maxDistance = viewportCenter.toFloat()
                            val fraction = 1f - (distance / maxDistance).coerceIn(0f, 1f)
                            0.8f + (fraction * 0.2f)
                        } else {
                            0.8f
                        }
                    }
                }

                Button(
                    onClick = {
                        // Usamos la propiedad "nombre" de la clase
                        if (app.nombre.contains("Salud")) {
                            onOpenWorkingApp()
                        } else if (app.nombre.contains("MiniJuego")) {
                            onOpenGame()
                        } else if (app.nombre.contains("Calculadora")) {
                            onOpenCalculator()
                        } else if (app.nombre == "Música") {
                            onOpenMusic()
                        } else {
                            try {
                                val intent = when (app.nombre) {
                                    "Teléfono" -> Intent(Intent.ACTION_DIAL)
                                    "Mensajes" -> Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_APP_MESSAGING) }
                                    "Ajustes"  -> Intent(android.provider.Settings.ACTION_SETTINGS)
                                    "Mapas"    -> Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0"))
                                    "Música"   -> Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_APP_MUSIC) }
                                    else       -> Intent(Intent.ACTION_MAIN)
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Abriendo aplicación nativa de ${app.nombre}...", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth().graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        alpha = scale
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.White.copy(alpha = 0.15f)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Componente Image para pintar el recurso
                            androidx.compose.foundation.Image(
                                painter = painterResource(id = app.icono),
                                contentDescription = app.nombre,
                                modifier = Modifier.size(20.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Text(text = app.nombre, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }

        NavigationDots(currentIndex = 2, onNavigate = onNavigate)
    }
}
// ---------------------------------------------------------
// 3. APP FUNCIONAL SIMULADA (USANDO Button)
// ---------------------------------------------------------
@Composable
fun WorkingAppHealth(onNavigateBack: () -> Unit) {
    var heartRate by remember { mutableIntStateOf(75) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(800)
            heartRate = (70..85).random()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF1E0000)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = Icons.Filled.Favorite, contentDescription = null, tint = Color.Red, modifier = Modifier.size(40.dp))
        Text(text = "$heartRate", color = Color.White, fontSize = 50.sp, fontWeight = FontWeight.Bold)
        Text(text = "LPM", color = Color.Gray, fontSize = 14.sp)

        // IMPLEMENTACIÓN DE Button
        Button(
            onClick = onNavigateBack,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.3f)),
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text(text = "Salir", color = Color.White)
        }
    }
}

// ---------------------------------------------------------
// 4. MINIJUEGO: FITNESS INFANTIL (CON MENÚ, HISTORIAL Y GRÁFICAS)
// ---------------------------------------------------------

// Data class para guardar progreso
// 4. MINIJUEGO: FITNESS INFANTIL SMARTWATCH
// ---------------------------------------------------------


// 4. MINIJUEGO: FITNESS INFANTIL SMARTWATCH (UI CIRCULAR CORREGIDA)
// ---------------------------------------------------------

// 4. MINIJUEGO: FITNESS INFANTIL SMARTWATCH (UI Y GRÁFICAS CORREGIDAS)
// ---------------------------------------------------------

data class RegistroDia(val dia: String, val pasos: Int)
data class NivelJuego(val id: Int, val meta: Int, val completado: Boolean, val bloqueado: Boolean)

@Composable
fun FitnessKidsWatchApp(onExit: () -> Unit) {
    var screenState by remember { mutableStateOf("MENU") }
    var peso by remember { mutableStateOf("25") }
    var estatura by remember { mutableStateOf("120") }
    var mascotaSeleccionada by remember { mutableStateOf("🐶") }
    var nivelActual by remember { mutableIntStateOf(1) }

    // Lista de niveles ampliada
    var niveles by remember { mutableStateOf(listOf(
        NivelJuego(id = 1, meta = 50, completado = false, bloqueado = false),
        NivelJuego(id = 2, meta = 100, completado = false, bloqueado = true),
        NivelJuego(id = 3, meta = 150, completado = false, bloqueado = true),
        NivelJuego(id = 4, meta = 200, completado = false, bloqueado = true),
        NivelJuego(id = 5, meta = 300, completado = false, bloqueado = true),
        NivelJuego(id = 6, meta = 500, completado = false, bloqueado = true)
    )) }

    // El historial toma estos datos iniciales, pero se actualiza al terminar niveles
    var historialPasos by remember { mutableStateOf(listOf(
        RegistroDia("Lun", 80), RegistroDia("Mar", 120),
        RegistroDia("Mie", 95), RegistroDia("Jue", 150)
    )) }

    when (screenState) {
        "MENU" -> GameMainMenu(
            onNavigate = { screenState = it },
            onExit = onExit
        )
        "IMC" -> ConfigIMCScreen(
            peso = peso, estatura = estatura,
            onPesoChange = { peso = it },
            onEstaturaChange = { estatura = it },
            onNext = { screenState = "MENU" },
            onExit = { screenState = "MENU" }
        )
        "MASCOTAS" -> MascotSelectorScreen(onSelected = {
            mascotaSeleccionada = it
            screenState = "MENU"
        }, onBack = { screenState = "MENU" })
        "NIVELES" -> LevelSelectorScreen(
            niveles = niveles,
            onLevelSelect = { idSeleccionado ->
                nivelActual = idSeleccionado
                screenState = "JUEGO"
            },
            onBack = { screenState = "MENU" }
        )
        "JUEGO" -> {
            val metaDelNivel = niveles.find { it.id == nivelActual }?.meta ?: 50
            ActiveFitnessGame(
                mascota = mascotaSeleccionada,
                meta = metaDelNivel,
                nivelId = nivelActual,
                onExit = { screenState = "MENU" },
                onFinish = { total ->
                    historialPasos = historialPasos + RegistroDia("Hoy", total)
                    niveles = niveles.map {
                        if (it.id == nivelActual) it.copy(completado = true)
                        else if (it.id == nivelActual + 1) it.copy(bloqueado = false)
                        else it
                    }
                    screenState = "MENU"
                }
            )
        }
        "LOGS" -> StepLogScreen(historialPasos, onBack = { screenState = "MENU" })
        "GRAFICAS" -> WeeklySummaryScreen(historialPasos, onBack = { screenState = "MENU" })
    }
}

@Composable
fun GameMainMenu(onNavigate: (String) -> Unit, onExit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF001220)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 40.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item { Text("FITNESS KIDS", color = Color.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(bottom = 8.dp)) }
            item { MainMenuBtn("🏆 JUGAR", Color(0xFF4CAF50)) { onNavigate("NIVELES") } }
            item { MainMenuBtn("🐾 MASCOTA", Color(0xFFFF9800)) { onNavigate("MASCOTAS") } }
            item { MainMenuBtn("📏 IMC", Color(0xFF2196F3)) { onNavigate("IMC") } }
            item { MainMenuBtn("📊 AVANCES", Color(0xFFFFC107)) { onNavigate("GRAFICAS") } }
            item { MainMenuBtn("📜 LOGS", Color(0xFF607D8B)) { onNavigate("LOGS") } }
            item { MainMenuBtn("🚪 SALIR", Color(0xFFEA4335)) { onExit() } }
        }
    }
}

@Composable
fun MainMenuBtn(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(50.dp),
        modifier = Modifier.fillMaxWidth().height(36.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LevelSelectorScreen(niveles: List<NivelJuego>, onLevelSelect: (Int) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 32.dp, horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    DiscreteBackButton(onBack)
                    Text("NIVELES", color = Color.Magenta, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.size(24.dp))
                }
            }
            items(niveles.size) { i ->
                val nivel = niveles[i]
                val colorFondo = if (nivel.bloqueado) Color.DarkGray else if (nivel.completado) Color(0xFF388E3C) else Color(0xFF1976D2)
                val icono = if (nivel.bloqueado) "🔒" else if (nivel.completado) "⭐" else "▶️"

                Button(
                    onClick = { if (!nivel.bloqueado) onLevelSelect(nivel.id) },
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorFondo),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("$icono Nivel ${nivel.id} (${nivel.meta} p)", fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ActiveFitnessGame(mascota: String, meta: Int, nivelId: Int, onExit: () -> Unit, onFinish: (Int) -> Unit) {
    var pasosActuales by remember { mutableIntStateOf(0) }
    var lastMovementTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var playerJumpY by remember { mutableFloatStateOf(0f) }
    var gameOver by remember { mutableStateOf(false) }

    LaunchedEffect(playerJumpY) {
        if (playerJumpY > 0) {
            delay(250)
            playerJumpY = 0f
        }
    }

    LaunchedEffect(Unit) {
        while (!gameOver) {
            delay(1000)
            if (System.currentTimeMillis() - lastMovementTime > 8000) gameOver = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (gameOver) Color(0xFF330000) else Color(0xFF000D1A))
            .clickable {
                if (!gameOver) {
                    pasosActuales++
                    playerJumpY = 20f
                    lastMovementTime = System.currentTimeMillis()
                    if (pasosActuales >= meta) onFinish(pasosActuales)
                }
            }
            .padding(vertical = 32.dp, horizontal = 24.dp), // Padding ampliado para evitar recortes
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            DiscreteBackButton(onExit)
            Text("NVL $nivelId", color = Color.LightGray, fontSize = 9.sp)
            Text("$pasosActuales / $meta", color = Color.Yellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        if (gameOver) {
            Text("¡TE DETUVISTE!", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Button(onClick = onExit, shape = RoundedCornerShape(50.dp), modifier = Modifier.height(30.dp)) {
                Text("Volver", fontSize = 10.sp)
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.Center) {
                val progress = if (meta > 0) (pasosActuales.toFloat() / meta).coerceIn(0f, 1f) else 0f
                Row(modifier = Modifier.fillMaxWidth().offset(y = (-playerJumpY).dp), horizontalArrangement = Arrangement.Start) {
                    Row(modifier = Modifier.fillMaxWidth(progress), horizontalArrangement = Arrangement.End) {
                        Text(mascota, fontSize = 36.sp)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color.Cyan)) {}
            }
            Text("TOCA PARA SALTAR", color = Color.Gray, fontSize = 9.sp)
        }
    }
}

@Composable
fun ConfigIMCScreen(peso: String, estatura: String, onPesoChange: (String) -> Unit, onEstaturaChange: (String) -> Unit, onNext: () -> Unit, onExit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF001A33)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("DATOS FÍSICOS", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { onPesoChange(((peso.toIntOrNull() ?: 20) - 1).coerceAtLeast(10).toString()) }, modifier = Modifier.size(28.dp), contentPadding = PaddingValues(0.dp)) { Text("-") }
            Text("${peso}kg", color = Color.White, fontSize = 12.sp)
            Button(onClick = { onPesoChange(((peso.toIntOrNull() ?: 20) + 1).toString()) }, modifier = Modifier.size(28.dp), contentPadding = PaddingValues(0.dp)) { Text("+") }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { onEstaturaChange(((estatura.toIntOrNull() ?: 100) - 1).coerceAtLeast(50).toString()) }, modifier = Modifier.size(28.dp), contentPadding = PaddingValues(0.dp)) { Text("-") }
            Text("${estatura}cm", color = Color.White, fontSize = 12.sp)
            Button(onClick = { onEstaturaChange(((estatura.toIntOrNull() ?: 100) + 1).toString()) }, modifier = Modifier.size(28.dp), contentPadding = PaddingValues(0.dp)) { Text("+") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            DiscreteBackButton(onExit)
            Button(onClick = onNext, modifier = Modifier.height(30.dp), shape = RoundedCornerShape(50.dp)) { Text("OK", fontSize = 10.sp) }
        }
    }
}

@Composable
fun MascotSelectorScreen(onSelected: (String) -> Unit, onBack: () -> Unit) {
    val mascotas = listOf("🐶", "🐱", "🦁", "🦊", "🐼", "🐵")
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF00331A))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    DiscreteBackButton(onBack)
                    Text("MASCOTA", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.size(24.dp))
                }
            }
            items(mascotas.chunked(2).size) { i ->
                val rowItems = mascotas.chunked(2)[i]
                // Centrado dinámico para las filas
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    rowItems.forEach { m ->
                        Button(
                            onClick = { onSelected(m) },
                            modifier = Modifier.size(46.dp).padding(4.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
                        ) { Text(m, fontSize = 20.sp) }
                    }
                }
            }
        }
    }
}

@Composable
fun StepLogScreen(logs: List<RegistroDia>, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    DiscreteBackButton(onBack)
                    Text("HISTORIAL", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.size(24.dp))
                }
            }
            items(logs.size) { i ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(logs[i].dia, color = Color.LightGray, fontSize = 11.sp)
                    Text("${logs[i].pasos} pts", color = Color.Green, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun WeeklySummaryScreen(logs: List<RegistroDia>, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF1A1A1A)).padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            DiscreteBackButton(onBack)
            Text("GRÁFICA", color = Color.Yellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.size(24.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(90.dp).padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            // Tomamos los últimos 5 para que no se aprieten en la pantalla circular
            logs.takeLast(5).forEach { log ->
                val maxPasos = logs.maxOfOrNull { it.pasos }?.coerceAtLeast(1) ?: 1
                val barHeight = (log.pasos.toFloat() / maxPasos.toFloat()).coerceIn(0.1f, 1f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    // Muestra el número real arriba de la barra
                    Text(log.pasos.toString(), color = Color.White, fontSize = 8.sp)

                    Row(
                        modifier = Modifier
                            .width(20.dp)
                            .fillMaxHeight(barHeight)
                            .padding(vertical = 2.dp)
                            .background(Color.Cyan, RoundedCornerShape(4.dp))
                    ) {}

                    // Muestra el texto del día en lugar de solo la inicial
                    Text(log.dia.take(3), color = Color.LightGray, fontSize = 8.sp)
                }
            }
        }
    }
}

// Botón discreto sin forma circular de fondo
@Composable
fun DiscreteBackButton(onClick: () -> Unit) {
    Text(
        text = "⬅",
        fontSize = 14.sp,
        color = Color.LightGray,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp) // Área táctil
    )
}

// ---------------------------------------------------------
// 5. CALCULADORA (CUADRÍCULA PERFECTA Y ZONA SEGURA)
// ---------------------------------------------------------
@Composable
fun CalculatorScreen(onExit: () -> Unit) {

    var display by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var operator by remember { mutableStateOf<String?>(null) }
    var shouldReset by remember { mutableStateOf(false) }

    val neonGreen = Color(0xFF00FF00)
    val brightRed = Color(0xFFFF3333)
    val darkGrey = Color(0xFF333333)
    val subtleGrey = Color(0xFF1E1E1E)

    fun onNumber(n: String) {
        if (display == "0" || shouldReset) {
            display = n
            shouldReset = false
        } else {
            display += n
        }
    }

    fun onOperator(op: String) {
        operand1 = display.toDoubleOrNull()
        operator = op
        shouldReset = true
    }

    fun onEquals() {
        val op1 = operand1
        val op = operator
        val op2 = display.toDoubleOrNull()

        if (op1 != null && op != null && op2 != null) {
            val result = when (op) {
                "+" -> op1 + op2
                "-" -> op1 - op2
                "×" -> op1 * op2
                "÷" -> if (op2 != 0.0) op1 / op2 else Double.NaN
                else -> 0.0
            }
            display = if (result % 1 == 0.0) result.toInt().toString() else result.toString()
            operand1 = null
            operator = null
            shouldReset = true
        }
    }

    fun onClear() {
        display = "0"
        operand1 = null
        operator = null
        shouldReset = false
    }

    fun onFraction() {
        val num = display.toDoubleOrNull()
        if (num != null) {
            val result = num / 2.0
            display = if (result % 1 == 0.0) result.toInt().toString() else result.toString()
            shouldReset = true
        }
    }

    // Matriz con espacios vacíos para mantener las 4 columnas intactas
    val rows = listOf(
        listOf("C", "1/2", "÷", "×"),
        listOf("7", "8", "9", "-"),
        listOf("4", "5", "6", "+"),
        listOf("1", "2", "3", "="),
        listOf("", "0", ".", "")
    )

    // Contenedor principal que ocupa todo pero centra su contenido
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // ZONA SEGURA: Un contenedor de ancho fijo (155.dp) que asegura
        // que nada toque los bordes circulares del smartwatch.
        Column(
            modifier = Modifier.width(155.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "SALIR",
                color = Color.Gray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onExit() }
                    .padding(bottom = 6.dp)
            )

            // Pantalla de la calculadora alineada a la derecha de la Zona Segura
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = display,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
                Text(
                    text = "|",
                    color = neonGreen,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Text(
                    text = "⌫",
                    color = neonGreen,
                    fontSize = 20.sp,
                    modifier = Modifier.clickable {
                        display = if (display.length > 1) display.dropLast(1) else "0"
                    }
                )
            }

            // Cuadrícula alineada perfectamente
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row.forEach { btn ->
                            // Cada "celda" de la cuadrícula tiene el mismo peso (weight(1f))
                            // Esto alinea las columnas verticalmente sin fallos.
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                if (btn.isNotEmpty()) {
                                    val isOperator = btn in listOf("÷", "×", "-", "+")
                                    val isEquals = btn == "="
                                    val isC = btn == "C"
                                    val isFraction = btn == "1/2"

                                    val bgColor = when {
                                        isC -> brightRed
                                        isFraction -> darkGrey
                                        isEquals -> neonGreen
                                        isOperator -> Color.Transparent
                                        else -> subtleGrey
                                    }

                                    val textColor = when {
                                        isOperator || isFraction -> neonGreen
                                        isEquals -> Color.Black
                                        else -> Color.White
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(32.dp) // Tamaño exacto para no desbordar
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(bgColor)
                                            .clickable {
                                                when {
                                                    btn == "C" -> onClear()
                                                    btn == "=" -> onEquals()
                                                    btn == "1/2" -> onFraction()
                                                    btn in listOf("÷", "×", "-", "+") -> onOperator(btn)
                                                    else -> onNumber(btn)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = btn,
                                            color = textColor,
                                            fontSize = if (isFraction) 14.sp else 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ---------------------------------------------------------
// 6. REPRODUCTOR DE MÚSICA (REAL AUDIO)
// ---------------------------------------------------------
class Cancion(val titulo: String, val artista: String, val resid: Int)

@Composable
fun MusicPlayerScreen(onExit: () -> Unit) {
    val context = LocalContext.current
    
    // Lista de canciones según la referencia visual
    val listaCanciones = listOf(
        Cancion("Espresso", "Sabrina Carpenter", R.raw.cancion2),
        Cancion("GOSSIP", "Maneskin", R.raw.cancion3),
        Cancion("BLA BLA BLA", "Maneskin", R.raw.cancion1)
    )
    
    var indexActual by remember { mutableIntStateOf(0) }
    var estaReproduciendo by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var currentTime by remember { mutableStateOf("") }
    
    // Estado de navegación interna (0: Player, 1: Biblioteca)
    var subScreenIndex by remember { mutableIntStateOf(0) }

    // Actualizar reloj en la cabecera
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Calendar.getInstance().time)
            delay(1000)
        }
    }

    // Función para cambiar de canción
    fun reproducirCancion(index: Int) {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        
        try {
            val mp = MediaPlayer.create(context, listaCanciones[index].resid)
            if (mp != null) {
                mediaPlayer = mp
                mp.isLooping = true
                if (estaReproduciendo) mp.start()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: Audio no encontrado", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        reproducirCancion(indexActual)
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    if (subScreenIndex == 0) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF1A001A), Color.Black)))
                .padding(top = 16.dp, bottom = 8.dp, start = 12.dp, end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Reloj Superior (Cabecera)
            Text(
                text = currentTime,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onExit() } // Toca la hora para salir
            )

            // 2. Título y Artista
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = listaCanciones[indexActual].titulo,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = listaCanciones[indexActual].artista,
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }

            // 3. Controles Centrales
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón Atrás
                Text(
                    text = "⏮",
                    color = Color.White,
                    fontSize = 24.sp,
                    modifier = Modifier.clickable {
                        indexActual = if (indexActual > 0) indexActual - 1 else listaCanciones.size - 1
                        reproducirCancion(indexActual)
                    }
                )

                // Play/Pause con Círculo Magenta
                Column(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .size(68.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color(0xFFBC13FE).copy(alpha = 0.4f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Column(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color(0xFFBC13FE).copy(alpha = 0.8f))
                            .padding(2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color.Black)
                                .clickable { 
                                    estaReproduciendo = !estaReproduciendo
                                    if (estaReproduciendo) mediaPlayer?.start() else mediaPlayer?.pause()
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (estaReproduciendo) "⏸" else "▶",
                                color = Color.White,
                                fontSize = 22.sp
                            )
                        }
                    }
                }

                // Botón Siguiente
                Text(
                    text = "⏭",
                    color = Color.White,
                    fontSize = 24.sp,
                    modifier = Modifier.clickable {
                        indexActual = (indexActual + 1) % listaCanciones.size
                        reproducirCancion(indexActual)
                    }
                )
            }

            // 4. Botones Corazón y Volumen
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "❤️", fontSize = 18.sp, modifier = Modifier.clickable { })
                Text(text = "🔊", fontSize = 18.sp, modifier = Modifier.clickable { })
            }

            // 5. Indicadores de Paginación
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "●", 
                    color = Color.White, 
                    fontSize = 7.sp,
                    modifier = Modifier.clickable { subScreenIndex = 0 }
                )
                Text(
                    text = "○", 
                    color = Color.Gray, 
                    fontSize = 7.sp,
                    modifier = Modifier.clickable { subScreenIndex = 1 }
                )
            }
        }
    } else {
        MusicLibraryScreen(
            listaCanciones = listaCanciones,
            currentTime = currentTime,
            onSongSelect = { index ->
                indexActual = index
                reproducirCancion(index)
                subScreenIndex = 0
            },
            onNavigateBack = { subScreenIndex = 0 }
        )
    }
}

// ---------------------------------------------------------
// VISTA: BIBLIOTECA DE MÚSICA
// ---------------------------------------------------------
@Composable
fun MusicLibraryScreen(
    listaCanciones: List<Cancion>,
    currentTime: String,
    onSongSelect: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A001A), Color.Black)))
            .padding(top = 16.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Cabecera con reloj
        Text(
            text = currentTime,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onNavigateBack() }
        )

        Text(
            text = "Biblioteca", 
            color = Color.White, 
            fontSize = 14.sp, 
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        // Lista de canciones/álbumes
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(listaCanciones.size) { index ->
                val cancion = listaCanciones[index]
                
                Button(
                    onClick = { onSongSelect(index) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFFBC13FE).copy(alpha = 0.2f)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = "🎵", fontSize = 12.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = cancion.titulo, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(text = cancion.artista, color = Color.LightGray, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
            
            // Item extra para "Álbumes" o "Favoritos"
            item {
                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.Gray.copy(alpha = 0.2f)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = "💿", fontSize = 12.sp)
                        }
                        Text(text = "Álbumes", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Indicadores de Paginación
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "○", 
                color = Color.Gray, 
                fontSize = 7.sp,
                modifier = Modifier.clickable { onNavigateBack() }
            )
            Text(
                text = "●", 
                color = Color.White, 
                fontSize = 7.sp,
                modifier = Modifier.clickable { }
            )
        }
    }
}


// ---------------------------------------------------------
// COMPONENTES REUTILIZABLES
// ---------------------------------------------------------
@Composable
fun NavigationDots(currentIndex: Int, onNavigate: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val screens = listOf(0, 1, 2, 4)
        screens.forEach { index ->
            Text(
                text = if (currentIndex == index) "●" else "○",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onNavigate(index) }
            )
        }
    }
}

@WearPreviewDevices
@Composable
fun SmartwatchAppPreview() {
    SmartwatchApp()
}