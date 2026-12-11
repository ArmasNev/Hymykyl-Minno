package com.example.hymykyl_minno.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hymykyl_minno.data.LandingQuestion
import com.example.hymykyl_minno.data.ServiceOption
import com.example.hymykyl_minno.data.SurveyQuestion
import com.example.hymykyl_minno.ui.components.FeedbackLayout
import com.example.hymykyl_minno.ui.components.FiveSmileyRatingBar
import com.example.hymykyl_minno.ui.components.MiniFiveSmileyRatingBar
import com.example.hymykyl_minno.ui.theme.MainOrange
import com.example.hymykyl_minno.ui.theme.RatingGreen2
import com.example.hymykyl_minno.ui.theme.RatingLightGreen2
import com.example.hymykyl_minno.ui.theme.RatingOrange1
import com.example.hymykyl_minno.ui.theme.RatingRed1
import com.example.hymykyl_minno.ui.theme.RatingYellow1
import com.example.hymykyl_minno.ui.theme.TextDark
import kotlinx.coroutines.delay
import com.example.hymykyl_minno.ui.viewmodel.AppViewModelProvider
import com.example.hymykyl_minno.ui.viewmodel.FeedbackViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onLogout: () -> Unit,
    viewModel: FeedbackViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val activity = context as? com.example.hymykyl_minno.MainActivity

    DisposableEffect(Unit) {
        activity?.disableKioskMode()
        onDispose {
            activity?.enableKioskMode()
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val feedbackList by viewModel.allFeedback.collectAsState()
    val questions by viewModel.surveyQuestions.collectAsState()
    val services by viewModel.serviceOptions.collectAsState()
    val landingQuestions by viewModel.landingQuestions.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Export, 1 = Kysymykset, 2 = Palvelut, 3 = Sivupalkki
    var editingQuestion by remember { mutableStateOf<SurveyQuestion?>(null) }
    var deletingQuestion by remember { mutableStateOf<SurveyQuestion?>(null) }
    var permanentDeletingQuestion by remember { mutableStateOf<SurveyQuestion?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    var editingService by remember { mutableStateOf<ServiceOption?>(null) }
    var deletingService by remember { mutableStateOf<ServiceOption?>(null) }
    var permanentDeletingService by remember { mutableStateOf<ServiceOption?>(null) }
    var showAddServiceDialog by remember { mutableStateOf(false) }

    var editingLandingQuestion by remember { mutableStateOf<LandingQuestion?>(null) }
    var deletingLandingQuestion by remember { mutableStateOf<LandingQuestion?>(null) }
    var permanentDeletingLandingQuestion by remember { mutableStateOf<LandingQuestion?>(null) }
    var showAddLandingDialog by remember { mutableStateOf(false) }

    FeedbackLayout(
        customTitle = viewModel.getSidebarTitle("FI"),
        customDesc = viewModel.getSidebarDesc("FI")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val scaleFactor = (maxWidth / 1280.dp).coerceIn(0.85f, 1.55f)

            val headerFontSize = (32 * scaleFactor).sp
            val tabFontSize = (18 * scaleFactor).sp
            val cardTitleFontSize = (20 * scaleFactor).sp
            val cardTextFiFontSize = (18 * scaleFactor).sp
            val cardTextOtherFontSize = (15 * scaleFactor).sp
            val iconSize = (28 * scaleFactor).dp
            val buttonHeight = (60 * scaleFactor).dp
            val buttonFontSize = (18 * scaleFactor).sp
            val countFontSize = (22 * scaleFactor).sp
            val descFontSize = (17 * scaleFactor).sp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding((32 * scaleFactor).dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ylläpitopaneeli",
                        fontSize = headerFontSize,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Button(
                        onClick = onLogout,
                        modifier = Modifier.height((48 * scaleFactor).dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) {
                        Text("Kirjaudu ulos", color = Color.White, fontSize = (16 * scaleFactor).sp)
                    }
                }

                Spacer(modifier = Modifier.height((16 * scaleFactor).dp))

                // Tabs
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("CSV-Vienti (${feedbackList.size})", fontSize = tabFontSize) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Kysymykset (${questions.size})", fontSize = tabFontSize) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Palvelut (${services.size})", fontSize = tabFontSize) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("Avoin palaute", fontSize = tabFontSize) }
                    )
                    Tab(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        text = { Text("Sivupalkki", fontSize = tabFontSize) }
                    )
                }

                Spacer(modifier = Modifier.height((24 * scaleFactor).dp))

                when (selectedTab) {
                    0 -> {
                        // Export Tab
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Tallennettujen palautteiden määrä: ${feedbackList.size}",
                                fontSize = countFontSize,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )

                            Spacer(modifier = Modifier.height((16 * scaleFactor).dp))

                            Text(
                                text = "Tallenna CSV-tiedosto suoraan laitteen latauskansioon ilman Google-tiliä, tai jaa se eteenpäin.",
                                color = Color.Gray,
                                fontSize = descFontSize
                            )

                            Spacer(modifier = Modifier.height((32 * scaleFactor).dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy((16 * scaleFactor).dp)
                            ) {
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            val csvData = viewModel.generateCsvContent(feedbackList)
                                            val resultPath = saveCsvToDownloads(context, csvData)
                                            if (resultPath != null) {
                                                Toast.makeText(
                                                    context,
                                                    "Tiedosto tallennettu kansioon: $resultPath",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "Tallennus epäonnistui",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    },
                                    enabled = feedbackList.isNotEmpty(),
                                    modifier = Modifier.height(buttonHeight),
                                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(iconSize))
                                    Spacer(modifier = Modifier.width((8 * scaleFactor).dp))
                                    Text("Tallenna laitteen Lataukset-kansioon", fontSize = buttonFontSize, color = Color.White)
                                }

                                OutlinedButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            val csvData = viewModel.generateCsvContent(feedbackList)
                                            shareCsvFile(context, csvData)
                                        }
                                    },
                                    enabled = feedbackList.isNotEmpty(),
                                    modifier = Modifier.height(buttonHeight)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(iconSize))
                                    Spacer(modifier = Modifier.width((8 * scaleFactor).dp))
                                    Text("Jaa / Lähetä eteenpäin", fontSize = buttonFontSize)
                                }
                            }
                        }
                    }

                    1 -> {
                        // Questions Tab
                        val uiState by viewModel.uiState.collectAsState()
                        val activeLandingCount = landingQuestions.count { !it.isArchived }

                        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            // Section 1: Landing Page Multiple Choice Questions (Max 3)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = (16 * scaleFactor).dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding((16 * scaleFactor).dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Sivu 1: Vapaamuotoiset monivalintakysymykset ($activeLandingCount / 3 aktiivista)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = cardTitleFontSize,
                                                color = TextDark
                                            )
                                            Text(
                                                text = "Voit lisätä ensimmäiselle sivulle enintään 3 monivalintakysymystä (esim. Opiskelija, Henkilökunta, Ulkopuolinen)",
                                                fontSize = cardTextOtherFontSize,
                                                color = Color.Gray
                                            )
                                        }
                                        Button(
                                            onClick = { showAddLandingDialog = true },
                                            enabled = activeLandingCount < 3,
                                            colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Lisää (Sivu 1)", color = Color.White, fontSize = (14 * scaleFactor).sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height((12 * scaleFactor).dp))

                                    landingQuestions.forEach { lq ->
                                        val isArchived = lq.isArchived
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isArchived) Color(0xFFE0E0E0) else Color.White
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = "FI: ${lq.textFi}",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = cardTextFiFontSize,
                                                            color = if (isArchived) Color.Gray else TextDark
                                                        )
                                                        if (isArchived) {
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Surface(
                                                                color = Color.LightGray,
                                                                shape = MaterialTheme.shapes.extraSmall
                                                            ) {
                                                                Text("Arkistoitu", fontSize = 12.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color.DarkGray)
                                                            }
                                                        }
                                                    }
                                                    Text(text = "Vaihtoehdot (FI): ${lq.optionsFi}", fontSize = cardTextOtherFontSize, color = MainOrange)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (isArchived) {
                                                        Button(
                                                            onClick = { viewModel.restoreLandingQuestion(lq) },
                                                            enabled = activeLandingCount < 3,
                                                            colors = ButtonDefaults.buttonColors(containerColor = MainOrange),
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Icon(Icons.Default.Refresh, contentDescription = "Palauta", tint = Color.White, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Palauta", fontSize = 13.sp, color = Color.White)
                                                        }
                                                        IconButton(onClick = { permanentDeletingLandingQuestion = lq }) {
                                                            Icon(Icons.Default.Delete, contentDescription = "Poista", tint = MaterialTheme.colorScheme.error)
                                                        }
                                                    } else {
                                                        IconButton(
                                                            onClick = { viewModel.moveLandingQuestionUp(lq) },
                                                            enabled = lq != landingQuestions.firstOrNull { !it.isArchived }
                                                        ) {
                                                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Ylös", tint = Color.Gray)
                                                        }
                                                        IconButton(
                                                            onClick = { viewModel.moveLandingQuestionDown(lq) },
                                                            enabled = lq != landingQuestions.lastOrNull { !it.isArchived }
                                                        ) {
                                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Alas", tint = Color.Gray)
                                                        }
                                                        IconButton(onClick = { editingLandingQuestion = lq }) {
                                                            Icon(Icons.Default.Edit, contentDescription = "Muokkaa", tint = MainOrange)
                                                        }
                                                        IconButton(onClick = { deletingLandingQuestion = lq }) {
                                                            Icon(Icons.Default.Delete, contentDescription = "Arkistoi", tint = MaterialTheme.colorScheme.error)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Animation A/B Testing Selection Card with Live 5-Smiley Interactive Preview
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = (16 * scaleFactor).dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9E5)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                val currentStyle = uiState.animationStyle
                                var previewRating by remember { mutableIntStateOf(4) }
                                var isPreviewVisible by remember { mutableStateOf(true) }

                                val duration = 400
                                val enterTransition = when (currentStyle) {
                                    "FADE_ONLY" -> fadeIn(animationSpec = tween(400))
                                    "SLIDE_HORIZONTAL" -> slideInHorizontally(animationSpec = tween(duration, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(duration))
                                    "SPRING_BOUNCE" -> scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 120f), initialScale = 0.72f) + expandVertically(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 120f)) + fadeIn(animationSpec = tween(550))
                                    "INSTANT" -> EnterTransition.None
                                    else -> expandVertically(animationSpec = tween(duration, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(duration))
                                }

                                val exitTransition = when (currentStyle) {
                                    "FADE_ONLY" -> fadeOut(animationSpec = tween(400))
                                    "SLIDE_HORIZONTAL" -> slideOutHorizontally(animationSpec = tween(duration, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(duration))
                                    "SPRING_BOUNCE" -> scaleOut(animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 120f), targetScale = 0.72f) + shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                                    "INSTANT" -> ExitTransition.None
                                    else -> shrinkVertically(animationSpec = tween(duration, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(duration))
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding((16 * scaleFactor).dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Left Side: Animation Selector Buttons
                                    Column(modifier = Modifier.weight(0.52f)) {
                                        Text(
                                            text = "Animaatiotyyli (A/B-Testaus)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = cardTitleFontSize,
                                            color = TextDark
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Valitse vaiheen 3 kysymysanimaation tyyli:",
                                            fontSize = cardTextOtherFontSize,
                                            color = Color.Gray
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        val animOptions = listOf(
                                            "FADE_EXPAND" to "Pehmeä laajennus",
                                            "FADE_ONLY" to "Paikallaan pysyvä",
                                            "SLIDE_HORIZONTAL" to "Sivuttaisliuku",
                                            "SPRING_BOUNCE" to "Joustava",
                                            "INSTANT" to "Välitön"
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy((6 * scaleFactor).dp)
                                        ) {
                                            animOptions.forEach { (style, label) ->
                                                val isSelected = currentStyle == style
                                                FilterChip(
                                                    selected = isSelected,
                                                    onClick = {
                                                        viewModel.updateAnimationStyle(style)
                                                        coroutineScope.launch {
                                                            isPreviewVisible = false
                                                            delay(150L)
                                                            isPreviewVisible = true
                                                        }
                                                    },
                                                    label = { Text(label, fontSize = (13 * scaleFactor).sp) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = MainOrange,
                                                        selectedLabelColor = Color.White
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width((16 * scaleFactor).dp))

                                    // Right Side: Live Interactive 5-Smiley Animation Preview Container
                                    Card(
                                        modifier = Modifier.weight(0.48f),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding((12 * scaleFactor).dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Esikatselu (Live)",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = (15 * scaleFactor).sp,
                                                    color = MainOrange
                                                )

                                                IconButton(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            isPreviewVisible = false
                                                            delay(200L)
                                                            isPreviewVisible = true
                                                        }
                                                    },
                                                    modifier = Modifier.size((28 * scaleFactor).dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Refresh,
                                                        contentDescription = "Testaa animaatio",
                                                        tint = MainOrange,
                                                        modifier = Modifier.size((18 * scaleFactor).dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = "1. Palvelut olivat helposti saatavilla",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = (15 * scaleFactor).sp,
                                                color = TextDark
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height((76 * scaleFactor).dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column {
                                                    AnimatedVisibility(
                                                        visible = isPreviewVisible,
                                                        enter = enterTransition,
                                                        exit = exitTransition
                                                    ) {
                                                        MiniFiveSmileyRatingBar(
                                                            selectedRating = previewRating,
                                                            onRatingSelected = { rating ->
                                                                previewRating = rating
                                                                coroutineScope.launch {
                                                                    isPreviewVisible = false
                                                                    delay(200L)
                                                                    isPreviewVisible = true
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = (16 * scaleFactor).dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Kyselyvaiheen 3 kysymykset",
                                    fontSize = cardTitleFontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )

                                Button(
                                    onClick = { showAddDialog = true },
                                    modifier = Modifier.height((48 * scaleFactor).dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width((8 * scaleFactor).dp))
                                    Text("Lisää uusi kysymys", color = Color.White, fontSize = (16 * scaleFactor).sp)
                                }
                            }

                            // Questions List
                            Column(verticalArrangement = Arrangement.spacedBy((12 * scaleFactor).dp)) {
                                questions.forEach { q ->
                                    val isArchived = q.isArchived
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isArchived) Color(0xFFF2F2F2) else Color.White
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = if (isArchived) 0.dp else 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding((16 * scaleFactor).dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "FI: ${q.textFi}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = cardTextFiFontSize,
                                                        color = if (isArchived) Color.Gray else TextDark
                                                    )
                                                    if (isArchived) {
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Surface(
                                                            color = Color.LightGray,
                                                            shape = MaterialTheme.shapes.extraSmall
                                                        ) {
                                                            Text(
                                                                text = "Arkistoitu",
                                                                fontSize = (12 * scaleFactor).sp,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                                color = Color.DarkGray
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(text = "EN: ${q.textEn}", fontSize = cardTextOtherFontSize, color = Color.Gray)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(text = "SV: ${q.textSv}", fontSize = cardTextOtherFontSize, color = Color.Gray)
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (isArchived) {
                                                    Button(
                                                        onClick = { viewModel.restoreQuestion(q) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = MainOrange),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                    ) {
                                                        Icon(Icons.Default.Refresh, contentDescription = "Palauta", tint = Color.White, modifier = Modifier.size((18 * scaleFactor).dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Palauta", fontSize = (14 * scaleFactor).sp, color = Color.White)
                                                    }
                                                    IconButton(onClick = { permanentDeletingQuestion = q }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Poista lopullisesti", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(iconSize))
                                                    }
                                                } else {
                                                    IconButton(
                                                        onClick = { viewModel.moveQuestionUp(q) },
                                                        enabled = q != questions.firstOrNull { !it.isArchived }
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Siirrä ylös", tint = Color.Gray, modifier = Modifier.size(iconSize))
                                                    }
                                                    IconButton(
                                                        onClick = { viewModel.moveQuestionDown(q) },
                                                        enabled = q != questions.lastOrNull { !it.isArchived }
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Siirrä alas", tint = Color.Gray, modifier = Modifier.size(iconSize))
                                                    }
                                                    IconButton(onClick = { editingQuestion = q }) {
                                                        Icon(Icons.Default.Edit, contentDescription = "Muokkaa", tint = MainOrange, modifier = Modifier.size(iconSize))
                                                    }
                                                    IconButton(onClick = { deletingQuestion = q }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Arkistoi", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(iconSize))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Services Tab
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = (16 * scaleFactor).dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Kyselyvaiheen 2 palveluvaihtoehdot",
                                    fontSize = cardTitleFontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )

                                Button(
                                    onClick = { showAddServiceDialog = true },
                                    modifier = Modifier.height((48 * scaleFactor).dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width((8 * scaleFactor).dp))
                                    Text("Lisää uusi palvelu", color = Color.White, fontSize = (16 * scaleFactor).sp)
                                }
                            }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy((16 * scaleFactor).dp)
                            ) {
                                items(services) { s ->
                                    val isArchived = s.isArchived
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isArchived) Color(0xFFF2F2F2) else Color.White
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = if (isArchived) 0.dp else 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding((16 * scaleFactor).dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "FI: ${s.textFi}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = cardTextFiFontSize,
                                                        color = if (isArchived) Color.Gray else TextDark
                                                    )
                                                    if (isArchived) {
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Surface(
                                                            color = Color.LightGray,
                                                            shape = MaterialTheme.shapes.extraSmall
                                                        ) {
                                                            Text(
                                                                text = "Arkistoitu",
                                                                fontSize = (12 * scaleFactor).sp,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                                color = Color.DarkGray
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(text = "EN: ${s.textEn}", fontSize = cardTextOtherFontSize, color = Color.Gray)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(text = "SV: ${s.textSv}", fontSize = cardTextOtherFontSize, color = Color.Gray)
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (isArchived) {
                                                    Button(
                                                        onClick = { viewModel.restoreServiceOption(s) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = MainOrange),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                    ) {
                                                        Icon(Icons.Default.Refresh, contentDescription = "Palauta", tint = Color.White, modifier = Modifier.size((18 * scaleFactor).dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Palauta", fontSize = (14 * scaleFactor).sp, color = Color.White)
                                                    }
                                                    IconButton(onClick = { permanentDeletingService = s }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Poista lopullisesti", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(iconSize))
                                                    }
                                                } else {
                                                    IconButton(
                                                        onClick = { viewModel.moveServiceUp(s) },
                                                        enabled = s != services.firstOrNull { !it.isArchived }
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Siirrä ylös", tint = Color.Gray, modifier = Modifier.size(iconSize))
                                                    }
                                                    IconButton(
                                                        onClick = { viewModel.moveServiceDown(s) },
                                                        enabled = s != services.lastOrNull { !it.isArchived }
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Siirrä alas", tint = Color.Gray, modifier = Modifier.size(iconSize))
                                                    }
                                                    IconButton(onClick = { editingService = s }) {
                                                        Icon(Icons.Default.Edit, contentDescription = "Muokkaa", tint = MainOrange, modifier = Modifier.size(iconSize))
                                                    }
                                                    IconButton(onClick = { deletingService = s }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Arkistoi", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(iconSize))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // Page 4 Editor Tab
                        Page4EditorSection(
                            viewModel = viewModel,
                            scaleFactor = scaleFactor
                        )
                    }

                    4 -> {
                        // Sidebar Editor Tab
                        SidebarEditorSection(
                            viewModel = viewModel,
                            scaleFactor = scaleFactor
                        )
                    }
                }
            }
        }
    }

    // Add New Question Dialog (Step 3 Detailed Question)
    if (showAddDialog) {
        var textFi by remember { mutableStateOf("") }
        var textEn by remember { mutableStateOf("") }
        var textSv by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Lisää uusi kysymys (3 kieltä)", fontSize = 20.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = textFi,
                        onValueChange = { textFi = it.take(150) },
                        label = { Text("Suomi (FI) (${textFi.length}/150)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textEn,
                        onValueChange = { textEn = it.take(150) },
                        label = { Text("Englanti (EN) (${textEn.length}/150)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textSv,
                        onValueChange = { textSv = it.take(150) },
                        label = { Text("Ruotsi (SV) (${textSv.length}/150)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (textFi.isNotBlank()) {
                            viewModel.addQuestion(
                                textFi = textFi.trim(),
                                textEn = textEn.trim().ifEmpty { textFi.trim() },
                                textSv = textSv.trim().ifEmpty { textFi.trim() }
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                ) {
                    Text("Lisää", fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Add Landing Question Dialog (Step 1 Freeform Multiple Choice, Max 3)
    if (showAddLandingDialog) {
        var textFi by remember { mutableStateOf("") }
        var optionsFi by remember { mutableStateOf("Opiskelija, Henkilökunta, Ulkopuolinen") }
        var textEn by remember { mutableStateOf("") }
        var optionsEn by remember { mutableStateOf("Student, Staff, External Client") }
        var textSv by remember { mutableStateOf("") }
        var optionsSv by remember { mutableStateOf("Studerande, Personal, Ekstern klient") }

        AlertDialog(
            onDismissRequest = { showAddLandingDialog = false },
            title = { Text("Lisää monivalintakysymys sivulle 1 (Max 3)", fontSize = 20.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = textFi,
                        onValueChange = { textFi = it.take(100) },
                        label = { Text("Kysymys (FI) esim. Oletko? (${textFi.length}/100)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optionsFi,
                        onValueChange = { optionsFi = it.take(120) },
                        label = { Text("Vaihtoehdot pilkulla eroteltuna (FI) (${optionsFi.length}/120)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textEn,
                        onValueChange = { textEn = it.take(100) },
                        label = { Text("Question (EN) (${textEn.length}/100)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optionsEn,
                        onValueChange = { optionsEn = it.take(120) },
                        label = { Text("Options separated by comma (EN) (${optionsEn.length}/120)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textSv,
                        onValueChange = { textSv = it.take(100) },
                        label = { Text("Fråga (SV) (${textSv.length}/100)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optionsSv,
                        onValueChange = { optionsSv = it.take(120) },
                        label = { Text("Alternativ (SV) (${optionsSv.length}/120)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (textFi.isNotBlank()) {
                            viewModel.addLandingQuestion(
                                textFi = textFi.trim(),
                                textEn = textEn.trim(),
                                textSv = textSv.trim(),
                                optionsFi = optionsFi.trim(),
                                optionsEn = optionsEn.trim(),
                                optionsSv = optionsSv.trim()
                            )
                            showAddLandingDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                ) {
                    Text("Lisää monivalinta", fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLandingDialog = false }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Edit Question Dialog
    editingQuestion?.let { q ->
        var textFi by remember { mutableStateOf(q.textFi) }
        var textEn by remember { mutableStateOf(q.textEn) }
        var textSv by remember { mutableStateOf(q.textSv) }

        AlertDialog(
            onDismissRequest = { editingQuestion = null },
            title = { Text("Muokkaa kysymystä (3 kieltä)", fontSize = 20.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = textFi,
                        onValueChange = { textFi = it.take(150) },
                        label = { Text("Suomi (FI) (${textFi.length}/150)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textEn,
                        onValueChange = { textEn = it.take(150) },
                        label = { Text("Englanti (EN) (${textEn.length}/150)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textSv,
                        onValueChange = { textSv = it.take(150) },
                        label = { Text("Ruotsi (SV) (${textSv.length}/150)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = q.copy(textFi = textFi, textEn = textEn, textSv = textSv)
                        viewModel.updateQuestion(updated)
                        editingQuestion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                ) {
                    Text("Tallenna", fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingQuestion = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Edit Landing Question Dialog
    editingLandingQuestion?.let { lq ->
        var textFi by remember { mutableStateOf(lq.textFi) }
        var optionsFi by remember { mutableStateOf(lq.optionsFi) }
        var textEn by remember { mutableStateOf(lq.textEn) }
        var optionsEn by remember { mutableStateOf(lq.optionsEn) }
        var textSv by remember { mutableStateOf(lq.textSv) }
        var optionsSv by remember { mutableStateOf(lq.optionsSv) }

        AlertDialog(
            onDismissRequest = { editingLandingQuestion = null },
            title = { Text("Muokkaa sivu 1 monivalintaa", fontSize = 20.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = textFi,
                        onValueChange = { textFi = it.take(100) },
                        label = { Text("Kysymys (FI) (${textFi.length}/100)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optionsFi,
                        onValueChange = { optionsFi = it.take(120) },
                        label = { Text("Vaihtoehdot pilkulla eroteltuna (FI) (${optionsFi.length}/120)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textEn,
                        onValueChange = { textEn = it.take(100) },
                        label = { Text("Question (EN) (${textEn.length}/100)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optionsEn,
                        onValueChange = { optionsEn = it.take(120) },
                        label = { Text("Options (EN) (${optionsEn.length}/120)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textSv,
                        onValueChange = { textSv = it.take(100) },
                        label = { Text("Fråga (SV) (${textSv.length}/100)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optionsSv,
                        onValueChange = { optionsSv = it.take(120) },
                        label = { Text("Alternativ (SV) (${optionsSv.length}/120)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = lq.copy(
                            textFi = textFi, optionsFi = optionsFi,
                            textEn = textEn, optionsEn = optionsEn,
                            textSv = textSv, optionsSv = optionsSv
                        )
                        viewModel.updateLandingQuestion(updated)
                        editingLandingQuestion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                ) {
                    Text("Tallenna", fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingLandingQuestion = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Delete / Archive Question Confirmation Dialog
    deletingQuestion?.let { q ->
        AlertDialog(
            onDismissRequest = { deletingQuestion = null },
            title = { Text("Arkistoidaanko kysymys?", fontSize = 20.sp) },
            text = { Text("Haluatko varmasti siirtää kysymyksen: \"${q.textFi}\" arkistoon? Voit palauttaa sen milloin tahansa takaisin kyselyyn.", fontSize = 16.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteQuestion(q)
                        deletingQuestion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Arkistoi", color = Color.White, fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingQuestion = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Delete / Archive Landing Question Confirmation Dialog
    deletingLandingQuestion?.let { lq ->
        AlertDialog(
            onDismissRequest = { deletingLandingQuestion = null },
            title = { Text("Arkistoidaanko monivalinta?", fontSize = 20.sp) },
            text = { Text("Haluatko varmasti siirtää sivu 1 monivalinnan: \"${lq.textFi}\" arkistoon?", fontSize = 16.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteLandingQuestion(lq)
                        deletingLandingQuestion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Arkistoi", color = Color.White, fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingLandingQuestion = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Permanent Delete Question Confirmation Dialog
    permanentDeletingQuestion?.let { q ->
        AlertDialog(
            onDismissRequest = { permanentDeletingQuestion = null },
            title = { Text("Poistetaanko kysymys lopullisesti?", fontSize = 20.sp) },
            text = { Text("Haluatko varmasti poistaa kysymyksen: \"${q.textFi}\" kokonaan tietokannasta? Tätä toimintoa ei voi peruuttaa.", fontSize = 16.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.permanentlyDeleteQuestion(q)
                        permanentDeletingQuestion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Poista lopullisesti", color = Color.White, fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { permanentDeletingQuestion = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Permanent Delete Landing Question Confirmation Dialog
    permanentDeletingLandingQuestion?.let { lq ->
        AlertDialog(
            onDismissRequest = { permanentDeletingLandingQuestion = null },
            title = { Text("Poistetaanko monivalinta lopullisesti?", fontSize = 20.sp) },
            text = { Text("Haluatko varmasti poistaa sivu 1 monivalinnan: \"${lq.textFi}\" kokonaan tietokannasta?", fontSize = 16.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.permanentlyDeleteLandingQuestion(lq)
                        permanentDeletingLandingQuestion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Poista lopullisesti", color = Color.White, fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { permanentDeletingLandingQuestion = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Add New Service Dialog
    if (showAddServiceDialog) {
        var textFi by remember { mutableStateOf("") }
        var textEn by remember { mutableStateOf("") }
        var textSv by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddServiceDialog = false },
            title = { Text("Lisää uusi palvelu (3 kieltä)", fontSize = 20.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = textFi,
                        onValueChange = { textFi = it.take(50) },
                        label = { Text("Suomi (FI) (${textFi.length}/50)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textEn,
                        onValueChange = { textEn = it.take(50) },
                        label = { Text("Englanti (EN) (${textEn.length}/50)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textSv,
                        onValueChange = { textSv = it.take(50) },
                        label = { Text("Ruotsi (SV) (${textSv.length}/50)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (textFi.isNotBlank()) {
                            viewModel.addServiceOption(
                                textFi = textFi.trim(),
                                textEn = textEn.trim().ifEmpty { textFi.trim() },
                                textSv = textSv.trim().ifEmpty { textFi.trim() }
                            )
                            showAddServiceDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                ) {
                    Text("Lisää", fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddServiceDialog = false }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Edit Service Dialog
    editingService?.let { s ->
        var textFi by remember { mutableStateOf(s.textFi) }
        var textEn by remember { mutableStateOf(s.textEn) }
        var textSv by remember { mutableStateOf(s.textSv) }

        AlertDialog(
            onDismissRequest = { editingService = null },
            title = { Text("Muokkaa palvelua (3 kieltä)", fontSize = 20.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = textFi,
                        onValueChange = { textFi = it.take(50) },
                        label = { Text("Suomi (FI) (${textFi.length}/50)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textEn,
                        onValueChange = { textEn = it.take(50) },
                        label = { Text("Englanti (EN) (${textEn.length}/50)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textSv,
                        onValueChange = { textSv = it.take(50) },
                        label = { Text("Ruotsi (SV) (${textSv.length}/50)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = s.copy(textFi = textFi, textEn = textEn, textSv = textSv)
                        viewModel.updateServiceOption(updated)
                        editingService = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                ) {
                    Text("Tallenna", fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingService = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Archive Service Confirmation Dialog (Soft Delete)
    deletingService?.let { s ->
        AlertDialog(
            onDismissRequest = { deletingService = null },
            title = { Text("Arkistoi palvelu?", fontSize = 20.sp) },
            text = { Text("Haluatko siirtää palvelun \"${s.textFi}\" arkistoon? Palvelu piilotetaan kyselystä, mutta se voidaan palauttaa myöhemmin.", fontSize = 16.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteServiceOption(s)
                        deletingService = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Arkistoi", color = Color.White, fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingService = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }

    // Permanent Delete Service Confirmation Dialog
    permanentDeletingService?.let { s ->
        AlertDialog(
            onDismissRequest = { permanentDeletingService = null },
            title = { Text("Poista palvelu lopullisesti?", fontSize = 20.sp) },
            text = { Text("Haluatko varmasti poistaa palvelun \"${s.textFi}\" kokonaan tietokannasta?", fontSize = 16.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.permanentlyDeleteServiceOption(s)
                        permanentDeletingService = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Poista lopullisesti", color = Color.White, fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { permanentDeletingService = null }) {
                    Text("Peruuta", fontSize = 16.sp)
                }
            }
        )
    }
}

private fun saveCsvToDownloads(context: Context, csvData: String): String? {
    return try {
        val fileName = "hymykyla_palautteet_${System.currentTimeMillis()}.csv"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { stream ->
                    stream.write(csvData.toByteArray())
                }
                "Lataukset / Downloads"
            } else null
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val file = File(downloadsDir, fileName)
            file.writeText(csvData)
            file.absolutePath
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun shareCsvFile(context: Context, csvData: String) {
    val file = File(context.cacheDir, "hymykyla_palautteet.csv")
    file.writeText(csvData)

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "HyMy-kylä Palauteraportti CSV")
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(Intent.createChooser(intent, "Jaa CSV-tiedosto"))
}

@Composable
private fun SidebarEditorSection(
    viewModel: FeedbackViewModel,
    scaleFactor: Float
) {
    var titleFi by remember { mutableStateOf(viewModel.getSidebarTitle("FI")) }
    var descFi by remember { mutableStateOf(viewModel.getSidebarDesc("FI")) }

    var titleEn by remember { mutableStateOf(viewModel.getSidebarTitle("EN")) }
    var descEn by remember { mutableStateOf(viewModel.getSidebarDesc("EN")) }

    var titleSv by remember { mutableStateOf(viewModel.getSidebarTitle("SV")) }
    var descSv by remember { mutableStateOf(viewModel.getSidebarDesc("SV")) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Muokkaa sivupalkin tekstejä (Title & Description)",
            fontSize = (20 * scaleFactor).sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height((4 * scaleFactor).dp))
        Text(
            text = "Voit mukauttaa oranssin sivupalkin otsikkoa ja kuvaustekstiä jokaiselle kielelle (FI, EN, SV). Tyhjät kentät palautuvat oletukseen.",
            color = Color.Gray,
            fontSize = (15 * scaleFactor).sp
        )

        Spacer(modifier = Modifier.height((16 * scaleFactor).dp))

        // FI Card
        SidebarLanguageCard(
            languageLabel = "Suomi (FI)",
            titleText = titleFi,
            descText = descFi,
            onTitleChange = { titleFi = it },
            onDescChange = { descFi = it },
            scaleFactor = scaleFactor,
            titleFieldLabel = "Sivupalkin otsikko (FI)",
            descFieldLabel = "Sivupalkin kuvausteksti (FI)"
        )

        Spacer(modifier = Modifier.height((12 * scaleFactor).dp))

        // EN Card
        SidebarLanguageCard(
            languageLabel = "English (EN)",
            titleText = titleEn,
            descText = descEn,
            onTitleChange = { titleEn = it },
            onDescChange = { descEn = it },
            scaleFactor = scaleFactor,
            titleFieldLabel = "Sidebar Title (EN)",
            descFieldLabel = "Sidebar Description (EN)"
        )

        Spacer(modifier = Modifier.height((12 * scaleFactor).dp))

        // SV Card
        SidebarLanguageCard(
            languageLabel = "Svenska (SV)",
            titleText = titleSv,
            descText = descSv,
            onTitleChange = { titleSv = it },
            onDescChange = { descSv = it },
            scaleFactor = scaleFactor,
            titleFieldLabel = "Sidoinlägg titel (SV)",
            descFieldLabel = "Sidoinlägg beskrivning (SV)"
        )

        Spacer(modifier = Modifier.height((20 * scaleFactor).dp))

        val maxTitleCap = 160
        val maxDescCap = 260
        val totalBudget = 380

        val isFiOver = titleFi.length > maxTitleCap || descFi.length > maxDescCap || (titleFi.length + descFi.length) > totalBudget
        val isEnOver = titleEn.length > maxTitleCap || descEn.length > maxDescCap || (titleEn.length + descEn.length) > totalBudget
        val isSvOver = titleSv.length > maxTitleCap || descSv.length > maxDescCap || (titleSv.length + descSv.length) > totalBudget
        val isAnyOverLimit = isFiOver || isEnOver || isSvOver

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            if (isAnyOverLimit) {
                Text(
                    text = "⚠️ Teksti ylittää sallitun pituuden! (Otsikko max 160, Kuvaus max 260, Yhteensä max 380)",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = (13 * scaleFactor).sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.resetSidebarTexts()
                        titleFi = viewModel.getSidebarTitle("FI")
                        descFi = viewModel.getSidebarDesc("FI")
                        titleEn = viewModel.getSidebarTitle("EN")
                        descEn = viewModel.getSidebarDesc("EN")
                        titleSv = viewModel.getSidebarTitle("SV")
                        descSv = viewModel.getSidebarDesc("SV")
                        Toast.makeText(context, "Oletustekstit palautettu!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.height((48 * scaleFactor).dp)
                ) {
                    Text("Palauta oletukset")
                }

                Spacer(modifier = Modifier.width((16 * scaleFactor).dp))

                Button(
                    onClick = {
                        viewModel.saveSidebarTexts(
                            titleFi = titleFi, descFi = descFi,
                            titleEn = titleEn, descEn = descEn,
                            titleSv = titleSv, descSv = descSv
                        )
                        Toast.makeText(context, "Sivupalkin tekstit tallennettu!", Toast.LENGTH_SHORT).show()
                    },
                    enabled = !isAnyOverLimit,
                    modifier = Modifier.height((48 * scaleFactor).dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MainOrange,
                        disabledContainerColor = Color.LightGray
                    )
                ) {
                    Text("Tallenna tekstit", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height((24 * scaleFactor).dp))
    }
}

@Composable
private fun Page4EditorSection(
    viewModel: FeedbackViewModel,
    scaleFactor: Float
) {
    var titleFi by remember { mutableStateOf(viewModel.getPage4Title("FI")) }
    var subFi by remember { mutableStateOf(viewModel.getPage4Subtitle("FI")) }
    var privFi by remember { mutableStateOf(viewModel.getPage4Privacy("FI")) }

    var titleEn by remember { mutableStateOf(viewModel.getPage4Title("EN")) }
    var subEn by remember { mutableStateOf(viewModel.getPage4Subtitle("EN")) }
    var privEn by remember { mutableStateOf(viewModel.getPage4Privacy("EN")) }

    var titleSv by remember { mutableStateOf(viewModel.getPage4Title("SV")) }
    var subSv by remember { mutableStateOf(viewModel.getPage4Subtitle("SV")) }
    var privSv by remember { mutableStateOf(viewModel.getPage4Privacy("SV")) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Muokkaa Sivun 4 (Avoin palaute) tekstejä",
            fontSize = (20 * scaleFactor).sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height((4 * scaleFactor).dp))
        Text(
            text = "Voit mukauttaa kyselyn 4. sivun otsikoita ja tietosuojalaatikon tekstejä eri kielille. Muutokset eivät vaikuta CSV-raportin sarakkeisiin (Aina \"Kommentti\").",
            color = Color.Gray,
            fontSize = (15 * scaleFactor).sp
        )

        Spacer(modifier = Modifier.height((16 * scaleFactor).dp))

        // CARD 1: Pääotsikko (Title)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding((16 * scaleFactor).dp)) {
                Text(
                    text = "1. Pääotsikko",
                    fontWeight = FontWeight.Bold,
                    fontSize = (17 * scaleFactor).sp,
                    color = MainOrange
                )
                Spacer(modifier = Modifier.height((10 * scaleFactor).dp))

                OutlinedTextField(
                    value = titleFi,
                    onValueChange = { titleFi = it.take(120) },
                    label = { Text("Suomi (FI)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text("${titleFi.length} / 120 merkkiä", color = Color.Gray) }
                )
                Spacer(modifier = Modifier.height((8 * scaleFactor).dp))

                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it.take(120) },
                    label = { Text("English (EN)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text("${titleEn.length} / 120 merkkiä", color = Color.Gray) }
                )
                Spacer(modifier = Modifier.height((8 * scaleFactor).dp))

                OutlinedTextField(
                    value = titleSv,
                    onValueChange = { titleSv = it.take(120) },
                    label = { Text("Svenska (SV)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text("${titleSv.length} / 120 merkkiä", color = Color.Gray) }
                )
            }
        }

        Spacer(modifier = Modifier.height((16 * scaleFactor).dp))

        // CARD 2: Alaotsikko (Subtitle)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding((16 * scaleFactor).dp)) {
                Text(
                    text = "2. Alaotsikko",
                    fontWeight = FontWeight.Bold,
                    fontSize = (17 * scaleFactor).sp,
                    color = MainOrange
                )
                Spacer(modifier = Modifier.height((10 * scaleFactor).dp))

                OutlinedTextField(
                    value = subFi,
                    onValueChange = { subFi = it.take(150) },
                    label = { Text("Suomi (FI)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text("${subFi.length} / 150 merkkiä", color = Color.Gray) }
                )
                Spacer(modifier = Modifier.height((8 * scaleFactor).dp))

                OutlinedTextField(
                    value = subEn,
                    onValueChange = { subEn = it.take(150) },
                    label = { Text("English (EN)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text("${subEn.length} / 150 merkkiä", color = Color.Gray) }
                )
                Spacer(modifier = Modifier.height((8 * scaleFactor).dp))

                OutlinedTextField(
                    value = subSv,
                    onValueChange = { subSv = it.take(150) },
                    label = { Text("Svenska (SV)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text("${subSv.length} / 150 merkkiä", color = Color.Gray) }
                )
            }
        }

        Spacer(modifier = Modifier.height((16 * scaleFactor).dp))

        // CARD 3: Tietosuojamuistutus (Privacy Warning)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding((16 * scaleFactor).dp)) {
                Text(
                    text = "3. Tietosuojamuistutus",
                    fontWeight = FontWeight.Bold,
                    fontSize = (17 * scaleFactor).sp,
                    color = MainOrange
                )
                Spacer(modifier = Modifier.height((10 * scaleFactor).dp))

                OutlinedTextField(
                    value = privFi,
                    onValueChange = { privFi = it.take(250) },
                    label = { Text("Suomi (FI)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    supportingText = { Text("${privFi.length} / 250 merkkiä", color = Color.Gray) }
                )
                Spacer(modifier = Modifier.height((8 * scaleFactor).dp))

                OutlinedTextField(
                    value = privEn,
                    onValueChange = { privEn = it.take(250) },
                    label = { Text("English (EN)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    supportingText = { Text("${privEn.length} / 250 merkkiä", color = Color.Gray) }
                )
                Spacer(modifier = Modifier.height((8 * scaleFactor).dp))

                OutlinedTextField(
                    value = privSv,
                    onValueChange = { privSv = it.take(250) },
                    label = { Text("Svenska (SV)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    supportingText = { Text("${privSv.length} / 250 merkkiä", color = Color.Gray) }
                )
            }
        }

        Spacer(modifier = Modifier.height((20 * scaleFactor).dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    viewModel.resetPage4Texts()
                    titleFi = viewModel.getPage4Title("FI")
                    subFi = viewModel.getPage4Subtitle("FI")
                    privFi = viewModel.getPage4Privacy("FI")
                    titleEn = viewModel.getPage4Title("EN")
                    subEn = viewModel.getPage4Subtitle("EN")
                    privEn = viewModel.getPage4Privacy("EN")
                    titleSv = viewModel.getPage4Title("SV")
                    subSv = viewModel.getPage4Subtitle("SV")
                    privSv = viewModel.getPage4Privacy("SV")
                    Toast.makeText(context, "Sivun 4 oletustekstit palautettu!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.height((48 * scaleFactor).dp)
            ) {
                Text("Palauta sivu 4 oletukset")
            }

            Spacer(modifier = Modifier.width((16 * scaleFactor).dp))

            Button(
                onClick = {
                    viewModel.savePage4Texts(
                        titleFi = titleFi, subFi = subFi, privFi = privFi,
                        titleEn = titleEn, subEn = subEn, privEn = privEn,
                        titleSv = titleSv, subSv = subSv, privSv = privSv
                    )
                    Toast.makeText(context, "Sivun 4 tekstit tallennettu!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.height((48 * scaleFactor).dp),
                colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
            ) {
                Text("Tallenna sivu 4 tekstit", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height((24 * scaleFactor).dp))
    }
}

@Composable
private fun SidebarLanguageCard(
    languageLabel: String,
    titleText: String,
    descText: String,
    onTitleChange: (String) -> Unit,
    onDescChange: (String) -> Unit,
    scaleFactor: Float,
    titleFieldLabel: String,
    descFieldLabel: String
) {
    val totalBudget = 380
    val maxTitleCap = 160
    val maxDescCap = 260

    val maxTitleLen = (totalBudget - descText.length).coerceIn(0, maxTitleCap)
    val maxDescLen = (totalBudget - titleText.length).coerceIn(0, maxDescCap)
    val currentTotal = titleText.length + descText.length
    val isOverLimit = currentTotal > totalBudget || titleText.length > maxTitleCap || descText.length > maxDescCap

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isOverLimit) Color(0xFFFFF0F0) else Color.White
        ),
        border = if (isOverLimit) BorderStroke(1.dp, MaterialTheme.colorScheme.error) else null
    ) {
        Column(modifier = Modifier.padding((16 * scaleFactor).dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = languageLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = (18 * scaleFactor).sp,
                    color = MainOrange
                )
                Text(
                    text = if (isOverLimit) "⚠️ Ylikoko: $currentTotal / $totalBudget merkkiä" else "Yhteensä: $currentTotal / $totalBudget merkkiä",
                    fontSize = (13 * scaleFactor).sp,
                    color = if (isOverLimit) MaterialTheme.colorScheme.error else Color.Gray,
                    fontWeight = if (isOverLimit) FontWeight.Bold else FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height((8 * scaleFactor).dp))

            // Title Field
            OutlinedTextField(
                value = titleText,
                onValueChange = { newText ->
                    if (newText.length <= maxTitleLen) {
                        onTitleChange(newText)
                    } else {
                        onTitleChange(newText.take(maxTitleLen))
                    }
                },
                label = { Text(titleFieldLabel) },
                isError = isOverLimit,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, end = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                val titleRemaining = maxTitleLen - titleText.length
                Text(
                    text = if (titleRemaining < 0) "${titleText.length} / $maxTitleLen (Max $maxTitleCap)" else "${titleText.length} / $maxTitleLen merkkiä (Jäljellä: $titleRemaining)",
                    fontSize = (12 * scaleFactor).sp,
                    color = if (titleRemaining < 0 || titleText.length > maxTitleCap) MaterialTheme.colorScheme.error else Color.Gray
                )
            }

            Spacer(modifier = Modifier.height((10 * scaleFactor).dp))

            // Desc Field
            OutlinedTextField(
                value = descText,
                onValueChange = { newText ->
                    if (newText.length <= maxDescLen) {
                        onDescChange(newText)
                    } else {
                        onDescChange(newText.take(maxDescLen))
                    }
                },
                label = { Text(descFieldLabel) },
                isError = isOverLimit,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isOverLimit) {
                    TextButton(
                        onClick = {
                            val newTitle = titleText.take(160)
                            val newDesc = descText.take(220)
                            onTitleChange(newTitle)
                            onDescChange(newDesc)
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Karsi sallittuun pituuteen (160 + 220)", fontSize = (12 * scaleFactor).sp, color = MainOrange)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                val descRemaining = maxDescLen - descText.length
                Text(
                    text = if (descRemaining < 0) "${descText.length} / $maxDescLen (Max $maxDescCap)" else "${descText.length} / $maxDescLen merkkiä (Jäljellä: $descRemaining)",
                    fontSize = (12 * scaleFactor).sp,
                    color = if (descRemaining < 0 || descText.length > maxDescCap) MaterialTheme.colorScheme.error else Color.Gray
                )
            }
        }
    }
}
