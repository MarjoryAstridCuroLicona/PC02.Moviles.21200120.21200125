package practica1.moviles.pc02moviles2120012021200125.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(navController: NavController) {
    var amount by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    // --- TEMPORARY CHANGE ---
    // Use hardcoded data because the 'rates' collection does not exist in the new Firebase project.
    // This stops the infinite loading screen.
    val rates by remember { mutableStateOf(mapOf("USD" to 1.0, "EUR" to 0.92, "PEN" to 3.75)) }
    val currencies by remember { mutableStateOf(rates.keys.sorted()) }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("EUR") }
    // --- END OF TEMPORARY CHANGE ---

    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    // The LaunchedEffect that was causing the infinite loading has been removed.

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // The UI will now be displayed instead of the loading indicator
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            modifier = Modifier.padding(8.dp)
        )

        Row(modifier = Modifier.padding(8.dp)) {
            CurrencyDropdown(currencies, fromCurrency) { fromCurrency = it }
            Spacer(modifier = Modifier.width(8.dp))
            CurrencyDropdown(currencies, toCurrency) { toCurrency = it }
        }

        Button(onClick = {
            val amountValue = amount.toDoubleOrNull() ?: 0.0
            val fromRate = rates[fromCurrency] ?: 1.0
            val toRate = rates[toCurrency] ?: 1.0

            if (fromRate == 0.0) {
                result = "Source rate cannot be zero."
                return@Button
            }

            val convertedAmount = amountValue * (toRate / fromRate)
            result = "$amountValue $fromCurrency is ${String.format("%.2f", convertedAmount)} $toCurrency"

            // This part will still try to save to the 'conversions' collection
            val conversion = hashMapOf(
                "usuario_uid" to auth.currentUser?.uid,
                "fecha_hora" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "monto" to amountValue,
                "moneda_origen" to fromCurrency,
                "moneda_destino" to toCurrency,
                "resultado_conversion" to convertedAmount
            )
            firestore.collection("conversions").add(conversion)

        }) {
            Text("Convert")
        }

        Text(result, modifier = Modifier.padding(8.dp))

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = {
            auth.signOut()
            navController.navigate("login") { popUpTo("converter") { inclusive = true } }
        }) {
            Text("Logout")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyDropdown(currencies: List<String>, selectedCurrency: String, onCurrencySelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        TextField(
            modifier = Modifier.menuAnchor().width(120.dp),
            readOnly = true,
            value = selectedCurrency,
            onValueChange = {},
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            currencies.forEach { currency ->
                DropdownMenuItem(
                    text = { Text(currency) },
                    onClick = {
                        onCurrencySelected(currency)
                        expanded = false
                    }
                )
            }
        }
    }
}
