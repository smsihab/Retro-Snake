package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameTheme

@Composable
fun NokiaPhoneFrame(
    theme: GameTheme,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Nokia 3310 iconic outer chassis
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, shape = RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        theme.phoneChassis.copy(alpha = 0.95f),
                        theme.phoneChassis,
                        theme.phoneChassis.copy(alpha = 0.85f)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.25f),
                        Color.Black.copy(alpha = 0.4f)
                    )
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Earpiece Speaker Grille
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF0F172A))
                    .border(0.5.dp, Color(0xFF475569), RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Nokia Brand Logo in Silver
            Text(
                text = "NOKIA",
                color = Color(0xFFE2E8F0),
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                fontFamily = com.example.ui.theme.RubikFontFamily,
                letterSpacing = 2.5.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Inner Silver Screen Bezel (iconic 3310 oval screen window)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, shape = RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF94A3B8),
                                Color(0xFF64748B),
                                Color(0xFF475569)
                            )
                        )
                    )
                    .border(2.dp, Color(0xFF334155), RoundedCornerShape(18.dp))
                    .padding(6.dp)
            ) {
                // LCD Screen Holder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                ) {
                    content()
                }
            }
        }
    }
}
