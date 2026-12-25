package com.cdh.cdhledger

import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdh.cdhledger.ui.theme.BrightGreen
import com.cdh.cdhledger.ui.theme.CardWhite
import com.cdh.cdhledger.ui.theme.DividerGray
import com.cdh.cdhledger.ui.theme.HintGray
import com.cdh.cdhledger.ui.theme.NavyDark
import com.cdh.cdhledger.ui.theme.ScreenBg

class LedgerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LedgerScreen(
                onSend = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, NativeEngine.exportLedger())
                    }
                    startActivity(Intent.createChooser(sendIntent, "Send ledger"))
                }
            )
        }
    }
}

@Composable
private fun LedgerScreen(onSend: () -> Unit) {
    var number by remember { mutableStateOf("") }
    var pointsText by remember { mutableStateOf("") }
    var totalPoints by remember { mutableStateOf(NativeEngine.getTotalPoints()) }
    var entries by remember { mutableStateOf(NativeEngine.getEntries().toList()) }

    fun refresh() {
        entries = NativeEngine.getEntries().toList()
        totalPoints = NativeEngine.getTotalPoints()
    }

    fun submitEntry() {
        val points = pointsText.toLongOrNull()
        if (points != null) {
            NativeEngine.addEntry(number, points)
            number = ""
            pointsText = ""
            refresh()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(NavyDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Ledger",
                color = CardWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "POINTS: $totalPoints",
                color = BrightGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LedgerPillButton(
                text = "MORE",
                modifier = Modifier.weight(1f),
                onClick = ::submitEntry
            )
            LedgerPillButton(
                text = "DELETE ALL",
                modifier = Modifier.weight(1f),
                onClick = {
                    NativeEngine.deleteAll()
                    refresh()
                }
            )
            LedgerPillButton(
                text = "SEND TO ..",
                modifier = Modifier.weight(1f),
                onClick = onSend
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .background(CardWhite, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Number",
                modifier = Modifier.weight(1f),
                color = NavyDark,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Points",
                modifier = Modifier.weight(1f),
                color = NavyDark,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                .background(CardWhite, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UnderlinedTextField(
                value = number,
                onValueChange = { number = it },
                hint = "Number",
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            )
            UnderlinedTextField(
                value = pointsText,
                onValueChange = { pointsText = it },
                hint = "Points",
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                onDone = ::submitEntry
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(entries) { entry ->
                val parts = entry.split("|", limit = 2)
                val entryNumber = parts.getOrElse(0) { "" }
                val entryPoints = parts.getOrElse(1) { "" }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardWhite, RoundedCornerShape(6.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(entryNumber, modifier = Modifier.weight(1f), color = NavyDark)
                    Text(entryPoints, modifier = Modifier.weight(1f), color = NavyDark)
                }
            }
        }
    }
}

@Composable
private fun LedgerPillButton(
    text: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = NavyDark,
            contentColor = CardWhite
        )
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun UnderlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    onDone: (() -> Unit)? = null
) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = NavyDark, fontSize = 16.sp),
                cursorBrush = SolidColor(NavyDark),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = imeAction
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onDone?.invoke() }
                ),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(hint, color = HintGray, fontSize = 16.sp)
                    }
                    innerTextField()
                }
            )
        }
        Divider(
            modifier = Modifier.fillMaxWidth(),
            color = DividerGray,
            thickness = 1.dp
        )
    }
}
