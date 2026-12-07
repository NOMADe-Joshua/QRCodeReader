@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.labqrscanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.labqrscanner.data.ScanRecord
import com.example.labqrscanner.data.ScanRepository
import com.example.labqrscanner.data.ScanStatus
import com.example.labqrscanner.export.ExportRange
import com.example.labqrscanner.export.MailExporter
import com.example.labqrscanner.export.StatusFilter
import com.example.labqrscanner.ui.theme.IdTextStyle
import com.example.labqrscanner.ui.theme.KitGreen
import com.example.labqrscanner.ui.theme.KitGreenDark
import com.example.labqrscanner.ui.theme.LabQRScannerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = ScanRepository(applicationContext)
        setContent {
            LabQRScannerTheme {
                InventoryScreen(repository = repository)
            }
        }
    }
}

@Composable
fun InventoryScreen(repository: ScanRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var records by remember { mutableStateOf<List<ScanRecord>>(emptyList()) }
    var pendingScan by remember { mutableStateOf<String?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showDeleteHistoryDialog by remember { mutableStateOf(false) }
    var editingComment by remember { mutableStateOf<ScanRecord?>(null) }

    suspend fun refresh() {
        records = repository.getAll()
    }

    LaunchedEffect(Unit) { refresh() }

    val scanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val scannedText = result.data?.getStringExtra(ScanActivity.EXTRA_SCANNED_TEXT)
        if (result.resultCode == android.app.Activity.RESULT_OK && scannedText != null) {
            pendingScan = scannedText
        }
    }

    // The bar keeps the saturated KIT green in both themes. Using colorScheme.primary
    // would turn it into a pale mint block in dark mode, far too bright next to the
    // near-black list behind it.
    val topBarColor = if (isSystemInDarkTheme()) KitGreenDark else KitGreen

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lab QR Scanner") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarColor,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(Icons.Filled.Share, contentDescription = "Send scans by mail")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                TextButton(
                    onClick = { showDeleteHistoryDialog = true },
                    enabled = records.isNotEmpty(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
                    Text("Delete history", modifier = Modifier.padding(start = 8.dp))
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Scan") },
                icon = { Icon(Icons.Outlined.QrCodeScanner, contentDescription = null) },
                onClick = {
                    scanLauncher.launch(android.content.Intent(context, ScanActivity::class.java))
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (records.isNotEmpty()) {
                SummaryBar(records)
            }
            ScanList(
                records = records,
                onCommentClick = { record -> editingComment = record },
                onDelete = { record ->
                    scope.launch {
                        repository.delete(record.id)
                        refresh()
                    }
                }
            )
        }
    }

    pendingScan?.let { scannedText ->
        StatusPickerDialog(
            scannedText = scannedText,
            onDismiss = { pendingScan = null },
            onStatusChosen = { status ->
                scope.launch {
                    repository.addScan(scannedText, status)
                    refresh()
                }
                pendingScan = null
            }
        )
    }

    if (showExportDialog) {
        ExportDialog(
            records = records,
            onDismiss = { showExportDialog = false },
            onExport = { range, statusFilter, selected ->
                showExportDialog = false
                MailExporter.shareAsCsv(context, selected, range, statusFilter)
            }
        )
    }

    if (showDeleteHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteHistoryDialog = false },
            icon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null) },
            title = { Text("Delete history?") },
            text = {
                Text("This will permanently delete all ${records.size} scan record(s). This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteHistoryDialog = false
                        scope.launch {
                            repository.deleteAll()
                            refresh()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Delete all") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteHistoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    editingComment?.let { record ->
        CommentEditDialog(
            record = record,
            onDismiss = { editingComment = null },
            onSave = { comment ->
                scope.launch {
                    repository.updateComment(record.id, comment)
                    refresh()
                }
                editingComment = null
            }
        )
    }
}

/* ----------------------------------------------------------------- status -- */

private val ScanStatus.icon: ImageVector
    get() = when (this) {
        ScanStatus.OPENED -> Icons.Outlined.LockOpen
        ScanStatus.TRASH -> Icons.Outlined.DeleteOutline
        ScanStatus.USED -> Icons.Outlined.CheckCircle
    }

@Composable
private fun ScanStatus.containerColor(): Color = when (this) {
    ScanStatus.OPENED -> MaterialTheme.colorScheme.secondaryContainer
    ScanStatus.TRASH -> MaterialTheme.colorScheme.errorContainer
    ScanStatus.USED -> MaterialTheme.colorScheme.tertiaryContainer
}

@Composable
private fun ScanStatus.contentColor(): Color = when (this) {
    ScanStatus.OPENED -> MaterialTheme.colorScheme.onSecondaryContainer
    ScanStatus.TRASH -> MaterialTheme.colorScheme.onErrorContainer
    ScanStatus.USED -> MaterialTheme.colorScheme.onTertiaryContainer
}

@Composable
private fun StatusChip(status: ScanStatus, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = status.containerColor(),
        contentColor = status.contentColor(),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(status.icon, contentDescription = null, modifier = Modifier.size(15.dp))
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.padding(start = 5.dp)
            )
        }
    }
}

