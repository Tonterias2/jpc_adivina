package com.masa.adivinanumerojetpackcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masa.adivinanumerojetpackcompose.ui.theme.AdivinaNumeroJetPackComposeTheme
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AdivinaNumeroJetPackComposeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GameScreen()
                }
            }
        }
    }
}

// Enum para gestionar los niveles de dificultad y sus rangos
enum class Difficulty(val range: IntRange) {
    Baja(1..10),
    Media(1..50),
    Alta(1..100)
}

@Composable
fun GameScreen() {
    // --- ESTADOS DEL JUEGO ---
    var userNumberInput by remember { mutableStateOf("") }
    var secretRandomNumber by remember { mutableIntStateOf(0) }
    var feedbackMessage by remember { mutableStateOf("") }
    var attemptCount by remember { mutableIntStateOf(0) }
    var isGameWon by remember { mutableStateOf(false) }
    var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }

    // --- LÓGICA DEL JUEGO ---
    fun startGame(difficulty: Difficulty) {
        selectedDifficulty = difficulty
        secretRandomNumber = Random.nextInt(difficulty.range.first, difficulty.range.last + 1)
        userNumberInput = ""
        feedbackMessage = "¡Nuevo juego! Adivina el número entre ${difficulty.range.first} y ${difficulty.range.last}."
        attemptCount = 0
        isGameWon = false
    }

    fun checkNumber() {
        val number = userNumberInput.toIntOrNull()
        if (number == null) {
            feedbackMessage = "Por favor, introduce un número válido."
            return
        }

        attemptCount++
        when {
            number < secretRandomNumber -> feedbackMessage = "El número es más ALTO. Llevas $attemptCount intentos."
            number > secretRandomNumber -> feedbackMessage = "El número es más BAJO. Llevas $attemptCount intentos."
            else -> {
                feedbackMessage = "¡GANASTE! Lo has adivinado en $attemptCount intentos."
                isGameWon = true
            }
        }
        userNumberInput = ""
    }

    fun resetGame() {
        selectedDifficulty = null
        secretRandomNumber = 0
        userNumberInput = ""
        feedbackMessage = ""
        attemptCount = 0
        isGameWon = false
    }

    // --- UI ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header()
        DifficultySection(selectedDifficulty, onDifficultySelected = { startGame(it) })
        GameInputSection(
            userNumber = userNumberInput,
            onUserNumberChange = { userNumberInput = it },
            onCheck = { checkNumber() },
            isGameActive = selectedDifficulty != null && !isGameWon
        )
        FeedbackSection(feedback = feedbackMessage)
        LowerControls(onReset = { resetGame() })
        Spacer(modifier = Modifier.weight(1f))
        HistoryButton()
    }
}

@Composable
fun Header() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0A7A)) // Dark Blue
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "ADIVINA EL NÚMERO",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DifficultySection(selectedDifficulty: Difficulty?, onDifficultySelected: (Difficulty) -> Unit) {
    val purple = Color(0xFF800080)
    val mintGreen = Color(0xFF3EB489)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 24.dp)
    ) {
        Text(text = "Dificultad", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { onDifficultySelected(Difficulty.Baja) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedDifficulty == Difficulty.Baja) mintGreen else purple
                ),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(text = "Baja")
            }
            Button(
                onClick = { onDifficultySelected(Difficulty.Media) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedDifficulty == Difficulty.Media) mintGreen else purple
                ),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(text = "Media")
            }
            Button(
                onClick = { onDifficultySelected(Difficulty.Alta) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedDifficulty == Difficulty.Alta) mintGreen else purple
                ),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(text = "Alta")
            }
        }
    }
}

@Composable
fun GameInputSection(userNumber: String, onUserNumberChange: (String) -> Unit, onCheck: () -> Unit, isGameActive: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 24.dp, start = 16.dp, end = 16.dp)
    ) {
        Text(
            text = "Instrucciones: Inserte el número a adivinar",
            style = MaterialTheme.typography.bodySmall
        )
        OutlinedTextField(
            value = userNumber,
            onValueChange = onUserNumberChange,
            label = { Text("¿Número?") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.padding(top = 8.dp),
            enabled = isGameActive
        )
        Button(
            onClick = onCheck,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800080)), // Purple
            modifier = Modifier.padding(top = 16.dp),
            shape = RoundedCornerShape(50.dp),
            enabled = isGameActive
        ) {
            Text(text = "Comprobar")
        }
    }
}

@Composable
fun FeedbackSection(feedback: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(top = 24.dp, start = 16.dp, end = 16.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = "Información que podemos otorgar",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (feedback.isEmpty()) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Seleccione dificultad para empezar",
                tint = Color.Gray,
                modifier = Modifier.size(48.dp)
            )
            Text("Selecciona una dificultad para empezar", color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        } else {
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun LowerControls(onReset: () -> Unit) {
    Button(
        onClick = onReset,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800080)), // Purple
        shape = RoundedCornerShape(50.dp),
        modifier = Modifier.padding(top = 24.dp)
    ) {
        Text(text = "Reset")
    }
}

@Composable
fun HistoryButton() {
    Button(
        onClick = { /* This will be implemented later */ },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800080)), // Purple
        shape = RoundedCornerShape(50.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(text = "Historial - Próximamente")
    }
}


@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    AdivinaNumeroJetPackComposeTheme {
        GameScreen()
    }
}