package com.wooseong.surgefeed.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wooseong.surgefeed.R
import com.wooseong.surgefeed.data.SurgeTicker
import com.wooseong.surgefeed.ui.theme.MutedGray
import com.wooseong.surgefeed.ui.theme.WarningAmber
import com.wooseong.surgefeed.ui.theme.changeColor

/**
 * 종목 상세 화면. 피드 카드에서 넘어온다.
 * 점수 근거(u_why), 촉매·경고 전문, 점수·거래량 수치를 전부 보여준다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    item: SurgeTicker?,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item?.ticker ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { paddingValues ->
        if (item == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
            ) {
                Text(
                    text = stringResource(R.string.not_found),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            // 종목명·현재가·등락률.
            Text(
                text = item.name,
                color = MutedGray,
                fontSize = 15.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatPrice(item.price),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = formatPctChange(item.pct_change),
                color = changeColor(item.pct_change),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(16.dp))

            // 점수·거래량 수치.
            DetailRow(
                label = stringResource(R.string.score_label),
                value = "${formatScore(item.u_score)}  (${stringResource(R.string.grade_label)} ${item.u_grade})",
            )
            DetailRow(
                label = stringResource(R.string.volume_surge_label),
                value = formatMultiple(item.u_vsr),
            )
            DetailRow(
                label = stringResource(R.string.proj_label),
                value = "${formatProjPercent(item.u_proj)}  (${formatMultiple(item.u_proj)})",
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(16.dp))

            // 점수 근거.
            SectionTitle(stringResource(R.string.why_label))
            Text(
                text = item.u_why.ifBlank { "—" },
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 촉매 전문.
            SectionTitle(stringResource(R.string.catalyst_label))
            Text(
                text = item.catalyst.ifBlank { "—" },
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 경고 전문.
            if (item.u_warn.isNotBlank()) {
                SectionTitle(stringResource(R.string.warn_label))
                Text(
                    text = item.u_warn,
                    color = WarningAmber,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.detail_disclaimer),
                color = MutedGray,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Text(
            text = label,
            color = MutedGray,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = MutedGray,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
    )
    Spacer(modifier = Modifier.height(6.dp))
}
