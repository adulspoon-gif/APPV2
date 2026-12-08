package id.kasirpribadi.kasir.core

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object ThemeColors {
    var isDark by mutableStateOf(false)

    val Brass = Color(0xFFE3B55C)
    val Pine = Color(0xFF2F4A46)
    val PineDark = Color(0xFF223835)

    val Bg0: Color get() = if (isDark) Color(0xFF131C1A) else Color(0xFFEEF2F1)
    val Bg1: Color get() = if (isDark) Color(0xFF162220) else Color(0xFFE7EEEC)
    val Bg2: Color get() = Pine
    val Card: Color get() = if (isDark) Color(0xFF1B2826) else Color(0xFFFFFFFF)
    val Title: Color get() = if (isDark) Color(0xFFEEF3F2) else Color(0xFF1F2D2A)
    val Text: Color get() = if (isDark) Color(0xFFEEF3F2) else Color(0xFF1F2D2A)
    val Muted: Color get() = if (isDark) Color(0xFF93A8A3) else Color(0xFF6F807C)
    val Line: Color get() = if (isDark) Color(0xFF2A3D39) else Color(0xFFDDE5E3)

    val Blue: Color get() = Brass
    val Blue2: Color get() = Pine
    val Blue3: Color get() = if (isDark) Brass else Pine
    val Indigo = Color(0xFF3E6B64)
    val Cyan = Color(0xFF2F7D73)
    val Green = Color(0xFF10B981)
    val Red = Color(0xFFE11D48)
    val Amber = Color(0xFFD97706)
    val Violet = Color(0xFF6366F1)

    val BrandBrush: Brush get() = Brush.linearGradient(listOf(Brass, Pine))
    val PrimaryBrush: Brush get() = Brush.horizontalGradient(listOf(Brass, Color(0xFFD4A043)))
    val BarBrush: Brush get() = Brush.verticalGradient(listOf(Brass, Pine))
}

@Composable
fun KasirTheme(content: @Composable () -> Unit) {
    val scheme = if (ThemeColors.isDark) {
        darkColorScheme(
            primary = ThemeColors.Brass,
            onPrimary = Color(0xFF1F2D2A),
            background = Color(0xFF131C1A),
            onBackground = Color(0xFFEEF3F2),
            surface = Color(0xFF1B2826),
            onSurface = Color(0xFFEEF3F2),
            error = ThemeColors.Red
        )
    } else {
        lightColorScheme(
            primary = ThemeColors.Pine,
            onPrimary = Color.White,
            background = Color(0xFFEEF2F1),
            onBackground = Color(0xFF1F2D2A),
            surface = Color.White,
            onSurface = Color(0xFF1F2D2A),
            error = ThemeColors.Red
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    val bg by animateColorAsState(ThemeColors.Bg0, animationSpec = tween(350), label = "appBg")
    Box(modifier = Modifier.fillMaxSize().background(bg)) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    radius: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val cardBg by animateColorAsState(ThemeColors.Card, animationSpec = tween(300), label = "cardBg")
    val borderCol by animateColorAsState(ThemeColors.Line, animationSpec = tween(300), label = "cardBorder")
    Column(
        modifier = modifier
            .shadow(if (ThemeColors.isDark) 8.dp else 4.dp, shape, ambientColor = Color.Black.copy(alpha = 0.14f))
            .clip(shape)
            .background(cardBg)
            .border(1.dp, borderCol, shape)
            .padding(padding),
        content = content
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val shape = CircleShape
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent),
        contentPadding = PaddingValues(),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(if (enabled) ThemeColors.PrimaryBrush else Brush.horizontalGradient(listOf(ThemeColors.Muted, ThemeColors.Muted)))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color(0xFF1F2D2A), strokeWidth = 2.dp)
            Text(text, color = Color(0xFF1F2D2A), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun SoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = ThemeColors.Text,
    icon: ImageVector? = null
) {
    val shape = CircleShape
    Surface(
        onClick = onClick,
        shape = shape,
        color = ThemeColors.Bg0,
        border = BorderStroke(1.dp, ThemeColors.Line),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, color = tint, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
fun PillBadge(text: String, tint: Color = ThemeColors.Blue3) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.16f))
            .border(1.dp, tint.copy(alpha = 0.30f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(text, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ThemeColors.Title)
        if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 12.sp, color = ThemeColors.Muted)
    }
}

@Composable
fun EmptyState(icon: ImageVector, text: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ThemeColors.Muted.copy(alpha = 0.8f), modifier = Modifier.size(32.dp))
        Text(text, fontSize = 13.sp, color = ThemeColors.Muted, textAlign = TextAlign.Center)
    }
}

@Composable
fun DarkField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!label.isNullOrBlank()) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ThemeColors.Muted, letterSpacing = 0.5.sp)
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = ThemeColors.Muted.copy(alpha = 0.7f), fontSize = 14.sp) },
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ThemeColors.Text,
                unfocusedTextColor = ThemeColors.Text,
                cursorColor = ThemeColors.Blue3,
                focusedContainerColor = ThemeColors.Bg0,
                unfocusedContainerColor = ThemeColors.Bg0,
                focusedBorderColor = ThemeColors.Brass,
                unfocusedBorderColor = ThemeColors.Line
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
