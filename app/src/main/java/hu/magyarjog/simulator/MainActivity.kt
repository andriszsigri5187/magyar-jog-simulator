package hu.magyarjog.simulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private val Navy = Color(0xFF101827)
private val Card = Color(0xFF1D2A3D)
private val Gold = Color(0xFFE5BC68)
private val Muted = Color(0xFFA8B5C8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameApp() }
    }
}

data class Scenario(
    val title: String,
    val description: String,
    val answers: List<String>,
    val correct: Int,
    val explanation: String,
    val law: String
)

@Composable
fun GameApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("jog_save", 0)
    }

    var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
    var score by remember { mutableIntStateOf(prefs.getInt("score", 0)) }
    var screen by remember { mutableStateOf("home") }
    var selected by remember { mutableIntStateOf(-1) }
    var current by remember { mutableIntStateOf(0) }

    val scenarios = remember {
        listOf(
            Scenario(
                "Elmaradt munkabér",
                "A munkáltatód nem fizette ki a ledolgozott havi béredet. Mit tehetsz?",
                listOf(
                    "Semmit, a munkáltató bármikor fizethet.",
                    "Írásban jelezheted a problémát és követelheted a munkabért.",
                    "Automatikusan megszűnik a munkaviszonyod.",
                    "Köteles vagy még egy évet várni."
                ),
                1,
                "A munkabért főszabály szerint a következő hónap 10. napjáig ki kell fizetni. Az elmaradt munkabér követelhető.",
                "2012. évi I. törvény, 157. § (1)."
            ),
            Scenario(
                "Online vásárlás",
                "Interneten rendeltél egy terméket egy vállalkozástól. Főszabály szerint mennyi időd van indokolás nélkül elállni?",
                listOf("3 nap", "8 nap", "14 nap", "60 nap"),
                2,
                "Távollévők között kötött fogyasztói szerződésnél főszabály szerint 14 napos elállási jog illet meg. Törvényi kivételek léteznek.",
                "45/2014. (II. 26.) Korm. rendelet, 20. §."
            ),
            Scenario(
                "Piros lámpa",
                "A közlekedési lámpa piros jelzést mutat. Mit kell tenned?",
                listOf(
                    "Meg kell állnod.",
                    "Lassan továbbhaladhatsz.",
                    "Csak akkor állsz meg, ha autó érkezik.",
                    "Dudálás után továbbmehetsz."
                ),
                0,
                "A piros fényjelzés az áthaladás tilalmát jelzi.",
                "1/1975. (II. 5.) KPM-BM együttes rendelet, KRESZ 9. §."
            )
        )
    }

    val scenario = scenarios[current.coerceIn(scenarios.indices)]

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            background = Navy,
            surface = Card
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Navy
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp)
            ) {
                Text(
                    "MAGYAR JOG SIMULATOR",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(24.dp))

                when (screen) {
                    "home" -> {
                        Text(
                            "Ismerd meg a jogaidat!",
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Tanulj a való élet jogi helyzeteiből.",
                            color = Muted
                        )
                        Spacer(Modifier.height(25.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("TAPASZTALAT", "$xp XP", Modifier.weight(1f))
                            StatCard("HELYES VÁLASZ", "$score", Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(30.dp))
                        Text("JÁTÉKMÓDOK", color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))

                        GameCard("Jogi szimuláció", "Valós élethelyzetek és döntések") {
                            current = 0
                            selected = -1
                            screen = "game"
                        }

                        GameCard("Munkajog", "Munkavállalói jogok") {
                            current = 0
                            selected = -1
                            screen = "game"
                        }

                        GameCard("Fogyasztóvédelem", "Vásárlói jogok") {
                            current = 1
                            selected = -1
                            screen = "game"
                        }

                        GameCard("Közlekedési jog", "KRESZ és szabályok") {
                            current = 2
                            selected = -1
                            screen = "game"
                        }

                        Spacer(Modifier.weight(1f))
                        Text(
                            "1.0.0 • Oktatási célú alkalmazás",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }

                    "game" -> {
                        TextButton(onClick = { screen = "home" }) {
                            Text("← Vissza", color = Gold)
                        }

                        Text(
                            "JOGI SZITUÁCIÓ",
                            color = Gold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(20.dp))

                        Text(
                            scenario.title,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(Modifier.height(15.dp))
                        Text(
                            scenario.description,
                            color = Muted,
                            fontSize = 16.sp,
                            lineHeight = 24.sp
                        )

                        Spacer(Modifier.height(25.dp))
                        scenario.answers.forEachIndexed { index, answer ->
                            val color = when {
                                selected == -1 -> Card
                                index == scenario.correct -> Color(0xFF18523F)
                                index == selected -> Color(0xFF63303A)
                                else -> Card
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .background(color, RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (selected == -1) {
                                            selected = index
                                            if (index == scenario.correct) {
                                                xp += 10
                                                score++
                                                prefs.edit()
                                                    .putInt("xp", xp)
                                                    .putInt("score", score)
                                                    .apply()
                                            }
                                        }
                                    }
                                    .padding(17.dp)
                            ) {
                                Text(
                                    "${'A' + index}. $answer",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        if (selected != -1) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                if (selected == scenario.correct)
                                    "Helyes válasz! +10 XP"
                                else "Helytelen válasz",
                                color = Gold,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(scenario.explanation, color = Color.White)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Jogszabály: ${scenario.law}",
                                color = Muted,
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.weight(1f))
                            Button(
                                onClick = {
                                    current = (current + 1) % scenarios.size
                                    selected = -1
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Következő szituáció")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Card, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(title, color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(8.dp))
        Text(value, color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun GameCard(title: String, description: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 11.dp)
            .background(Card, RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(17.dp)
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(description, color = Muted, fontSize = 12.sp)
    }
}
