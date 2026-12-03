package com.wooseong.surgefeed.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wooseong.surgefeed.R
import com.wooseong.surgefeed.data.DataSource
import com.wooseong.surgefeed.data.SurgeTicker
import com.wooseong.surgefeed.ui.theme.BadgeGray
import com.wooseong.surgefeed.ui.theme.CardDarkAlt
import com.wooseong.surgefeed.ui.theme.MutedGray
import com.wooseong.surgefeed.ui.theme.UpRed
import com.wooseong.surgefeed.ui.theme.WarningAmber
import com.wooseong.surgefeed.ui.theme.changeColor

/**
 * 메인 피드 화면. 틱톡처럼 위로 넘겨 읽는 급등주 카드 피드.
 * 한 화면에 한 종목, 점수 높은 순으로 정렬된다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: FeedViewModel,
    onCardClick: (ticker: String) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.feed_title), fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            when (val state = uiState) {
                FeedUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = UpRed)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.loading),
                                color = MutedGray,
                            )
                        }
                    }
                }

                is FeedUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.load_failed),
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            color = MutedGray,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.refresh() }) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }

                is FeedUiState.Ready -> {
                    FeedContent(
                        state = state,
                        onCardClick = onCardClick,
                        onRefreshClick = { viewModel.refresh() },
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedContent(
    state: FeedUiState.Ready,
    onCardClick: (ticker: String) -> Unit,
    onRefreshClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 데이터 기준일 + 출처 표시.
        DataBasisBar(state = state)
        if (state.items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.empty_title),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.empty_body),
                    color = MutedGray,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRefreshClick) {
                    Text(stringResource(R.string.refresh))
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { state.items.size })
            Box(modifier = Modifier.fillMaxSize()) {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val item = state.items[page]
                    SurgeCard(
                        rank = page + 1,
                        item = item,
                        onClick = { onCardClick(item.ticker) },
                    )
                }
                // 현재 위치 표시 (예: 3 / 17).
                Text(
                    text = stringResource(
                        R.string.page_of,
                        pagerState.currentPage + 1,
                        state.items.size,
                    ),
                    color = MutedGray,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun DataBasisBar(state: FeedUiState.Ready) {
    val basis = if (state.scanDate.isNotBlank()) {
        stringResource(R.string.data_basis, state.scanDate)
    } else {
        stringResource(R.string.data_basis_unknown)
    }
    val sourceText = when {
        state.remoteFailed -> stringResource(R.string.source_remote_fallback)
        state.source == DataSource.REMOTE -> stringResource(R.string.source_remote)
        else -> stringResource(R.string.source_bundled)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = basis, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp)
            Text(
                text = stringResource(R.string.item_count, state.items.size),
                color = MutedGray,
                fontSize = 13.sp,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = sourceText,
                color = if (state.remoteFailed) WarningAmber else MutedGray,
                fontSize = 12.sp,
            )
            if (state.regime.isNotBlank()) {
                Text(
                    text = stringResource(R.string.regime_label, state.regime),
                    color = MutedGray,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

/** 급등주 카드 1장. 화면을 꽉 채운다. 누르면 상세 화면으로 이동한다. */
@Composable
private fun SurgeCard(
    rank: Int,
    item: SurgeTicker,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDarkAlt),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 상단: 순위 + 등급 배지.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "#$rank",
                    color = MutedGray,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                GradeBadge(grade = item.u_grade)
            }

            // 중단: 티커·종목명·현재가·등락률.
            Column {
                Text(
                    text = item.ticker,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.name,
                    color = MutedGray,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = formatPrice(item.price),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = formatPctChange(item.pct_change),
                    color = changeColor(item.pct_change),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            // 하단: 점수·거래량·촉매·경고.
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    StatBlock(
                        label = stringResource(R.string.score_label),
                        value = formatScore(item.u_score),
                    )
                    StatBlock(
                        label = stringResource(R.string.volume_surge_label),
                        value = formatMultiple(item.u_vsr),
                    )
                    StatBlock(
                        label = stringResource(R.string.proj_label),
                        value = formatProjPercent(item.u_proj),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (item.catalyst.isNotBlank() && item.catalyst != "—") {
                    Text(
                        text = "${stringResource(R.string.catalyst_label)}: ${item.catalyst}",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (item.u_warn.isNotBlank()) {
                    Text(
                        text = "⚠ ${item.u_warn}",
                        color = WarningAmber,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = stringResource(R.string.tap_for_detail),
                    color = MutedGray,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column {
        Text(text = label, color = MutedGray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** 등급 배지. B는 빨강 배경, 그 외는 카드보다 한 단계 밝은 회색 배경. */
@Composable
private fun GradeBadge(grade: String) {
    val (bg, fg) = when (grade) {
        "B" -> UpRed to MaterialTheme.colorScheme.onPrimary
        "C" -> BadgeGray to MaterialTheme.colorScheme.onBackground
        else -> BadgeGray to MutedGray
    }
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
    ) {
        Text(
            text = grade,
            color = fg,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
