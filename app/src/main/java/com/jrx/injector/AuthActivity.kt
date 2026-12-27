package com.jrx.injector

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.ui.theme.*

class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JrxTheme {
                var key by remember { mutableStateOf("") }
                var error by remember { mutableStateOf<String?>(null) }
                val valid = key.trim().uppercase() == "PRABOWO"

                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF1A0000), JrxBg, Color.Black)))
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.jrx_logo),
                            contentDescription = "JRX",
                            modifier = Modifier.size(150.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("JRX", color = JrxText, fontSize = 36.sp, fontWeight = FontWeight.Black)
                        Text("Injector v2.1", color = JrxMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(28.dp))

                        Text("KEY LICENSE", color = JrxMuted, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                        Spacer(Modifier.height(8.dp))

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = JrxCard),
                            border = androidx.compose.foundation.BorderStroke(1.dp, JrxCardEdge)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lock, null, tint = JrxRed)
                                Spacer(Modifier.width(10.dp))
                                TextField(
                                    value = key,
                                    onValueChange = { key = it; error = null },
                                    placeholder = { Text("••••••", color = JrxMuted) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        focusedTextColor = JrxText,
                                        unfocusedTextColor = JrxText
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Button(
                            onClick = {
                                if (valid) startActivity(Intent(this@AuthActivity, MainActivity::class.java))
                                else error = "Key salah. Coba lagi."
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = JrxRed, contentColor = Color.White)
                        ) {
                            Text("MASUK >>", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        error?.let {
                            Spacer(Modifier.height(10.dp))
                            Text(it, color = JrxRed, fontSize = 12.sp)
                        }

                        Spacer(Modifier.height(24.dp))
                        Text("Don't have a license yet?", color = JrxMuted, fontSize = 12.sp)
                        Text("Get it now!", color = JrxRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}