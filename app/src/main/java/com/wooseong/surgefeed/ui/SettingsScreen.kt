package com.wooseong.surgefeed.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wooseong.surgefeed.R
import com.wooseong.surgefeed.data.DataSource
import com.wooseong.surgefeed.ui.theme.MutedGray
import com.wooseong.surgefeed.ui.theme.UpRed

/**
 * 설정 화면. 원격 JSON URL을 입력해 스캔 JSON을 호스팅한 곳에서 가져올 수 있다.
 * URL이 비어 있으면 번들 스냅샷만 쓴다. 가져오기 실패 시 번들로 자동 폴백한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: FeedViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val savedUrl = (uiState as? FeedUiState.Ready)?.remoteUrl.orEmpty()

    // onClick 같은 비컴포즈 콜백에서도 쓰려고 문자열을 미리 읽어 둔다.
    val invalidUrlText = stringResource(R.string.settings_url_invalid)
    val savedText = stringResource(R.string.settings_saved)
    val resetDoneText = stringResource(R.string.settings_reset_done)

    var urlText by remember(savedUrl) { mutableStateOf(savedUrl) }
    var errorText by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_url_title),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 16.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.settings_url_body),
                color = MutedGray,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = urlText,
                onValueChange = {
                    urlText = it
                    errorText = ""
                    savedMessage = ""
                },
                label = { Text(stringResource(R.string.settings_url_title)) },
                placeholder = { Text(stringResource(R.string.settings_url_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (errorText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = errorText, color = UpRed, fontSize = 13.sp)
            }
            if (savedMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = savedMessage, color = MutedGray, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val trimmed = urlText.trim()
                    if (trimmed.isNotEmpty() &&
                        !trimmed.startsWith("http://") &&
                        !trimmed.startsWith("https://")
                    ) {
                        errorText = invalidUrlText
                        return@Button
                    }
                    viewModel.saveRemoteUrl(trimmed)
                    savedMessage = savedText
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_save))
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    urlText = ""
                    errorText = ""
                    viewModel.clearRemoteUrl()
                    savedMessage = resetDoneText
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_reset))
            }

            Spacer(modifier = Modifier.height(24.dp))
            val currentSource = (uiState as? FeedUiState.Ready)
            if (currentSource != null) {
                Text(
                    text = if (currentSource.source == DataSource.REMOTE) {
                        stringResource(R.string.settings_current_remote, currentSource.remoteUrl)
                    } else {
                        stringResource(R.string.settings_current_bundled)
                    },
                    color = MutedGray,
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = stringResource(R.string.settings_note),
                color = MutedGray,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
        }
    }
}
