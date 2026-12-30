package com.example.suitschoolapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Teal = Color(0xFF2B637B)
val Purple = Color(0xFF554AF0)

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(primary = Teal, background = Color.White, surface = Color.White)) {
        ProvideTextStyle(LocalTextStyle.current.copy(fontFamily = Poppins)) { content() }
    }
}

@Composable
fun PText(text: String, size: Int = 14, weight: FontWeight = FontWeight.Normal,
          color: Color = Color(0xFF04021D), modifier: Modifier = Modifier) {
    Text(text, modifier, color = color, fontSize = size.sp, fontWeight = weight, fontFamily = Poppins)
}

@Composable
fun AppButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Color.White)
    ) { PText(label, 14, FontWeight.Medium, Color.White) }
}

@Composable
fun AppTopBar(title: String, onBack: () -> Unit) {
    Column(Modifier.statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(56.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(48.dp).clickable(onClick = onBack),
                contentAlignment = Alignment.Center) {
                PText("‹", 30, color = Purple)
            }
            PText(title, 18, FontWeight.SemiBold, modifier = Modifier.align(Alignment.Center))
        }
        HorizontalDivider(color = Color(0xFFE2E3E4))
    }
}

fun isPalindrome(text: String): Boolean {
    val clean = text.filterNot { it.isWhitespace() }.lowercase()
    return clean.isNotEmpty() && clean == clean.reversed()
}

@Composable
private fun AppInput(value: String, hint: String, onChange: (String) -> Unit) {
    TextField(
        value, onChange, Modifier.fillMaxWidth(),
        placeholder = { PText(hint, 16, color = Color(0x5C686777)) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun FirstScreen(name: String, onNameChange: (String) -> Unit, onNext: () -> Unit) {
    var sentence by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.bg_first), null, Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop)
        Column(
            Modifier.fillMaxSize().systemBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(painterResource(R.drawable.ic_photo), null, Modifier.size(116.dp))
            Spacer(Modifier.height(50.dp))
            AppInput(name, "Name", onNameChange)
            Spacer(Modifier.height(16.dp))
            AppInput(sentence, "Palindrome") { sentence = it }
            Spacer(Modifier.height(44.dp))
            AppButton("CHECK") {
                message = when {
                    sentence.isBlank() -> "Sentence masih kosong"
                    isPalindrome(sentence) -> "isPalindrome"
                    else -> "not palindrome"
                }
            }
            Spacer(Modifier.height(12.dp))
            AppButton("NEXT", onNext)
        }
    }

    message?.let {
        AlertDialog(
            onDismissRequest = { message = null },
            text = { PText(it, 16) },
            confirmButton = { TextButton(onClick = { message = null }) { PText("OK", color = Teal) } }
        )
    }
}

@Composable
fun SecondScreen(name: String, selectedUser: String, onBack: () -> Unit, onChooseUser: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Second Screen", onBack)
        Column(Modifier.fillMaxSize().navigationBarsPadding().padding(20.dp)) {
            PText("Welcome", 12)
            PText(name, 18, FontWeight.SemiBold)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                PText(selectedUser.ifEmpty { "Selected User Name" }, 24, FontWeight.SemiBold)
            }
            AppButton("Choose a User", onChooseUser)
        }
    }
}