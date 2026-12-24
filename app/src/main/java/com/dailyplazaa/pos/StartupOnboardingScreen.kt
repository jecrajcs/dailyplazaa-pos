package com.dailyplazaa.pos

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import com.dailyplazaa.pos.core.designsystem.theme.NotoDevanagariFontFamily
import com.dailyplazaa.pos.core.designsystem.theme.InterFontFamily
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.platform.locale.LocaleHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Brief branded launch splash shown on cold start.
 */
@Composable
fun StartupSplashScreen(onFinished: () -> Unit) {
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        textAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
        delay(850L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .clickable(onClick = onFinished)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_splash_dp_logo),
                contentDescription = stringResource(DesignR.string.app_name),
                modifier = Modifier.size(120.dp),
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.alpha(textAlpha.value),
            ) {
                Text(
                    text = stringResource(DesignR.string.app_name),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(DesignR.string.startup_splash_tagline),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private data class FlashIntroSlide(
    val icon: ImageVector,
    val titleRes: Int,
    val subtitleRes: Int,
    val isInfoTone: Boolean,
)

/**
 * First-launch onboarding: 3 concise flash slides followed by a clear
 * Language selector (Hindi default, switchable to English anytime).
 */
@Composable
fun StartupOnboardingScreen(
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit,
    onComplete: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val scope = rememberCoroutineScope()
    val slides = remember {
        listOf(
            FlashIntroSlide(
                icon = PosIcons.Receipt,
                titleRes = DesignR.string.startup_slide1_title,
                subtitleRes = DesignR.string.startup_slide1_desc,
                isInfoTone = false,
            ),
            FlashIntroSlide(
                icon = PosIcons.BookOpen,
                titleRes = DesignR.string.startup_slide2_title,
                subtitleRes = DesignR.string.startup_slide2_desc,
                isInfoTone = true,
            ),
            FlashIntroSlide(
                icon = PosIcons.PieChart,
                titleRes = DesignR.string.startup_slide3_title,
                subtitleRes = DesignR.string.startup_slide3_desc,
                isInfoTone = false,
            ),
        )
    }
    val totalPages = slides.size + 1 // 3 flash slides + 1 language picker page
    val pagerState = rememberPagerState(pageCount = { totalPages })
    val isLastPage = pagerState.currentPage == totalPages - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Skip row (jumps straight to Language Picker)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(DesignR.string.app_name),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
            if (!isLastPage && pagerState.currentPage > 0) {
                TextButton(
                    onClick = onComplete,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.startup_skip),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Icon(
                            imageVector = PosIcons.ArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }

        // Swipeable pages
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { page ->
            if (page > 0) {
                val slide = slides[page - 1]
                val iconBg = if (slide.isInfoTone) ext.infoContainer else MaterialTheme.colorScheme.primaryContainer
                val iconTint = if (slide.isInfoTone) ext.info else MaterialTheme.colorScheme.primary
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = iconBg,
                        modifier = Modifier.size(116.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = slide.icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(54.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = stringResource(slide.titleRes),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(slide.subtitleRes),
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                // Final page: Language selection (Hindi default)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(84.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(fontFamily = NotoDevanagariFontFamily, fontWeight = FontWeight.ExtraBold)) {
                                        append("अ")
                                    }
                                    withStyle(SpanStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.ExtraBold)) {
                                        append("/A")
                                    }
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(DesignR.string.startup_lang_title),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(DesignR.string.startup_lang_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    LanguageChoiceCard(
                        title = "हिंदी",
                        titleFontFamily = NotoDevanagariFontFamily,
                        subtitle = stringResource(DesignR.string.startup_lang_hindi_sub),
                        selected = selectedLanguage == LocaleHelper.LANG_HINDI,
                        onClick = { onSelectLanguage(LocaleHelper.LANG_HINDI) },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LanguageChoiceCard(
                        title = "English",
                        titleFontFamily = InterFontFamily,
                        subtitle = stringResource(DesignR.string.startup_lang_english_sub),
                        selected = selectedLanguage == LocaleHelper.LANG_ENGLISH,
                        onClick = { onSelectLanguage(LocaleHelper.LANG_ENGLISH) },
                    )
                }
            }
        }

        // Bottom pager dots + CTA
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(totalPages) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                            )
                            .then(Modifier.size(width = if (active) 24.dp else 8.dp, height = 8.dp)),
                    )
                }
            }
            Button(
                onClick = {
                    if (!isLastPage) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onComplete()
                    }
                },
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            if (isLastPage) DesignR.string.startup_start_cta else DesignR.string.startup_next,
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Icon(
                        imageVector = PosIcons.ArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageChoiceCard(
    title: String,
    titleFontFamily: androidx.compose.ui.text.font.FontFamily,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = titleFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                border = if (selected) null else BorderStroke(1.5.dp, ext.onSurfaceMuted),
                modifier = Modifier.size(22.dp),
            ) {
                if (selected) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                        )
                    }
                }
            }
        }
    }
}
