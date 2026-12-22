@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.eynnzerr.telemetrycleaner.ui.support

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eynnzerr.telemetrycleaner.R
import com.eynnzerr.telemetrycleaner.ui.components.SecondaryListScreen
import com.eynnzerr.telemetrycleaner.ui.components.segmentedContainerColor

@Composable
internal fun SupportScreen(onBack: () -> Unit, onOpenQqGroup: () -> Unit, onCopyQqGroup: () -> Unit) {
    SecondaryListScreen(title = R.string.support_title, onBack = onBack) {
        item(key = "donate") {
            Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = segmentedContainerColor()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.support_heading), style = MaterialTheme.typography.titleLargeEmphasized)
                    Text(stringResource(R.string.support_body), style = MaterialTheme.typography.bodyMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Image(painterResource(R.drawable.donate_alipay), stringResource(R.string.support_alipay), Modifier.fillMaxWidth().aspectRatio(2f / 3f), contentScale = ContentScale.FillBounds)
                            Text(stringResource(R.string.support_alipay), style = MaterialTheme.typography.titleMediumEmphasized)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Image(painterResource(R.drawable.donate_wechat), stringResource(R.string.support_wechat), Modifier.fillMaxWidth().aspectRatio(2f / 3f), contentScale = ContentScale.FillBounds)
                            Text(stringResource(R.string.support_wechat), style = MaterialTheme.typography.titleMediumEmphasized)
                        }
                    }
                }
            }
        }
        item(key = "qq") {
            Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = segmentedContainerColor()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.qq_group_title), style = MaterialTheme.typography.titleLargeEmphasized)
                    Text(stringResource(R.string.qq_group_body), style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onOpenQqGroup) { Text(stringResource(R.string.qq_group_open)) }
                        OutlinedButton(onClick = onCopyQqGroup) { Text(stringResource(R.string.qq_group_copy)) }
                    }
                }
            }
        }
    }
}
