@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)

package com.eynnzerr.telemetrycleaner.ui.packages

import android.text.Annotation
import android.text.Spanned
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eynnzerr.telemetrycleaner.R
import com.eynnzerr.telemetrycleaner.data.CustomPackagePreview
import com.eynnzerr.telemetrycleaner.data.PackageEntry
import com.eynnzerr.telemetrycleaner.feature.packages.AddCustomPackageStatus
import com.eynnzerr.telemetrycleaner.ui.components.ExpressiveButton
import com.eynnzerr.telemetrycleaner.ui.components.PackageInfoCard
import com.eynnzerr.telemetrycleaner.ui.components.PackageNameText
import com.eynnzerr.telemetrycleaner.ui.components.StatusBadge
import com.eynnzerr.telemetrycleaner.ui.components.StatusTone
import com.eynnzerr.telemetrycleaner.ui.components.label
import com.eynnzerr.telemetrycleaner.ui.components.segmentedContainerColor

/** Links the annotated feedback email address to the user's mail app. */
@Composable
internal fun PackageDirectoryFeedback(onOpenFeedback: () -> Unit) {
    val feedback = LocalResources.current.getText(R.string.package_directory_feedback)
    val linkStyle = TextLinkStyles(
        style = SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline),
    )
    Text(
        text = buildAnnotatedString {
            append(feedback.toString())
            if (feedback is Spanned) {
                feedback.getSpans(0, feedback.length, Annotation::class.java)
                    .firstOrNull { it.key == "link" && it.value == "issues" }
                    ?.let { span ->
                        addLink(
                            LinkAnnotation.Clickable(tag = "issues", styles = linkStyle) { onOpenFeedback() },
                            feedback.getSpanStart(span),
                            feedback.getSpanEnd(span),
                        )
                    }
            }
        },
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Shows one package identity and its carriers as tonal badges inside a segmented card. */
@Composable
internal fun PackageDirectoryEntry(
    entry: PackageEntry,
    shape: Shape = MaterialTheme.shapes.large,
) {
    PackageInfoCard(shape = shape) {
        Text(entry.displayName, style = MaterialTheme.typography.titleMediumEmphasized)
        PackageNameText(entry.packageName)
        if (entry.carriers.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                entry.carriers.forEach { carrier ->
                    StatusBadge(stringResource(carrier.label()), StatusTone.PRIMARY)
                }
            }
        }
    }
}

