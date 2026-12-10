package com.example.hymykyl_minno.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hymykyl_minno.ui.components.FeedbackLayout
import com.example.hymykyl_minno.ui.components.LanguageSelector
import com.example.hymykyl_minno.ui.components.SmileyRatingBar
import com.example.hymykyl_minno.ui.localization.AppStrings
import com.example.hymykyl_minno.ui.theme.MainOrange
import com.example.hymykyl_minno.ui.theme.TextDark
import com.example.hymykyl_minno.ui.viewmodel.AppViewModelProvider
import com.example.hymykyl_minno.ui.viewmodel.FeedbackViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NpsScreen(
    onNext: () -> Unit,
    onAdminAccess: () -> Unit = {},
    viewModel: FeedbackViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val lang = uiState.selectedLanguage
    val landingQuestions by viewModel.activeLandingQuestions.collectAsState()

    FeedbackLayout(
        selectedLanguage = lang,
        onAdminAccessRequested = onAdminAccess,
        customTitle = viewModel.getSidebarTitle(lang),
        customDesc = viewModel.getSidebarDesc(lang)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val scaleFactor = (maxWidth / 1280.dp).coerceIn(0.85f, 1.55f)

            val titleFontSize = (36 * scaleFactor).sp
            val titleLineHeight = (44 * scaleFactor).sp
            val stepFontSize = (20 * scaleFactor).sp
            val navButtonHeight = (64 * scaleFactor).dp
            val navButtonWidth = (180 * scaleFactor).dp
            val navFontSize = (22 * scaleFactor).sp
            val scaleLabelSize = (22 * scaleFactor).sp
            val sidePadding = (36 * scaleFactor).dp
            val topPadding = (28 * scaleFactor).dp
            val bottomPadding = (24 * scaleFactor).dp
            val choiceButtonHeight = (56 * scaleFactor).dp
            val choiceFontSize = (20 * scaleFactor).sp

            val hasFreeform = landingQuestions.isNotEmpty()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = sidePadding, end = sidePadding, top = topPadding, bottom = bottomPadding)
            ) {
                // Header with language and progress (fixed at top)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = AppStrings.stepIndicator(1, lang), color = Color.DarkGray, fontSize = stepFontSize, fontWeight = FontWeight.SemiBold)
                    LanguageSelector(
                        selectedLanguage = lang,
                        onLanguageSelected = { viewModel.updateLanguage(it) },
                        fontSize = stepFontSize
                    )
                }

                // Main Outer Layout (Weight 1f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    // Upper Spacer: Equal 1.0f weight centers smileys bar as main hero actor
                    Spacer(modifier = Modifier.weight(1.0f))

                    // 1. NPS Headline Question & Smileys Bar (Upper-Middle Area)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = AppStrings.npsTitle(lang),
                            fontSize = titleFontSize,
                            lineHeight = titleLineHeight,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height((24 * scaleFactor).dp))

                        SmileyRatingBar(
                            selectedRating = uiState.npsRating,
                            onRatingSelected = { viewModel.updateNpsRating(it) }
                        )

                        Spacer(modifier = Modifier.height((14 * scaleFactor).dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = AppStrings.npsNotAtAll(lang), color = Color.Black, fontSize = scaleLabelSize, fontWeight = FontWeight.Bold)
                            Text(text = AppStrings.npsExtremelyLikely(lang), color = Color.Black, fontSize = scaleLabelSize, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Flexible Middle Spacer: Absorbs all extra vertical space and pins Freeform Questions to the bottom!
                    Spacer(modifier = Modifier.weight(1.0f))

                    // 2. Optional Freeform Demographic Questions (PINNED to the bottom, slightly above Jatka)
                    if (hasFreeform) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = (8 * scaleFactor).dp),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy((12 * scaleFactor).dp)
                        ) {
                            landingQuestions.take(3).forEach { lq ->
                                val rawQText = when (lang) {
                                    "EN" -> lq.textEn.ifEmpty { lq.textFi }
                                    "SV" -> lq.textSv.ifEmpty { lq.textFi }
                                    else -> lq.textFi
                                }
                                val qText = rawQText.take(100)

                                val rawOptions = when (lang) {
                                    "EN" -> lq.optionsEn.ifEmpty { lq.optionsFi }
                                    "SV" -> lq.optionsSv.ifEmpty { lq.optionsFi }
                                    else -> lq.optionsFi
                                }
                                val optionsList = rawOptions.split(",")
                                    .map { it.trim().take(35) }
                                    .filter { it.isNotEmpty() }
                                    .take(5)
                                val currentSelected = uiState.landingAnswers[lq.id]

                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = qText,
                                        fontSize = (20 * scaleFactor).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                    Spacer(modifier = Modifier.height((6 * scaleFactor).dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy((10 * scaleFactor).dp),
                                        verticalArrangement = Arrangement.spacedBy((6 * scaleFactor).dp)
                                    ) {
                                        optionsList.forEach { option ->
                                            val isSelected = currentSelected == option
                                            Button(
                                                onClick = { viewModel.updateLandingAnswer(lq.id, option) },
                                                modifier = Modifier.height(choiceButtonHeight),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isSelected) MainOrange else Color.White,
                                                    contentColor = if (isSelected) Color.White else TextDark
                                                ),
                                                border = BorderStroke(
                                                    (2 * scaleFactor).dp,
                                                    if (isSelected) MainOrange else Color.LightGray
                                                ),
                                                contentPadding = PaddingValues(horizontal = (18 * scaleFactor).dp, vertical = (10 * scaleFactor).dp)
                                            ) {
                                                Text(
                                                    text = option,
                                                    fontSize = choiceFontSize,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height((8 * scaleFactor).dp))

                // Bottom Navigation Row
                Button(
                    onClick = onNext,
                    enabled = uiState.npsRating > 0,
                    modifier = Modifier
                        .align(Alignment.End)
                        .height(navButtonHeight)
                        .width(navButtonWidth),
                    colors = ButtonDefaults.buttonColors(containerColor = MainOrange)
                ) {
                    Text(text = AppStrings.btnNext(lang), fontSize = navFontSize, color = Color.White)
                }
            }
        }
    }
}