/* ------------------------------------------------------------------- list -- */

@Composable
private fun SummaryBar(records: List<ScanRecord>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ScanStatus.entries.forEach { status ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = status.containerColor(),
                contentColor = status.contentColor(),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = records.count { it.status == status }.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(status.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ScanList(
    records: List<ScanRecord>,
    onCommentClick: (ScanRecord) -> Unit,
    onDelete: (ScanRecord) -> Unit
) {
    if (records.isEmpty()) {
        EmptyState()
        return
    }

    // At most one card shows its delete bar at a time. Opening another card, tapping
    // any card or scrolling the list closes it again without deleting anything.
    var openId by remember { mutableStateOf<Long?>(null) }
    val listState = rememberLazyListState()
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) openId = null
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(records, key = { it.id }) { record ->
            SwipeToRevealDelete(
                isOpen = openId == record.id,
                onOpened = { openId = record.id },
                onClosed = { if (openId == record.id) openId = null },
                onDelete = {
                    openId = null
                    onDelete(record)
                },
                modifier = Modifier.animateItem()
            ) {
                ScanCard(
                    record = record,
                    onClick = {
                        if (openId != null) openId = null else onCommentClick(record)
                    }
                )
            }
        }
    }
}

private enum class RevealState { Closed, DeleteAtStart, DeleteAtEnd }

/**
 * Swiping the card sideways uncovers a red bar with a delete button underneath it.
 * The card stays parked there until the button is pressed or the bar is closed again,
 * so a stray swipe never deletes anything on its own.
 */
@Composable
private fun SwipeToRevealDelete(
    isOpen: Boolean,
    onOpened: () -> Unit,
    onClosed: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val revealWidth = 88.dp
    val revealPx = with(LocalDensity.current) { revealWidth.toPx() }
    val state = remember { AnchoredDraggableState(initialValue = RevealState.Closed) }
    SideEffect {
        state.updateAnchors(
            DraggableAnchors {
                RevealState.Closed at 0f
                RevealState.DeleteAtStart at revealPx
                RevealState.DeleteAtEnd at -revealPx
            }
        )
    }

    LaunchedEffect(state.settledValue) {
        if (state.settledValue == RevealState.Closed) onClosed() else onOpened()
    }
    LaunchedEffect(isOpen) {
        if (!isOpen && state.settledValue != RevealState.Closed) {
            state.animateTo(RevealState.Closed)
        }
    }

    val offset = if (state.offset.isNaN()) 0f else state.offset

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                customActions = listOf(CustomAccessibilityAction("Delete") { onDelete(); true })
            }
    ) {
        if (offset != 0f) {
            Box(
                contentAlignment = if (offset > 0f) Alignment.CenterStart else Alignment.CenterEnd,
                modifier = Modifier
                    .matchParentSize()
                    .clip(CardDefaults.shape)
                    .background(MaterialTheme.colorScheme.error)
            ) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .width(revealWidth)
                        .fillMaxHeight()
                ) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .offset { IntOffset(offset.roundToInt(), 0) }
                .anchoredDraggable(state, Orientation.Horizontal)
        ) {
            content()
        }
    }
}

/**
 * One record per card. Giving the ID and the comment the full card width - instead
 * of a narrow table column each - is what keeps their line breaks readable.
 */
