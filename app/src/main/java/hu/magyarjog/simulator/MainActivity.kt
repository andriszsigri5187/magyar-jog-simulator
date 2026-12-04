package hu.magyarjog.simulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import android.content.Context

private val Bg = Color(0xFF0D1420)
private val Panel = Color(0xFF192638)
private val Gold = Color(0xFFE7BD70)
private val Muted = Color(0xFFAAB7C9)
private val Green = Color(0xFF176344)
private val Red = Color(0xFF713644)

data class QuizCase(
    val category: String,
    val title: String,
    val story: String,
    val answers: List<String>,
    val correct: Int,
    val explanation: String,
    val law: String
)

data class CourtCase(
    val title: String,
    val story: String,
    val evidence: List<String>,
    val role: String,
    val question: String,
    val answers: List<String>,
    val correct: Int,
    val explanation: String
)

private val quizzes = listOf(
    QuizCase(
        "Munkajog",
        "Elmaradt munkabér",
        "A munkáltatód nem fizette ki időben a ledolgozott havi béredet. Mit tehetsz?",
        listOf(
            "Semmit, a munkáltató bármikor fizethet.",
            "Írásban jelezheted a problémát és követelheted a munkabért.",
            "Automatikusan megszűnik a munkaviszonyod.",
            "Köteles vagy még egy évet várni."
        ),
        1,
        "A munkabért főszabály szerint a következő hónap 10. napjáig kell kifizetni.",
        "2012. évi I. törvény, 157. §."
    ),
    QuizCase(
        "Fogyasztóvédelem",
        "Online vásárlás",
        "Interneten vásároltál egy terméket egy vállalkozástól. Mennyi időd van főszabály szerint az indokolás nélküli elállásra?",
        listOf("3 nap", "8 nap", "14 nap", "60 nap"),
        2,
        "Távollévők között kötött fogyasztói szerződés esetén főszabály szerint 14 napos elállási jog illet meg. Vannak kivételek.",
        "45/2014. (II. 26.) Korm. rendelet, 20. §."
    ),
    QuizCase(
        "Közlekedési jog",
        "Piros lámpa",
        "A közlekedési lámpa piros jelzést mutat. Mit kell tenned?",
        listOf(
            "Meg kell állnod.",
            "Lassan továbbhaladhatsz.",
            "Csak akkor kell megállnod, ha jön autó.",
            "Dudálás után továbbmehetsz."
        ),
        0,
        "A piros fényjelzés az áthaladás tilalmát jelzi.",
        "1/1975. (II. 5.) KPM-BM együttes rendelet."
    )
)

private val courtCases = listOf(
    CourtCase(
        "Az eltűnt telefon",
        "Egy üzletből eltűnt egy mobiltelefon. A kamerafelvételen egy személy látható, de az arca nem felismerhető. Két tanú eltérő vallomást tett.",
        listOf(
            "Biztonsági kamerafelvétel",
            "Első tanú vallomása",
            "Második tanú vallomása",
            "A vádlott nyilatkozata"
        ),
        "Bíró",
        "Hogyan jársz el bíróként?",
        listOf(
            "Azonnal bűnösnek nyilvánítom.",
            "Megvizsgálom a bizonyítékokat, és meghallgatom a feleket.",
            "Figyelmen kívül hagyom a tanúkat."
        ),
        1,
        "A bírónak pártatlanul kell értékelnie a bizonyítékokat. A döntéshez a teljes bizonyítási anyagot figyelembe kell venni."
    ),
    CourtCase(
        "A vitatott bizonyíték",
        "Egy lopási ügyben a vádlottat egy kamerafelvétel alapján gyanúsítják. A felvétel minősége gyenge, és a személyazonosság nem egyértelmű.",
        listOf(
            "Gyenge minőségű videó",
            "Üzleti jegyzőkönyv",
            "Tanúvallomás"
        ),
        "Ügyész",
        "Mit teszel ügyészként?",
        listOf(
            "Bemutatom a bizonyítékokat, és indokoltan értékelem azokat.",
            "Elhallgatom a bizonytalan bizonyítékokat.",
            "Bizonyíték nélkül kérek elmarasztalást."
        ),
        0,
        "Az ügyész feladata a vád képviselete és a bizonyítékok törvényes, tárgyilagos kezelése."
    ),
    CourtCase(
        "A védelem érvei",
        "A vádlott azt állítja, hogy az eset idején máshol tartózkodott. Egy tanú alátámaszthatja az állítását.",
        listOf(
            "A vádlott nyilatkozata",
            "A tanú vallomása",
            "A helyszín kamerafelvétele"
        ),
        "Védőügyvéd",
        "Mit teszel védőügyvédként?",
        listOf(
            "Nem szólalok fel.",
            "Megvizsgálom az alibit, és bemutatom a védelem bizonyítékait.",
            "Megpróbálom megakadályozni a tárgyalást."
        ),
        1,
        "A védőügyvéd feladata a terhelt jogainak védelme és a védekezés elősegítése."
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MagyarJogApp(this)
        }
    }
}

