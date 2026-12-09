package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.ArcanaCardCanvas
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P3OnAccent
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.SeverDangerRed

@Composable
fun AuthScreen(
  onAuthSuccess: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(Color(0xFF004B78), Color(0xFF001F3B), Color(0xFF000C17))
        )
      )
      .systemBarsPadding()
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 440.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(Color(0xD9001830))
        .border(2.dp, P3Accent, RoundedCornerShape(6.dp))
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      ArcanaCardCanvas(
        arcanaName = "Fool",
        borderWidth = 2.dp,
        cornerRadius = 6.dp,
        modifier = Modifier.size(width = 104.dp, height = 164.dp)
      )

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "S.LINK SYSTEM",
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = 32.sp,
          letterSpacing = 1.5.sp,
          color = Color.White
        )
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "\"I am thou... Thou art I...\"",
        style = TextStyle(
          fontFamily = PlayfairFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 16.sp,
          color = P3Accent
        ),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Sign in with Google to synchronize your Social Links, Rank-Up memories, and Social Stats securely across sessions.",
        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFBFEAFF)),
        textAlign = TextAlign.Center
      )

      if (errorMessage != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = errorMessage ?: "",
          style = MaterialTheme.typography.bodySmall.copy(
            color = SeverDangerRed,
            fontWeight = FontWeight.Bold
          ),
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("auth_error_text")
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      Button(
        onClick = {
          errorMessage = null
          isLoading = true
          onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              isLoading = false
              onAuthSuccess()
            },
            onAuthError = { msg ->
              isLoading = false
              errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = {
              isLoading = false
            }
          )
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = P3Accent,
          contentColor = P3OnAccent
        ),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("google_sign_in_button")
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = P3OnAccent,
            strokeWidth = 2.5.dp
          )
        } else {
          Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Google Sign-In icon",
            modifier = Modifier.size(22.dp)
          )
          Spacer(modifier = Modifier.size(10.dp))
          Text(
            text = "SIGN IN WITH GOOGLE",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 17.sp,
              letterSpacing = 0.8.sp
            )
          )
        }
      }
    }
  }
}