@Composable
private fun ScanCard(record: ScanRecord, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = record.uniqueId,
                    style = IdTextStyle,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                )
                StatusChip(record.status)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Icon(
                    Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = record.dateDisplay + "  ·  " + record.time,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            if (record.comment.isNotBlank()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Text(
                    text = record.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(
                    text = "Tap to add a comment",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 40.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    Icons.Outlined.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(20.dp)
                        .size(40.dp)
                )
            }
            Text(
                text = "No scans yet",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 20.dp)
            )
            Text(
                text = "Tap Scan to read a bottle's QR code and add it to the inventory.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/* ---------------------------------------------------------------- dialogs -- */

@Composable
private fun StatusPickerDialog(
    scannedText: String,
    onDismiss: () -> Unit,
    onStatusChosen: (ScanStatus) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mark this bottle") },
        text = {
            Column {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = scannedText,
                        style = IdTextStyle,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                Text(
                    text = "What should this bottle be marked as?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
                ScanStatus.entries.forEach { status ->
                    Button(
                        onClick = { onStatusChosen(status) },
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = status.containerColor(),
                            contentColor = status.contentColor()
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Icon(status.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(status.label, modifier = Modifier.padding(start = 10.dp))
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ExportDialog(
    records: List<ScanRecord>,
    onDismiss: () -> Unit,
    onExport: (ExportRange, StatusFilter, List<ScanRecord>) -> Unit
) {
    var range by remember { mutableStateOf(ExportRange.TODAY) }
    var split by remember { mutableStateOf(false) }
    var statusFilter by remember { mutableStateOf(StatusFilter.ALL) }

    val inRange = remember(records, range) { range.filter(records) }
    // Without a split the export always covers every status.
    val effectiveFilter = if (split) statusFilter else StatusFilter.ALL
    val selected = remember(inRange, effectiveFilter) { effectiveFilter.filter(inRange) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Share, contentDescription = null) },
        title = { Text("Send scans by mail") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                SectionLabel("Time range")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ExportRange.entries.forEachIndexed { index, entry ->
                        SegmentedButton(
                            selected = range == entry,
                            onClick = { range = entry },
                            shape = SegmentedButtonDefaults.itemShape(index, ExportRange.entries.size),
                            label = { Text(entry.shortLabel, maxLines = 1) }
                        )
                    }
                }

                SectionLabel("Split the data?", topPadding = 20.dp)
                OptionRow(
                    selected = !split,
                    title = "Do not split",
                    subtitle = "Send every record in the time range",
                    count = inRange.size,
                    onClick = { split = false }
                )
                OptionRow(
                    selected = split,
                    title = "Split by status",
                    subtitle = "Pick which records are sent",
                    onClick = { split = true }
                )

                AnimatedVisibility(visible = split) {
                    Column(modifier = Modifier.padding(start = 16.dp, top = 6.dp)) {
                        StatusFilter.entries.forEach { entry ->
                            OptionRow(
                                selected = statusFilter == entry,
                                title = entry.label,
                                subtitle = entry.description,
                                count = entry.filter(inRange).size,
                                onClick = { statusFilter = entry }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected.isEmpty()) {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (selected.isEmpty()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (selected.isEmpty()) {
                            "Nothing to send for this selection."
                        } else {
                            "${selected.size} record(s) will be attached as a CSV file."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onExport(range, effectiveFilter, selected) },
                enabled = selected.isNotEmpty()
            ) { Text("Send CSV") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SectionLabel(text: String, topPadding: Dp = 0.dp) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = topPadding, bottom = 8.dp)
    )
}

@Composable
private fun OptionRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    count: Int? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 4.dp, end = 14.dp, top = 10.dp, bottom = 10.dp)
        ) {
            RadioButton(selected = selected, onClick = null)
            Column(modifier = Modifier.padding(start = 6.dp).weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            count?.let {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Text(
                        text = it.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentEditDialog(
    record: ScanRecord,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember(record.id) { mutableStateOf(record.comment) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Comment") },
        text = {
            Column {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = record.uniqueId,
                        style = IdTextStyle,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Comment") },
                    placeholder = { Text("e.g. half empty, label damaged") },
                    singleLine = false,
                    minLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(text) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
