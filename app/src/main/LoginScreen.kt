package id.kasirpribadi.kasir.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.kasirpribadi.kasir.core.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(app: AppState) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var server by remember { mutableStateOf(app.serverURL) }
    var showServer by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var loginSuccess by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val checkProgress = remember { Animatable(0f) }
    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            checkProgress.snapTo(0f)
            checkProgress.animateTo(1f, animationSpec = tween(600, easing = FastOutSlowInEasing))
        }
    }

    fun submit() {
        val u = username.trim()
        if (u.isEmpty() || password.isEmpty()) {
            errorText = "Isi username dan password."
            app.playTone(false)
            return
        }
        loading = true
        errorText = null
        scope.launch {
            try {
                // Verify credentials first; animate success checkmark before switching screen
                app.applyServer(server)
                val r: LoginResponse = app.api.send("POST", "/login", LoginBody(u, password))
                if ((r.v ?: 0) < 3) throw ApiException("Server masih versi lama.")
                loginSuccess = true
                app.playTone(true)
                delay(950L)
                app.login(u, password, server)
            } catch (e: Exception) {
                loginSuccess = false
                errorText = e.message ?: "Gagal masuk."
                app.playTone(false)
            }
            loading = false
        }
    }

    val cardBorder by animateColorAsState(
        if (loginSuccess) Color(0xFF00FF88) else Color.White.copy(alpha = 0.22f),
        animationSpec = tween(400),
        label = "loginBorder"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF2F4A46), Color(0xFF1A2D2A), Color(0xFF0E1816)),
                    center = Offset(260f, 260f),
                    radius = 1400f
                )
            )
    ) {
        Box(modifier = Modifier.size(260.dp).offset(x = (-70).dp, y = (-30).dp).clip(CircleShape).background(ThemeColors.Pine.copy(alpha = 0.65f)).blur(70.dp))
        Box(modifier = Modifier.size(220.dp).align(Alignment.BottomEnd).offset(x = 60.dp, y = 40.dp).clip(CircleShape).background(ThemeColors.Brass.copy(alpha = 0.28f)).blur(70.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val shape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .shadow(if (loginSuccess) 24.dp else 14.dp, shape, spotColor = if (loginSuccess) Color(0xFF00FF88) else Color.Black)
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(if (loginSuccess) 2.dp else 1.dp, cardBorder, shape)
                    .padding(24.dp)
            ) {
                if (loginSuccess) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .shadow(20.dp, CircleShape, spotColor = Color(0xFF10B981))
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF10B981)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(44.dp)) {
                                val fullPath = Path().apply {
                                    moveTo(size.width * 0.24f, size.height * 0.52f)
                                    lineTo(size.width * 0.43f, size.height * 0.70f)
                                    lineTo(size.width * 0.78f, size.height * 0.30f)
                                }
                                val measure = PathMeasure()
                                measure.setPath(fullPath, false)
                                val seg = Path()
                                measure.getSegment(0f, measure.length * checkProgress.value, seg, true)
                                drawPath(
                                    path = seg,
                                    color = Color.White,
                                    style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                        Text("Login Berhasil", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Membuka ruang kerja Anda...", fontSize = 13.sp, color = Color.White.copy(alpha = 0.75f))
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ThemeColors.BrandBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Selamat datang", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Masuk dengan akun Anda untuk melanjutkan.", fontSize = 13.sp, color = Color.White.copy(alpha = 0.75f))
                    Spacer(Modifier.height(18.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username", color = Color.White.copy(alpha = 0.75f)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = ThemeColors.Brass,
                            focusedContainerColor = Color.Black.copy(alpha = 0.25f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.25f),
                            focusedBorderColor = ThemeColors.Brass,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password", color = Color.White.copy(alpha = 0.75f)) },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Lihat password",
                                    tint = Color.White.copy(alpha = 0.75f)
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { submit() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = ThemeColors.Brass,
                            focusedContainerColor = Color.Black.copy(alpha = 0.25f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.25f),
                            focusedBorderColor = ThemeColors.Brass,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(visible = errorText != null) {
                        errorText?.let { err ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x33E11D48))
                                    .border(1.dp, Color(0x66FB7185), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Text(err, color = Color(0xFFFECDD3), fontSize = 13.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    PrimaryButton(
                        text = if (loading) "Masuk..." else "Masuk ke aplikasi",
                        loading = loading,
                        onClick = { submit() }
                    )

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showServer = !showServer }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Dns, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Alamat server", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
                        Icon(if (showServer) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                    }
                    AnimatedVisibility(visible = showServer) {
                        OutlinedTextField(
                            value = server,
                            onValueChange = { server = it },
                            placeholder = { Text("https://alamat-server-anda", color = Color.White.copy(alpha = 0.5f)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color.Black.copy(alpha = 0.25f),
                                unfocusedContainerColor = Color.Black.copy(alpha = 0.25f),
                                focusedBorderColor = ThemeColors.Brass,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.18f)
                            ),
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Sesi login berakhir otomatis setelah 12 jam.", fontSize = 12.sp, color = Color.White.copy(alpha = 0.65f))
        }
    }
}
