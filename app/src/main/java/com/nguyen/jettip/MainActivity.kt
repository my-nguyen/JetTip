package com.nguyen.jettip

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nguyen.jettip.components.InputField
import com.nguyen.jettip.ui.theme.JetTipTheme
import com.nguyen.jettip.util.calculatePerPerson
import com.nguyen.jettip.util.calculateTip
import com.nguyen.jettip.widgets.RoundButton

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApp {
                // TopHeader()
                MainContent()
            }
        }
    }
}

@Composable
fun MyApp(content: @Composable () -> Unit) {
    JetTipTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.padding(padding)
            ) {
                content()
            }
        }
    }
}

@Composable
fun TopHeader(perPerson: Double = 123.0) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(17.dp)
            .height(150.dp)
            .clip(shape = CircleShape.copy(all = CornerSize(12.dp))),
        color = Color(0xFFE9D7F7)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val format = "%.2f".format(perPerson)
            Text(text = "Total Per Person", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "$$format",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Preview
@Composable
fun MainContent() {
    BillForm { amount ->
        Log.d("TAGG", "MainContent: $amount")
    }
}

@Composable
fun BillForm(
    modifier: Modifier = Modifier,
    onValChange: (String) -> Unit = {}
) {
    val totalState = remember { mutableStateOf("") }
    val validState = remember(totalState.value) { totalState.value.trim().isNotEmpty() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val sliderState = remember { mutableStateOf(0f) }
    val tipPercent = (sliderState.value * 100).toInt()
    val splitState = remember { mutableStateOf(1) }
    val tipState = remember { mutableStateOf(0.0) }
    val perPersonState = remember { mutableStateOf(0.0) }

    Column {
        TopHeader(perPersonState.value)
        Surface(
            modifier = Modifier
                .padding(2.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(corner = CornerSize(8.dp)),
            border = BorderStroke(width = 2.dp, color = Color.LightGray)
        ) {
            Column(
                modifier = Modifier.padding(6.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                InputField(
                    valueState = totalState,
                    labelId = "Enter Bill",
                    enabled = true,
                    isSingleLine = true,
                    onAction = KeyboardActions {
                        if (!validState) return@KeyboardActions
                        onValChange(totalState.value.trim())

                        keyboardController?.hide()
                    },
                )

                if (validState) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text("Split", modifier = Modifier.align(Alignment.CenterVertically))
                        Spacer(modifier = Modifier.width(120.dp))
                        Row(
                            modifier = Modifier.padding(horizontal = 3.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            RoundButton(imageVector = Icons.Default.Remove, onClick = {
                                splitState.value =
                                    if (splitState.value > 1) splitState.value - 1 else 1
                                perPersonState.value = calculatePerPerson(
                                    totalState.value.toDouble(), splitState.value, tipPercent
                                )
                            })
                            Text(
                                "${splitState.value}",
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .padding(start = 9.dp, end = 9.dp)
                            )
                            RoundButton(imageVector = Icons.Default.Add, onClick = {
                                Log.d("TAGG", "MainContent: Add")
                                splitState.value =
                                    if (splitState.value < 10) splitState.value + 1 else 10
                                perPersonState.value = calculatePerPerson(
                                    totalState.value.toDouble(), splitState.value, tipPercent
                                )
                            })
                        }
                    }
                    Row(modifier = Modifier.padding(horizontal = 3.dp, vertical = 12.dp)) {
                        Text("Tip", modifier = Modifier.align(Alignment.CenterVertically))
                        Spacer(modifier = Modifier.width(200.dp))
                        Text(
                            "$ ${tipState.value}",
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$tipPercent %")
                        Spacer(modifier = Modifier.height(14.dp))
                        Slider(
                            value = sliderState.value,
                            onValueChange = {
                                sliderState.value = it
                                tipState.value =
                                    calculateTip(totalState.value.toDouble(), tipPercent)
                                perPersonState.value = calculatePerPerson(
                                    totalState.value.toDouble(), splitState.value, tipPercent
                                )
                            },
                            modifier = Modifier.padding(horizontal = 16.dp),
                            // steps = 5,
                            onValueChangeFinished = {}
                        )
                    }
                } else {
                    Box {}
                }
            }
        }
    }
}