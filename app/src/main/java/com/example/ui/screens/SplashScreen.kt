package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumCyan
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    developerName: String,
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.8f) }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.app_icon_football_1798459385772)
    } else null

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        progress.animateTo(1f, animationSpec = tween(1500, easing = FastOutSlowInEasing))
        delay(220)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF10284A), StadiumVoid)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle glow behind emblem
        Box(
            modifier = Modifier
                .size(280.dp)
                .alpha(0.35f)
                .background(
                    Brush.radialGradient(listOf(GoldPrimary.copy(0.55f), Color.Transparent))
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            AsyncImage(
                model = R.drawable.app_icon_football_1798459385772,
                contentDescription = stringResource(R.string.cd_app_emblem),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(104.dp)
                    .scale(scaleAnim.value)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, GoldPrimary.copy(0.85f), RoundedCornerShape(24.dp))
            )

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "LEGENDA SEPAK BOLA",
                    fontFamily = TekoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    color = TextPrimary,
                    letterSpacing = 1.8.sp
                )
                Surface(shape = RoundedCornerShape(6.dp), color = GoldPrimary, modifier = Modifier.padding(bottom = 10.dp)) {
                    Text(
                        "2027",
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = StadiumVoid,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
            }

            Text(
                "EDISI KOMERSIAL OFFLINE • 11 VS 11",
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = PitchEmerald,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(8.dp))

            // Smooth Loading Bar
            Box(
                modifier = Modifier
                    .width(240.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress.value)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Brush.horizontalGradient(listOf(StadiumCyan, PitchEmerald, GoldBright)))
                )
            }

            Text(
                text = "© 2027 $developerName • Hak Cipta Dilindungi",
                color = TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
