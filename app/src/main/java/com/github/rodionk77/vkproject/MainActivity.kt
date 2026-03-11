package com.github.rodionk77.vkproject

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.rodionk77.vkproject.ui.theme.VKprojectTheme
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VKprojectTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var inputText by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text(stringResource(R.string.hint_input)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Явный Intent
        Button(
            onClick = {
                if (inputText.isBlank()) {
                    Toast.makeText(context, context.getString(R.string.error_empty_field), Toast.LENGTH_SHORT).show()
                } else {
                    val intent = Intent(context, SecondActivity::class.java)
                    intent.putExtra(SecondActivity.EXTRA_TEXT, inputText.trim())
                    context.startActivity(intent)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_open_second))
        }

        // Неявный Intent
        Button(
            onClick = {
                val phone = inputText.trim()
                when {
                    phone.isBlank() -> {
                        Toast.makeText(context, context.getString(R.string.error_empty_phone), Toast.LENGTH_SHORT).show()
                    }
                    !phone.matches(Regex("^[+]?[0-9\\-\\s()]{7,15}$")) -> {
                        Toast.makeText(context, context.getString(R.string.error_invalid_phone), Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        val intent = Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())
                        context.startActivity(intent)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_call_friend))
        }

        // Системный Intent
        Button(
            onClick = {
                if (inputText.isBlank()) {
                    Toast.makeText(context, context.getString(R.string.error_nothing_to_share), Toast.LENGTH_SHORT).show()
                } else {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, inputText.trim())
                    }
                    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.share_chooser_title)))
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_share_text))
        }
    }
}