@Composable
fun MagyarJogApp(context: Context) {
    val prefs = remember {
        context.getSharedPreferences("magyar_jog_save", Context.MODE_PRIVATE)
    }

    var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
    var score by remember { mutableIntStateOf(prefs.getInt("score", 0)) }

    var screen by remember { mutableStateOf("home") }
    var role by remember { mutableStateOf("") }

    var quizIndex by remember { mutableIntStateOf(0) }
    var courtIndex by remember { mutableIntStateOf(0) }
    var answer by remember { mutableIntStateOf(-1) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            background = Bg,
            surface = Panel
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Bg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    "MAGYAR JOG SIMULATOR",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(25.dp))

                when (screen) {
                    "home" -> {
                        Text(
                            "Ismerd meg a jogaidat!",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Tanulj a magyar jogrendszerről interaktív helyzeteken keresztül.",
                            color = Muted
                        )

                        Spacer(Modifier.height(25.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("TAPASZTALAT", "$xp XP", Modifier.weight(1f))
                            StatCard("HELYES VÁLASZ", "$score", Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(30.dp))

                        Text("TANULÁSI MÓDOK", color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))

                        MenuCard(
                            "Jogi kvíz",
                            "Teszteld a jogi tudásodat."
                        ) {
                            quizIndex = 0
                            answer = -1
                            screen = "quiz"
                        }

                        MenuCard(
                            "Bírósági szimulátor",
                            "Próbáld ki magad egy tárgyaláson."
                        ) {
                            screen = "roles"
                        }

                        Spacer(Modifier.height(20.dp))
                        Text(
                            "A játék oktatási célú, nem helyettesíti a jogi tanácsadást.",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }

                    "quiz" -> {
                        BackButton { screen = "home" }

                        val item = quizzes[quizIndex]

                        Text(item.category.uppercase(), color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text(item.title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        Text(item.story, color = Muted, fontSize = 16.sp)

                        Spacer(Modifier.height(25.dp))
                        Text("VÁLASZD KI A HELYES VÁLASZT", color = Gold, fontWeight = FontWeight.Bold)

                        item.answers.forEachIndexed { index, text ->
                            AnswerCard(
                                text,
                                answer == index,
                                answer != -1 && index == item.correct,
                                answer != -1 && index == answer && index != item.correct
                            ) {
                                if (answer == -1) {
                                    answer = index
                                    if (index == item.correct) {
                                        xp += 10
                                        score++
                                        saveProgress(prefs, xp, score)
                                    }
                                }
                            }
                        }

                        if (answer != -1) {
                            Spacer(Modifier.height(15.dp))
                            Text(
                                if (answer == item.correct) "HELYES VÁLASZ! +10 XP"
                                else "HELYTELEN VÁLASZ",
                                color = Gold,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(item.explanation, color = Color.White)
                            Spacer(Modifier.height(10.dp))
                            Text("Jogszabály: ${item.law}", color = Muted, fontSize = 12.sp)

                            Spacer(Modifier.height(20.dp))
                            GoldButton("Következő kérdés") {
                                quizIndex = (quizIndex + 1) % quizzes.size
                                answer = -1
                            }
                        }
                    }

                    "roles" -> {
                        BackButton { screen = "home" }

                        Text(
                            "BÍRÓSÁGI SZIMULÁTOR",
                            color = Gold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Válaszd ki, milyen szerepben szeretnél részt venni a tárgyaláson.",
                            color = Muted
                        )

                        Spacer(Modifier.height(25.dp))

                        MenuCard("Bíró", "Meghallgatod a feleket és döntést hozol.") {
                            startCourt("Bíró") { role = "Bíró"; courtIndex = 0; answer = -1; screen = "court" }
                        }

                        MenuCard("Ügyész", "Képviseled a vádat és bemutatod a bizonyítékokat.") {
                            startCourt("Ügyész") { role = "Ügyész"; courtIndex = 1; answer = -1; screen = "court" }
                        }

                        MenuCard("Védőügyvéd", "Képviseled a vádlottat és bemutatod a védelem érveit.") {
                            startCourt("Védőügyvéd") { role = "Védőügyvéd"; courtIndex = 2; answer = -1; screen = "court" }
                        }
                    }

                    "court" -> {
                        BackButton { screen = "roles" }

                        val item = courtCases[courtIndex]

                        Text("BÍRÓSÁGI TÁRGYALÁS", color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("Szerepkör: $role", color = Gold, fontSize = 14.sp)
                        Spacer(Modifier.height(18.dp))
                        Text(item.title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(15.dp))
                        Text(item.story, color = Muted, fontSize = 15.sp)

                        Spacer(Modifier.height(22.dp))
                        Text("BIZONYÍTÉKOK", color = Gold, fontWeight = FontWeight.Bold)

                        item.evidence.forEach {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .background(Panel, RoundedCornerShape(10.dp))
                                    .padding(13.dp)
                            ) {
                                Text("• $it", color = Color.White)
                            }
                        }

                        Spacer(Modifier.height(25.dp))
                        Text(item.question, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(Modifier.height(12.dp))

                        item.answers.forEachIndexed { index, text ->
                            AnswerCard(
                                text,
                                answer == index,
                                answer != -1 && index == item.correct,
                                answer != -1 && index == answer && index != item.correct
                            ) {
                                if (answer == -1) {
                                    answer = index
                                    if (index == item.correct) {
                                        xp += 20
                                        score++
                                        saveProgress(prefs, xp, score)
                                    }
                                }
                            }
                        }

                        if (answer != -1) {
                            Spacer(Modifier.height(18.dp))
                            Text(
                                if (answer == item.correct) "SIKERES DÖNTÉS! +20 XP"
                                else "EZ MOST NEM A LEGJOBB DÖNTÉS",
                                color = Gold,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(item.explanation, color = Color.White)

                            Spacer(Modifier.height(20.dp))
                            GoldButton("Másik szerepkör") {
                                screen = "roles"
                                answer = -1
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    screen = "home"
                                    answer = -1
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Főmenü", color = Gold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun startCourt(roleName: String, action: () -> Unit) {
    action()
}

private fun saveProgress(
    prefs: android.content.SharedPreferences,
    xp: Int,
    score: Int
) {
    prefs.edit()
        .putInt("xp", xp)
        .putInt("score", score)
        .apply()
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Panel, RoundedCornerShape(15.dp))
            .padding(15.dp)
    ) {
        Text(title, color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(8.dp))
        Text(value, color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MenuCard(title: String, description: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .background(Panel, RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Text(title, color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(description, color = Muted, fontSize = 13.sp)
    }
}

@Composable
fun AnswerCard(
    text: String,
    selected: Boolean,
    correct: Boolean,
    wrong: Boolean,
    onClick: () -> Unit
) {
    val color = when {
        correct -> Green
        wrong -> Red
        else -> Panel
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .background(color, RoundedCornerShape(13.dp))
            .clickable(enabled = !selected && !correct && !wrong, onClick = onClick)
            .padding(16.dp)
    ) {
        Text(text, color = Color.White, fontSize = 14.sp)
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text("← Vissza", color = Gold)
    }
}

@Composable
fun GoldButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Gold,
            contentColor = Bg
        )
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}
