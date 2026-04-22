package com.example.drinkorderapp5626

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── Color Palette ───────────────────────────────────────────────────────────
val BrownDark    = Color(0xFF3E1F00)
val BrownMid     = Color(0xFF7B3F00)
val BrownLight   = Color(0xFFD4956A)
val CreamBg      = Color(0xFFFDF6EE)
val CreamCard    = Color(0xFFFFF8F0)
val Teal         = Color(0xFF2DBFB8)
val TealLight    = Color(0xFFB2EDEB)
val AccentOrange = Color(0xFFFF7043)
val TextDark     = Color(0xFF2C1A0E)
val TextMid      = Color(0xFF6B4226)
val TextLight    = Color(0xFFAD7C5A)

// ─── Data ─────────────────────────────────────────────────────────────────────
data class Drink(val name: String, val emoji: String, val desc: String, val price: Int)

val drinkList = listOf(
    Drink("珍珠奶茶",   "🧋", "濃醇奶香配Q彈珍珠", 60),
    Drink("草莓果茶",   "🍓", "新鮮草莓清爽果香", 65),
    Drink("抹茶拿鐵",   "🍵", "日式抹茶香濃順口", 70),
    Drink("芒果冰沙",   "🥭", "熱帶芒果清涼一夏", 75),
    Drink("黑糖鮮奶茶", "🖤", "手工黑糖風味濃郁", 70),
)

val sugarOptions = listOf("全糖", "七分糖", "半糖", "微糖", "無糖")
val iceOptions   = listOf("正常冰", "少冰", "微冰", "去冰", "熱飲")

// ─── Main Activity ────────────────────────────────────────────────────────────
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                DrinkOrderScreen()
            }
        }
    }
}

// ─── Screen ───────────────────────────────────────────────────────────────────
@Composable
fun DrinkOrderScreen() {
    var selectedDrink by remember { mutableStateOf(drinkList[0]) }
    var selectedSugar by remember { mutableStateOf("半糖") }
    var selectedIce   by remember { mutableStateOf("少冰") }
    var orderResult   by remember { mutableStateOf("") }
    var orderCount    by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Header ──────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(BrownDark, BrownMid))
                    )
                    .padding(vertical = 36.dp, horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "☕ 手搖飲料點餐機",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "請選擇您喜愛的飲料",
                        fontSize = 14.sp,
                        color = BrownLight,
                        letterSpacing = 1.sp
                    )
                    if (orderCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(AccentOrange)
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text("已點 $orderCount 杯", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Drink Selection ──────────────────────────────────────────────
            SectionTitle("🧋 選擇飲料")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                drinkList.forEach { drink ->
                    DrinkCard(
                        drink = drink,
                        isSelected = selectedDrink == drink,
                        onClick = {
                            selectedDrink = drink
                            orderResult = ""
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Sugar Selection ──────────────────────────────────────────────
            SectionTitle("🍬 甜度選擇")
            OptionRow(
                options = sugarOptions,
                selected = selectedSugar,
                activeColor = BrownMid,
                onSelect = { selectedSugar = it; orderResult = "" }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Ice Selection ────────────────────────────────────────────────
            SectionTitle("🧊 冰塊選擇")
            OptionRow(
                options = iceOptions,
                selected = selectedIce,
                activeColor = Teal,
                onSelect = { selectedIce = it; orderResult = "" }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Order Summary Preview ────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CreamCard)
                    .border(1.dp, BrownLight.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text("📋 目前選擇", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${selectedDrink.emoji} ${selectedDrink.name}  ·  $selectedSugar  ·  $selectedIce",
                        fontSize = 16.sp,
                        color = TextDark,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "NT$ ${selectedDrink.price}",
                        fontSize = 14.sp,
                        color = AccentOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Confirm Button ───────────────────────────────────────────────
            Button(
                onClick = {
                    orderResult = "你點的是：${selectedDrink.name} + $selectedSugar + $selectedIce"
                    orderCount++
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrownDark)
            ) {
                Text(
                    text = "✅ 確認訂單",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            // ── Order Result ─────────────────────────────────────────────────
            if (orderResult.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(listOf(BrownDark, BrownMid))
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎉 訂單成立！", fontSize = 16.sp, color = BrownLight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = orderResult,
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 26.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "金額：NT$ ${selectedDrink.price}　感謝您的惠顧 🙏",
                            fontSize = 13.sp,
                            color = BrownLight,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ─── Reusable Components ──────────────────────────────────────────────────────

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
fun DrinkCard(drink: Drink, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) BrownDark else CreamCard
    val borderColor = if (isSelected) BrownMid else BrownLight.copy(alpha = 0.3f)
    val textColor = if (isSelected) Color.White else TextDark
    val subTextColor = if (isSelected) BrownLight else TextLight

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (isSelected) BrownMid else CreamBg),
            contentAlignment = Alignment.Center
        ) {
            Text(drink.emoji, fontSize = 28.sp)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(drink.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text(drink.desc, fontSize = 12.sp, color = subTextColor)
        }
        Text(
            "NT$${drink.price}",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isSelected) BrownLight else AccentOrange
        )
        if (isSelected) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Teal),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OptionRow(
    options: List<String>,
    selected: String,
    activeColor: Color,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) activeColor else CreamCard)
                    .border(
                        1.5.dp,
                        if (isSelected) activeColor else BrownLight.copy(alpha = 0.3f),
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelect(option) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color.White else TextMid,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
