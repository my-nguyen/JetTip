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
import androidx.compose.runtime.MutableState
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
    val splitByState = remember { mutableStateOf(1) }
    val tipAmountState = remember { mutableStateOf(0.0) }
    val totalPerPersonState = remember { mutableStateOf(0.0) }

    BillForm(
        splitByState = splitByState,
        tipAmountState = tipAmountState,
        totalPerPersonState = totalPerPersonState
    ) {}
}

@Composable
fun BillForm(
    modifier: Modifier = Modifier,
    range: IntRange = 1..10,
    splitByState: MutableState<Int>,
    tipAmountState: MutableState<Double>,
    totalPerPersonState: MutableState<Double>,
    onValChange: (String) -> Unit = {}
) {
    val totalState = remember { mutableStateOf("") }
    val validState = remember(totalState.value) { totalState.value.trim().isNotEmpty() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val sliderState = remember { mutableStateOf(0f) }
    val tipPercent = (sliderState.value * 100).toInt()

    Column {
        TopHeader(totalPerPersonState.value)
        Surface(
            modifier = modifier
                .padding(2.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(corner = CornerSize(8.dp)),
            border = BorderStroke(width = 2.dp, color = Color.LightGray)
        ) {
            Column(
                modifier = modifier.padding(6.dp),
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
                        modifier = modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text("Split", modifier = modifier.align(Alignment.CenterVertically))
                        Spacer(modifier = modifier.width(120.dp))
                        Row(
                            modifier = modifier.padding(horizontal = 3.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            RoundButton(imageVector = Icons.Default.Remove, onClick = {
                                splitByState.value =
                                    if (splitByState.value > range.first) splitByState.value - 1 else range.first
                                totalPerPersonState.value = calculatePerPerson(
                                    totalState.value.toDouble(), splitByState.value, tipPercent
                                )
                            })
                            Text(
                                "${splitByState.value}",
                                modifier = modifier
                                    .align(Alignment.CenterVertically)
                                    .padding(start = 9.dp, end = 9.dp)
                            )
                            RoundButton(imageVector = Icons.Default.Add, onClick = {
                                Log.d("TAGG", "MainContent: Add")
                                splitByState.value =
                                    if (splitByState.value < range.last) splitByState.value + 1 else range.last
                                totalPerPersonState.value = calculatePerPerson(
                                    totalState.value.toDouble(), splitByState.value, tipPercent
                                )
                            })
                        }
                    }
                    Row(modifier = modifier.padding(horizontal = 3.dp, vertical = 12.dp)) {
                        Text("Tip", modifier = modifier.align(Alignment.CenterVertically))
                        Spacer(modifier = modifier.width(200.dp))
                        Text(
                            "$ ${tipAmountState.value}",
                            modifier = modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$tipPercent %")
                        Spacer(modifier = modifier.height(14.dp))
                        Slider(
                            value = sliderState.value,
                            onValueChange = {
                                sliderState.value = it
                                tipAmountState.value =
                                    calculateTip(totalState.value.toDouble(), tipPercent)
                                totalPerPersonState.value = calculatePerPerson(
                                    totalState.value.toDouble(), splitByState.value, tipPercent
                                )
                            },
                            modifier = modifier.padding(horizontal = 16.dp),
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