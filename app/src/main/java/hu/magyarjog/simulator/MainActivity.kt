0package hu.magyarjog.simulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF0D1420)
private val SurfaceDark = Color(0xFF192638)
private val Gold = Color(0xFFE7BD70)
private val TextMuted = Color(0xFFAAB7C9)
private val Green = Color(0xFF176344)
private val Red = Color(0xFF713644)

data class LegalCase(
    val category: String,
    val title: String,
    val story: String,
    val answers: List<String>,
    val correct: Int,
    val explanation: String,
    val reference: String
)

private val cases = listOf(
    LegalCase(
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
        "A munkabért főszabály szerint a következő hónap 10. napjáig ki kell fizetni. Az elmaradt munkabér jogi úton is követelhető.",
        "2012. évi I. törvény, 157. § (1)."
    ),
    LegalCase(
        "Fogyasztóvédelem",
        "Online vásárlás",
        "Interneten vásároltál egy terméket egy vállalkozástól. Főszabály szerint mennyi időd van indokolás nélkül elállni?",
        listOf(
            "3 nap",
            "8 nap",
            "14 nap",
            "60 nap"
        ),
        2,
        "Távollévők között kötött fogyasztói szerződés esetén főszabály szerint 14 napos elállási jog illet meg. Törvényi kivételek léteznek.",
        "45/2014. (II. 26.) Korm. rendelet, 20. §."
    ),
    LegalCase(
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
        "1/1975. (II. 5.) KPM-BM együttes rendelet, KRESZ 9. §."
    ),
    LegalCase(
        "Állampolgári jogok",
        "Rendőrségi igazoltatás",
        "A rendőr jogszerűen igazoltat. Hogyan kell eljárnod?",
        listOf(
            "Elmenekülhetsz.",
            "Meg kell tagadnod minden együttműködést.",
            "Együtt kell működnöd és igazolnod kell a személyazonosságodat.",
            "Figyelmen kívül hagyhatod az intézkedést."
        ),
        2,
        "A rendőrségi törvény szabályozza az igazoltatást. A jogszerű intézkedés során együtt kell működni.",
        "1994. évi XXXIV. törvény, 29. §."
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MagyarJogApp()
        }
    }
}

@Composable
fun MagyarJogApp() {
    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences("magyar_jog_save", 0)
    }

    var xp by remember {
        mutableIntStateOf(preferences.getInt("xp", 0))
    }

    var score by remember {
        mutableIntStateOf(preferences.getInt("score", 0))
    }

    var selectedCase by remember {
        mutableIntStateOf(0)
    }

    var selectedAnswer by remember {
        mutableIntStateOf(-1)
    }

    var screen by remember {
        mutableStateOf("home")
    }

    val legalCase = cases[selectedCase]

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            background = Background,
            surface = SurfaceDark,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp)
            ) {

                Text(
                    "MAGYAR JOG SIMULATOR",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(25.dp))

                if (screen == "home") {

                    Text(
                        "Ismerd meg a jogaidat!",
                        color = Color.White,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Tanulj a való élet jogi helyzeteiből.",
                        color = TextMuted
                    )

                    Spacer(Modifier.height(25.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            "TAPASZTALAT",
                            "$xp XP",
                            Modifier.weight(1f)
                        )

                        StatCard(
                            "HELYES VÁLASZ",
                            "$score",
                            Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(22.dp))

                    val level = (xp / 100) + 1

                    Text(
                        "JÁTÉKOS SZINT: $level",
                        color = Gold,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { (xp % 100) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp),
                        color = Gold,
                        trackColor = SurfaceDark
                    )

                    Spacer(Modifier.height(30.dp))

                    Text(
                        "VÁLASSZ TÉMAKÖRT",
                        color = Gold,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(14.dp))

                    cases.map { it.category }.distinct().forEach { category ->

                        GameCard(
                            category,
                            "Jogi szituációk és döntési helyzetek"
                        ) {
                            selectedCase = cases.indexOfFirst {
                                it.category == category
                            }
                            selectedAnswer = -1
                            screen = "game"
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Text(
                        "A tudásod a legjobb védelem.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )

                } else {

                    TextButton(
                        onClick = {
                            screen = "home"
                            selectedAnswer = -1
                        }
                    ) {
                        Text("← Vissza a főmenübe", color = Gold)
                    }

                    Spacer(Modifier.height(15.dp))

                    Text(
                        legalCase.category.uppercase(),
                        color = Gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(15.dp))

                    Text(
                        legalCase.title,
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        legalCase.story,
                        color = TextMuted,
                        fontSize = 16.sp,
                        lineHeight = 25.sp
                    )

                    Spacer(Modifier.height(25.dp))

                    Text(
                        "MIT TENNÉL?",
                        color = Gold,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    legalCase.answers.forEachIndexed { index, answer ->

                        val buttonColor = when {
                            selectedAnswer == -1 -> SurfaceDark
                            index == legalCase.correct -> Green
                            index == selectedAnswer -> Red
                            else -> SurfaceDark
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .background(
                                    buttonColor,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    if (selectedAnswer == -1) {
                                        selectedAnswer = index

                                        if (index == legalCase.correct) {
                                            xp += 10
                                            score++

                                            preferences.edit()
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
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )
                        }
                    }

                    if (selectedAnswer != -1) {

                        Spacer(Modifier.height(15.dp))

                        Text(
                            if (selectedAnswer == legalCase.correct)
                                "HELYES VÁLASZ! +10 XP"
                            else
                                "HELYTELEN VÁLASZ",
                            color = Gold,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            legalCase.explanation,
                            color = Color.White,
                            lineHeight = 23.sp
                        )

                        Spacer(Modifier.height(15.dp))

                        Text(
                            "Jogszabályi hivatkozás:",
                            color = Gold,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            legalCase.reference,
                            color = TextMuted,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(25.dp))

                        Button(
                            onClick = {
                                selectedCase = (selectedCase + 1) % cases.size
                                selectedAnswer = -1
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = Background
                            )
                        ) {
                            Text("Következő szituáció")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                SurfaceDark,
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            title,
            color = TextMuted,
            fontSize = 10.sp
        )

        Spacer(Modifier.height(9.dp))

        Text(
            value,
            color = Gold,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GameCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(
                SurfaceDark,
                RoundedCornerShape(15.dp)
            )
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Text(
            title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            description,
            color = TextMuted,
            fontSize = 12.sp
        )
    }
}
