package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.random.Random
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.CoupleProfile
import com.example.ui.MainViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val profileState by viewModel.profile.collectAsStateWithLifecycle()
    val portoTime by viewModel.portoTime.collectAsStateWithLifecycle()
    val daysCount by viewModel.daysCount.collectAsStateWithLifecycle()

    val profile = profileState ?: CoupleProfile()

    var showEditDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        FloatingHeartsBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Section: Names & Interlocking Rings
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = profile.myName.uppercase(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                        color = Color.White
                    )

                    InterlockingRings(
                        modifier = Modifier
                            .size(54.dp, 30.dp)
                            .padding(horizontal = 10.dp)
                    )

                    Text(
                        text = profile.herName.uppercase(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                        color = Color.White
                    )
                }

                Text(
                    text = "meu bem❣️",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFFFFEBEE),
                    letterSpacing = (-0.5).sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Clock & Date Section: Frosted Card Design
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .shadow(2.dp, RoundedCornerShape(28.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(28.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFE4E6))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Porto Clock + Flag Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = portoTime,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = (-1).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "🇵🇹",
                            fontSize = 24.sp
                        )
                    }

                    Text(
                        text = "PORTO, PORTUGAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 2.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    HorizontalDivider(
                        color = Color(0xFFFFE4E6),
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    // First Meeting Date Highlight
                    Text(
                        text = "DESDE O NOSSO REENCONTRO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )

                    Text(
                        text = "${profile.firstMeetingDay} de ${getMonthNameInPortuguese(profile.firstMeetingMonth)}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Text(
                        text = "Ano: ${profile.firstMeetingYear}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Days Counter Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Coração",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Juntos há $daysCount dias! 💖",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Countdown to next meeting
                    val countdownDays = getCountdownDaysToSeptember24_2026()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Faltam ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$countdownDays dias ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "para o nosso encontro! ✈️❤️",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Actions Section: Spotify & Drive (2-column premium grid)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Spotify button card (Nossa Música)
                Card(
                    onClick = {
                        val spotifyUrl = "https://open.spotify.com/playlist/60JNgMiy6KEcUcnmHCDP7x?si=f50b37dff62444c6&pt=7816c5dd460abc300332adb770e42f58"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(spotifyUrl))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(96.dp)
                        .shadow(2.dp, RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1DB954) // Official Spotify Green
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SpotifyIcon(modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NOSSA MÚSICA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = Color.White
                        )
                    }
                }

                // Google Drive button card (Nosso Drive)
                Card(
                    onClick = {
                        val driveUrl = "https://drive.google.com/drive/folders/1-HMSW4noiL9s4juikvwbxBMBfJqBkU-u"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(driveUrl))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(96.dp)
                        .shadow(1.dp, RoundedCornerShape(20.dp))
                        .border(
                            androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFFFE4E6)),
                            RoundedCornerShape(20.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📂",
                            fontSize = 24.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NOSSO DRIVE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Configuration button at bottom
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { showEditDialog = true },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Color.White.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Editar Nomes & Datas ⚙️",
                        fontSize = 13.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Edit Profile Modal
    if (showEditDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { myName, herName, year, month, day ->
                viewModel.saveProfile(myName, herName, year, month, day)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun InterlockingRings(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = 10.dp.toPx()
        val strokeWidth = 3.dp.toPx()

        // Two interlocking circles representing gold rings
        val offsetAmount = 10.dp.toPx()
        val leftCenter = Offset(size.width / 2 - offsetAmount / 2, size.height / 2)
        val rightCenter = Offset(size.width / 2 + offsetAmount / 2, size.height / 2)

        // Draw Left Ring (Gold)
        drawCircle(
            color = Color(0xFFFFD700), // Pure Gold
            radius = radius,
            center = leftCenter,
            style = Stroke(width = strokeWidth)
        )

        // Draw Right Ring (Gold)
        drawCircle(
            color = Color(0xFFFFD700), // Pure Gold
            radius = radius,
            center = rightCenter,
            style = Stroke(width = strokeWidth)
        )

        // Draw sparkling highlight on the top of the left ring to signify interlocking infinity
        drawCircle(
            color = Color.White,
            radius = 3.dp.toPx(),
            center = Offset(leftCenter.x - radius / 1.5f, leftCenter.y - radius / 1.5f)
        )
    }
}

@Composable
fun SpotifyIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2

        // Draw green circle background
        drawCircle(
            color = Color.White,
            radius = radius
        )

        // Draw Spotify inner curves
        val strokeWidth = 2.dp.toPx()
        // Wave 1
        drawCircle(
            color = Color(0xFF1DB954),
            radius = radius * 0.7f,
            center = center,
            style = Stroke(width = strokeWidth)
        )
        // Wave 2
        drawCircle(
            color = Color(0xFF1DB954),
            radius = radius * 0.45f,
            center = center,
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
fun SmoothPhotoCarousel(
    images: List<Any>,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    var currentIndex by remember { mutableIntStateOf(0) }

    // Start auto slider loop if photos exist
    if (images.isNotEmpty()) {
        LaunchedEffect(images) {
            while (true) {
                delay(4000)
                currentIndex = (currentIndex + 1) % images.size
            }
        }
    }

    Card(
        modifier = modifier
            .height(280.dp)
            .shadow(4.dp, RoundedCornerShape(32.dp)),
        shape = RoundedCornerShape(32.dp),
        border = androidx.compose.foundation.BorderStroke(4.dp, Color.White),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)) // Light rose fallback color
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "A procurar as nossas fotos... 💖",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (images.isNotEmpty()) {
                AnimatedContent(
                    targetState = currentIndex,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(1200)) togetherWith fadeOut(animationSpec = tween(1200))
                    },
                    label = "CarouselSlide"
                ) { targetIndex ->
                    val url = images[targetIndex]
                    Box(modifier = Modifier.fillMaxSize()) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(url)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Foto nossa",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    // Manual cycle on click
                                    currentIndex = (currentIndex + 1) % images.size
                                },
                            error = {
                                // Fallback inline in case of Coil resource fetching issue
                                FallbackSlideContent(index = targetIndex)
                            }
                        )

                        // Top soft vignette overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                    )
                                )
                                .height(60.dp)
                        )
                    }
                }

                // Modern indicator dots overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    images.forEachIndexed { index, _ ->
                        val isActive = index == currentIndex
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isActive) Color.White else Color.White.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(3.dp)
                                )
                                .size(
                                    width = if (isActive) 24.dp else 6.dp,
                                    height = 6.dp
                                )
                        )
                    }
                }
            } else {
                // Elegant static placeholder presentation carousel that behaves like a slideshow
                var localIndex by remember { mutableIntStateOf(0) }
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(4000)
                        localIndex = (localIndex + 1) % 4
                    }
                }

                AnimatedContent(
                    targetState = localIndex,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(1000)) togetherWith fadeOut(animationSpec = tween(1000))
                    },
                    label = "PlaceholderSlide"
                ) { targetIndex ->
                    FallbackSlideContent(index = targetIndex)
                }

                // Placeholder indicator dots
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val isActive = index == localIndex
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isActive) Color.White else Color.White.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(3.dp)
                                )
                                .size(
                                    width = if (isActive) 24.dp else 6.dp,
                                    height = 6.dp
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FallbackSlideContent(index: Int) {
    val gradient = when (index % 4) {
        0 -> Brush.sweepGradient(listOf(Color(0xFFEF5350), Color(0xFFFF8A80), Color(0xFFEF5350)))
        1 -> Brush.radialGradient(listOf(Color(0xFFE91E63), Color(0xFF880E4F)))
        2 -> Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFC62828)))
        else -> Brush.horizontalGradient(listOf(Color(0xFFD32F2F), Color(0xFFFFCDD2)))
    }

    val loveMessage = when (index % 4) {
        0 -> "O amor é a força mais doce do universo! ❤️"
        1 -> "Contigo tudo é mais brilhante e feliz. ✨"
        2 -> "O teu abraço é o meu porto seguro. ⚓"
        else -> "Juntos, construímos um futuro de sonhos. ⚭"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Coração",
                tint = Color.White,
                modifier = Modifier
                    .size(60.dp)
                    .shadow(4.dp, RoundedCornerShape(30.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = loveMessage,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
fun EditProfileDialog(
    profile: CoupleProfile,
    onDismiss: () -> Unit,
    onSave: (myName: String, herName: String, year: Int, month: Int, day: Int) -> Unit
) {
    var myName by remember { mutableStateOf(profile.myName) }
    var herName by remember { mutableStateOf(profile.herName) }
    var yearStr by remember { mutableStateOf(profile.firstMeetingYear.toString()) }
    var monthStr by remember { mutableStateOf(profile.firstMeetingMonth.toString()) }
    var dayStr by remember { mutableStateOf(profile.firstMeetingDay.toString()) }

    var errorText by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Configurar Perfil de Amor ⚙️",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = myName,
                    onValueChange = { myName = it },
                    label = { Text("O Meu Nome") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = herName,
                    onValueChange = { herName = it },
                    label = { Text("O Nome Dela") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Data de Reencontro",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dayStr,
                        onValueChange = { dayStr = it },
                        label = { Text("Dia") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = monthStr,
                        onValueChange = { monthStr = it },
                        label = { Text("Mês") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.2f)
                    )

                    OutlinedTextField(
                        value = yearStr,
                        onValueChange = { yearStr = it },
                        label = { Text("Ano") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.5f)
                    )
                }

                if (errorText.isNotEmpty()) {
                    Text(
                        text = errorText,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                onClick = {
                    val y = yearStr.toIntOrNull() ?: 2025
                    val m = monthStr.toIntOrNull() ?: 11
                    val d = dayStr.toIntOrNull() ?: 12

                    if (myName.isBlank() || herName.isBlank()) {
                        errorText = "Por favor preencha ambos os nomes."
                    } else if (m < 1 || m > 12 || d < 1 || d > 31) {
                        errorText = "Por favor insira uma data válida."
                    } else {
                        onSave(myName, herName, y, m, d)
                    }
                }
            ) {
                Text("Gravar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

fun getCountdownDaysToSeptember24_2026(): Long {
    try {
        val target = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, 2026)
            set(java.util.Calendar.MONTH, java.util.Calendar.SEPTEMBER) // SEPTEMBER is 8 (0-indexed)
            set(java.util.Calendar.DAY_OF_MONTH, 24)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val today = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val diffInMillis = target.timeInMillis - today.timeInMillis
        val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)
        return if (diffInDays < 0) 0L else diffInDays
    } catch (e: Exception) {
        return 0L
    }
}

fun getMonthNameInPortuguese(month: Int): String {
    return when (month) {
        1 -> "Janeiro"
        2 -> "Fevereiro"
        3 -> "Março"
        4 -> "Abril"
        5 -> "Maio"
        6 -> "Junho"
        7 -> "Julho"
        8 -> "Agosto"
        9 -> "Setembro"
        10 -> "Outubro"
        11 -> "Novembro"
        12 -> "Dezembro"
        else -> "Setembro"
    }
}

@Composable
fun FloatingHeartsBackground(modifier: Modifier = Modifier) {
    // Beautiful romantic red gradient
    val romanticGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFD32F2F), // Vibrant Red
            Color(0xFF880E4F), // Deep wine / crimson red
            Color(0xFF5D001E)  // Rich deep dark velvet red
        )
    )

    // Infinite time millisecond counter for continuous, smooth animation
    val infiniteTransition = rememberInfiniteTransition(label = "hearts")
    val timeMillis by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100000f,
        animationSpec = infiniteRepeatable(
            animation = tween(100000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    // Define 15 random hearts
    val hearts = remember {
        List(15) { index ->
            HeartParticle(
                id = index,
                initialX = Random.nextFloat(),
                speedY = 0.04f + Random.nextFloat() * 0.08f,
                swayWidth = 12f + Random.nextFloat() * 25f,
                swaySpeed = 0.6f + Random.nextFloat() * 1.2f,
                size = 12f + Random.nextFloat() * 22f,
                initialYOffset = Random.nextFloat() * 1000f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(romanticGradient)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            if (width > 0 && height > 0) {
                hearts.forEach { heart ->
                    val elapsedSeconds = timeMillis / 1000f
                    
                    // Floating upwards progress calculation
                    val yProgress = (elapsedSeconds * (heart.speedY * 100f) + heart.initialYOffset) % (height + 150f)
                    val y = height - yProgress + 75f

                    // Side to side swaying calculation
                    val xSway = kotlin.math.sin(elapsedSeconds * heart.swaySpeed + heart.id) * heart.swayWidth
                    val x = (heart.initialX * width) + xSway

                    // Smooth fade out when reaching the top, fade in when rising from the bottom
                    val topFadeThreshold = height * 0.15f
                    val bottomFadeThreshold = height * 0.85f
                    val alpha = when {
                        y < topFadeThreshold -> (y / topFadeThreshold).coerceIn(0f, 1f)
                        y > bottomFadeThreshold -> ((height - y) / (height - bottomFadeThreshold)).coerceIn(0f, 1f)
                        else -> 1f
                    }

                    if (y in -100f..(height + 200f)) {
                        val sizePx = heart.size * density
                        
                        translate(left = x - sizePx / 2f, top = y - sizePx / 2f) {
                            drawHeart(sizePx, Color.White.copy(alpha = alpha * 0.3f))
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHeart(size: Float, color: Color) {
    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(size / 2f, size * 0.9f)
        cubicTo(
            size * 0.1f, size * 0.6f,
            size * 0.0f, size * 0.3f,
            size * 0.25f, size * 0.1f
        )
        cubicTo(
            size * 0.45f, size * 0.0f,
            size * 0.5f, size * 0.25f,
            size / 2f, size * 0.3f
        )
        cubicTo(
            size * 0.5f, size * 0.25f,
            size * 0.55f, size * 0.0f,
            size * 0.75f, size * 0.1f
        )
        cubicTo(
            size * 1.0f, size * 0.3f,
            size * 0.9f, size * 0.6f,
            size / 2f, size * 0.9f
        )
        close()
    }
    drawPath(path = path, color = color)
}

data class HeartParticle(
    val id: Int,
    val initialX: Float,
    val speedY: Float,
    val swayWidth: Float,
    val swaySpeed: Float,
    val size: Float,
    val initialYOffset: Float
)