/** Displays one user-added custom test package in the directory with a one-tap remove action. */
@Composable
internal fun CustomDirectoryEntry(
    packageName: String,
    shape: Shape = MaterialTheme.shapes.large,
    onRemove: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = segmentedContainerColor(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = packageName,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface,
            )
            IconButton(
                onClick = onRemove,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = stringResource(R.string.remove_from_directory),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/** Shows the identity returned by the device directly below the checked name. */
@Composable
private fun DetectedAppCard(preview: CustomPackagePreview) {
    PackageInfoCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (preview.icon != null) {
                Image(
                    bitmap = preview.icon.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_settings_directory),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (preview.entry.displayName != preview.entry.packageName) {
                    Text(
                        text = preview.entry.displayName,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                PackageNameText(preview.entry.packageName)
            }
        }
    }
}

/** Checks the entered name first and offers Add only after displaying the matching app. */
@Composable
internal fun AddCustomPackageDialog(
    input: String,
    status: AddCustomPackageStatus,
    onInputChange: (String) -> Unit,
    onCheck: () -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit,
) {
    val verifying = status is AddCustomPackageStatus.Verifying
    val found = status as? AddCustomPackageStatus.Found
    val busy = verifying || found?.saving == true
    val keyboard = LocalSoftwareKeyboardController.current
    val check = {
        keyboard?.hide()
        onCheck()
    }
    val errorMessage = when (status) {
        AddCustomPackageStatus.Idle,
        AddCustomPackageStatus.Verifying,
        AddCustomPackageStatus.NotFound,
        is AddCustomPackageStatus.Found,
        -> null
        AddCustomPackageStatus.InvalidFormat -> stringResource(R.string.custom_package_invalid_format)
        AddCustomPackageStatus.CriticalPackage -> stringResource(R.string.custom_package_critical_protected)
        AddCustomPackageStatus.AlreadyBundled -> stringResource(R.string.custom_package_already_bundled)
        AddCustomPackageStatus.AlreadyAdded -> stringResource(R.string.custom_package_already_added)
        AddCustomPackageStatus.NeedsConnection -> stringResource(R.string.custom_package_needs_connection)
        AddCustomPackageStatus.LookupFailed -> stringResource(R.string.custom_package_lookup_failed)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
        title = { Text(stringResource(R.string.custom_package_add_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = found?.saving != true,
                    label = { Text(stringResource(R.string.custom_package_input_label)) },
                    placeholder = { Text(stringResource(R.string.custom_package_input_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Ascii,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (!busy && found == null && input.isNotBlank()) check() else defaultKeyboardAction(ImeAction.Done)
                        },
                    ),
                    isError = errorMessage != null,
                    supportingText = when {
                        verifying -> {
                            { Text(stringResource(R.string.custom_package_verifying)) }
                        }
                        errorMessage != null -> {
                            { Text(errorMessage) }
                        }
                        else -> null
                    },
                )
                if (found != null) {
                    DetectedAppCard(found.preview)
                } else if (status == AddCustomPackageStatus.NotFound) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.custom_package_not_found),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = if (found == null) check else onAdd,
                enabled = !busy && input.isNotBlank(),
                shapes = ButtonDefaults.shapes(),
            ) {
                if (busy) {
                    LoadingIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(stringResource(if (found == null) R.string.custom_package_check else R.string.custom_package_add_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

/**
 * Voluntary, consent-first report of this device's system apps, sent through the user's own
 * mail app so they can review the exact content before anything leaves the phone.
 */
@Composable
internal fun PackageDirectoryReport(onReportSystemApps: () -> Unit) {
    var showConsent by remember { mutableStateOf(false) }
    if (showConsent) {
        AlertDialog(
            onDismissRequest = { showConsent = false },
            title = { Text(stringResource(R.string.report_system_apps_title)) },
            text = { Text(stringResource(R.string.report_system_apps_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showConsent = false
                    onReportSystemApps()
                }) { Text(stringResource(R.string.report_system_apps_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showConsent = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = segmentedContainerColor(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.report_system_apps_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ExpressiveButton(label = R.string.report_system_apps_action) { showConsent = true }
        }
    }
}


@Composable
internal fun PackageDirectoryQqGroup(onOpenQqGroup: () -> Unit, onCopyQqGroup: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = segmentedContainerColor(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.qq_group_title), style = MaterialTheme.typography.titleMediumEmphasized)
            Text(stringResource(R.string.qq_group_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onOpenQqGroup) { Text(stringResource(R.string.qq_group_open)) }
                TextButton(onClick = onCopyQqGroup) { Text(stringResource(R.string.qq_group_copy)) }
            }
        }
    }
}

/**
 * Local error log card matching the approved mockup: recent records list,
 * report explanation, big report button, copy/clear. Reporting is consent-first
 * and opens the user's own mail app; nothing is sent automatically.
 */
@Composable
internal fun PackageDirectoryErrorLog(onSendErrorLog: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = com.eynnzerr.telemetrycleaner.data.preferences.ErrorLogStore
    var entries by remember { mutableStateOf(store.entries(context)) }
    var showConsent by remember { mutableStateOf(false) }
    if (showConsent) {
        AlertDialog(
            onDismissRequest = { showConsent = false },
            title = { Text("上报错误日志？") },
            text = {
                Text(
                    "只上报：错误记录、厂商型号、系统版本、App版本。" +
                        "不含账号、手机号、IMEI、位置。" +
                        "点同意后打开你的邮箱，你审阅确认后再发送，不自动上报。取消则什么都不发。",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConsent = false
                    onSendErrorLog(store.read(context))
                }) { Text("同意，去发送") }
            },
            dismissButton = {
                TextButton(onClick = { showConsent = false }) { Text("取消") }
            },
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = segmentedContainerColor(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("最近错误记录（${entries.size}条）", style = MaterialTheme.typography.titleMediumEmphasized)
                if (entries.isEmpty()) {
                    Text(
                        "暂无错误记录。操作失败会自动记在这里（仅存本机，最近200条）。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                entries.take(5).forEach { entry ->
                    val lines = entry.lines()
                    val operation = lines.firstOrNull { it.startsWith("操作：") }?.removePrefix("操作：").orEmpty()
                    val pkg = lines.firstOrNull { it.startsWith("包名：") }?.removePrefix("包名：").orEmpty()
                    val time = lines.firstOrNull { it.startsWith("时间：") }?.removePrefix("时间：")?.drop(5).orEmpty()
                    val error = lines.dropWhile { !it.startsWith("错误：") }.joinToString(" ")
                        .removePrefix("错误：").take(60)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            Modifier.padding(top = 6.dp).size(10.dp)
                                .background(androidx.compose.ui.graphics.Color(0xFFE53935), RoundedCornerShape(50)),
                        )
                        Column {
                            Text(
                                "$operation $pkg".trim(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            )
                            Text(
                                "$time · $error",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = segmentedContainerColor(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("上报错误日志", style = MaterialTheme.typography.titleMediumEmphasized)
                Text(
                    "只上报：错误记录、厂商型号、系统版本、App版本。\n" +
                        "不含账号、手机号、IMEI、位置。\n" +
                        "点上报后打开你的邮箱，你审阅确认后再发送，不自动上报。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Button(
            onClick = { entries = store.entries(context); showConsent = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp),
        ) { Text("上报错误日志", style = MaterialTheme.typography.titleMedium) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.material3.OutlinedButton(
                onClick = {
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                        as android.content.ClipboardManager
                    clipboard.setPrimaryClip(
                        android.content.ClipData.newPlainText("error log", store.read(context)),
                    )
                    android.widget.Toast.makeText(context, "日志已复制", android.widget.Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            ) { Text("复制日志") }
            androidx.compose.material3.OutlinedButton(
                onClick = {
                    store.clear(context)
                    entries = emptyList()
                    android.widget.Toast.makeText(context, "日志已清空", android.widget.Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) { Text("清空日志") }
        }
    }
}
