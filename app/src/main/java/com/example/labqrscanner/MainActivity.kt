@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.labqrscanner

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import com.example.labqrscanner.update.LatestRelease
import com.example.labqrscanner.update.UpdateChecker
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.material3.SuggestionChip
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tag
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.labqrscanner.data.ChemicalCode
import com.example.labqrscanner.data.InventoryDuplicates
import com.example.labqrscanner.data.ScanRecord
import com.example.labqrscanner.data.ScanRepository
import com.example.labqrscanner.data.ScanStatus
import com.example.labqrscanner.export.ExportRange
import com.example.labqrscanner.export.MailExporter
import com.example.labqrscanner.export.StatusFilter
import com.example.labqrscanner.ui.theme.IdTextStyle
import com.example.labqrscanner.ui.theme.KitBlue
import com.example.labqrscanner.ui.theme.KitBlueDark
import com.example.labqrscanner.ui.theme.KitGreen
import com.example.labqrscanner.ui.theme.KitGreenDark
import com.example.labqrscanner.ui.theme.LabQRScannerTheme
import kotlinx.coroutines.launch
import java.io.Serializable
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = ScanRepository(applicationContext)
        setContent {
            LabQRScannerTheme {
                MainScreen(repository = repository)
            }
        }
    }
}

private enum class AppMode { DAILY, INVENTORY }

@Composable
fun MainScreen(repository: ScanRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // The app always starts in daily mode; inventory is entered on purpose from the top bar.
    var mode by rememberSaveable { mutableStateOf(AppMode.DAILY) }
    val inventory = mode == AppMode.INVENTORY
    val modeStatuses = if (inventory) listOf(ScanStatus.INVENTORY) else ScanStatus.daily

    var allRecords by remember { mutableStateOf<List<ScanRecord>>(emptyList()) }
    val records = remember(allRecords, mode) { allRecords.filter { it.status in modeStatuses } }

    var showExportDialog by remember { mutableStateOf(false) }
    var showDeleteHistoryDialog by remember { mutableStateOf(false) }
    var editingComment by remember { mutableStateOf<ScanRecord?>(null) }
    var updateCheck by remember { mutableStateOf<UpdateState?>(null) }

    // Runs whenever the update button switches the state to Checking.
    LaunchedEffect(updateCheck) {
        if (updateCheck != UpdateState.Checking) return@LaunchedEffect
        val installed = UpdateChecker.installedVersion(context)
        updateCheck = try {
            val latest = UpdateChecker.fetchLatest()
            if (UpdateChecker.isNewer(latest.version, installed)) {
                UpdateState.Available(installed, latest)
            } else {
                UpdateState.UpToDate(installed, latest)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("UpdateCheck", "Update check failed", e)
            UpdateState.Failed(installed, e.message ?: e.javaClass.simpleName)
        }
    }

    // Silent check once per app start. It only speaks up when a newer release exists,
    // and then at most once a day, so "Not now" is not answered on every start.
    // Offline or GitHub unreachable: nothing is shown; the button still reports errors.
    var startupCheckDone by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (startupCheckDone) return@LaunchedEffect
        startupCheckDone = true
        val prefs = context.getSharedPreferences("update_check", android.content.Context.MODE_PRIVATE)
        val today = LocalDate.now().toString()
        if (prefs.getString("last_prompt_day", null) == today) return@LaunchedEffect
        val installed = UpdateChecker.installedVersion(context)
        try {
            val latest = UpdateChecker.fetchLatest()
            if (UpdateChecker.isNewer(latest.version, installed) && updateCheck == null) {
                updateCheck = UpdateState.Available(installed, latest)
                prefs.edit().putString("last_prompt_day", today).apply()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.i("UpdateCheck", "Startup update check failed", e)
        }
    }

    // Daily mode: the scanned bottle waiting for a status, and the bottle whose new
    // location is being scanned after it was marked Opened/Moved. Saveable, because
    // the activity may be recreated while the camera is open.
    var pendingScan by rememberSaveable { mutableStateOf<String?>(null) }
    var locationScanFor by rememberSaveable { mutableStateOf<String?>(null) }

    // Inventory mode: the place kept for all following bottles, the bottle waiting for
    // its place, and a complete bottle/place pair waiting for confirmation (and for its
    // batch number, where the code needs one). A record is only ever written with both
    // halves present, and with a batch number whenever ChemicalCode asks for one.
    var pinnedPlace by rememberSaveable { mutableStateOf<String?>(null) }
    var bottleAwaitingPlace by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingInventory by rememberSaveable { mutableStateOf<PendingInventory?>(null) }

    suspend fun refresh() {
        allRecords = repository.getAll()
    }

    LaunchedEffect(Unit) { refresh() }

    fun notify(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun saveInventory(bottle: String, place: String, batch: String = "") {
        scope.launch {
            repository.addScan(bottle, ScanStatus.INVENTORY, location = place, batch = batch)
            refresh()
        }
        notify("Saved $bottle")
    }

    /* -------------------------------------------------------- daily scans -- */

    val scanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        scannedText(result)?.let { pendingScan = it }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val bottleId = locationScanFor ?: return@rememberLauncherForActivityResult
        locationScanFor = null
        val location = scannedText(result)
        if (location != null) {
            scope.launch {
                repository.addScan(bottleId, ScanStatus.OPENED, location = location)
                refresh()
            }
        } else {
            // Location scan cancelled: nothing is saved, the status choice comes back.
            pendingScan = bottleId
        }
    }


    /* ---------------------------------------------------- inventory scans -- */

    val placeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        scannedText(result)?.let { pinnedPlace = it }
    }

    val placeForBottleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val bottle = bottleAwaitingPlace ?: return@rememberLauncherForActivityResult
        bottleAwaitingPlace = null
        val place = scannedText(result)
        if (place != null) {
            pendingInventory = PendingInventory(bottle, place, placeIsKept = false)
        } else {
            notify("Not saved: every inventory scan needs a place")
        }
    }

    val chemicalLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val bottle = scannedText(result) ?: return@rememberLauncherForActivityResult
        val place = pinnedPlace
        if (place != null) {
            if (ChemicalCode.needsBatch(bottle)) {
                pendingInventory = PendingInventory(bottle, place, placeIsKept = true)
            } else {
                // Read from the database rather than from allRecords: the activity may
                // have been recreated while the camera was open, and the list is then
                // still empty when the result arrives.
                scope.launch {
                    if (InventoryDuplicates.find(repository.getAll(), bottle) != null) {
                        pendingInventory = PendingInventory(bottle, place, placeIsKept = true)
                    } else {
                        saveInventory(bottle, place)
                    }
                }
            }
        } else {
            bottleAwaitingPlace = bottle
            placeForBottleLauncher.launch(
                ScanActivity.intent(
                    context,
                    scanPlace = true,
                    rejectCode = bottle,
                    hint = "Now scan the QR code of the place"
                )
            )
        }
    }

    BackHandler(enabled = inventory) { mode = AppMode.DAILY }

    // The bar keeps saturated colours in both themes. Using colorScheme.primary would
    // turn it into a pale mint block in dark mode, far too bright next to the
    // near-black list behind it. Inventory gets KIT blue so the mode is unmistakable.
    val dark = isSystemInDarkTheme()
    val topBarColor = when {
        inventory -> if (dark) KitBlueDark else KitBlue
        else -> if (dark) KitGreenDark else KitGreen
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (inventory) "Inventory mode" else "Lab QR Scanner") },
                navigationIcon = {
                    if (inventory) {
                        IconButton(onClick = { mode = AppMode.DAILY }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to daily mode"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarColor,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { updateCheck = UpdateState.Checking }) {
                        Icon(Icons.Outlined.SystemUpdate, contentDescription = "Check for updates")
                    }
                    if (!inventory) {
                        OutlinedButton(
                            onClick = { mode = AppMode.INVENTORY },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Inventory2,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Inventory", modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(Icons.Filled.Share, contentDescription = "Send scans by mail")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    Text(
                        if (inventory) "Delete inventory" else "Delete history",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(if (inventory) "Scan chemical" else "Scan") },
                icon = { Icon(Icons.Outlined.QrCodeScanner, contentDescription = null) },
                onClick = {
                    if (inventory) {
                        chemicalLauncher.launch(
                            ScanActivity.intent(
                                context,
                                rejectCode = pinnedPlace,
                                hint = if (pinnedPlace != null) {
                                    "Scan a bottle - it is saved with the current place"
                                } else {
                                    "Scan a bottle - the place comes next"
                                }
                            )
                        )
                    } else {
                        scanLauncher.launch(ScanActivity.intent(context))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (inventory) {
                val today = LocalDate.now().format(ScanRepository.ISO_DATE_FORMAT)
                PlaceCard(
                    place = pinnedPlace,
                    scannedHereToday = pinnedPlace?.let { place ->
                        records.count { it.location == place && it.dateIso == today }
                    } ?: 0,
                    onScanPlace = {
                        placeLauncher.launch(ScanActivity.intent(context, scanPlace = true))
                    },
                    onRemovePlace = { pinnedPlace = null }
                )
            } else if (records.isNotEmpty()) {
                SummaryBar(records)
            }
            ScanList(
                records = records,
                groupByPlace = inventory,
                emptyTitle = if (inventory) "No inventory scans yet" else "No scans yet",
                emptyText = if (inventory) {
                    "Scan a place, then every bottle stored there. Or scan a bottle and its place right after."
                } else {
                    "Tap Scan to read a bottle's QR code and add it to the inventory."
                },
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
                pendingScan = null
                if (status == ScanStatus.OPENED) {
                    // Opened/Moved needs the location the bottle went to; the record is
                    // saved only once that code has been scanned.
                    locationScanFor = scannedText
                    locationLauncher.launch(
                        ScanActivity.intent(
                            context,
                            scanPlace = true,
                            rejectCode = scannedText,
                            hint = "Now scan the QR code of the new location"
                        )
                    )
                } else {
                    scope.launch {
                        repository.addScan(scannedText, status)
                        refresh()
                    }
                }
            }
        )
    }

    pendingInventory?.let { pending ->
        ConfirmInventoryDialog(
            pending = pending,
            needsBatch = ChemicalCode.needsBatch(pending.bottle),
            previous = remember(allRecords, pending) {
                InventoryDuplicates.find(allRecords, pending.bottle)
            },
            onSave = { keepPlace, batch ->
                pendingInventory = null
                if (keepPlace) pinnedPlace = pending.place
                saveInventory(pending.bottle, pending.place, batch)
            },
            onDiscard = {
                pendingInventory = null
                notify("Discarded, nothing saved")
            }
        )
    }

    if (showExportDialog) {
        ExportDialog(
            records = records,
            inventory = inventory,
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
            title = { Text(if (inventory) "Delete inventory?" else "Delete history?") },
            text = {
                Text(
                    if (inventory) {
                        "This will permanently delete all ${records.size} inventory record(s). " +
                            "Daily scans are kept. This cannot be undone."
                    } else {
                        "This will permanently delete all ${records.size} daily scan record(s). " +
                            "Inventory scans are kept. This cannot be undone."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteHistoryDialog = false
                        scope.launch {
                            repository.deleteWithStatuses(modeStatuses)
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

    updateCheck?.let { state ->
        UpdateDialog(state = state, onDismiss = { updateCheck = null })
    }

    editingComment?.let { record ->
        RecordEditDialog(
            record = record,
            onDismiss = { editingComment = null },
            onSave = { comment, batch ->
                scope.launch {
                    repository.updateDetails(record.id, comment, batch)
                    refresh()
                }
                editingComment = null
            }
        )
    }
}

/* ---------------------------------------------------------------- update -- */

private sealed interface UpdateState {
    data object Checking : UpdateState
    data class UpToDate(val installed: String, val latest: LatestRelease) : UpdateState
    data class Available(val installed: String, val latest: LatestRelease) : UpdateState
    data class Failed(val installed: String, val reason: String) : UpdateState
}

@Composable
private fun UpdateDialog(state: UpdateState, onDismiss: () -> Unit) {
    val context = LocalContext.current
    fun open(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
    val releaseUrl = when (state) {
        is UpdateState.UpToDate -> state.latest.pageUrl
        is UpdateState.Available -> state.latest.pageUrl
        else -> UpdateChecker.LATEST_RELEASE_URL
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.SystemUpdate, contentDescription = null) },
        title = {
            Text(
                when (state) {
                    UpdateState.Checking -> "Checking for updates…"
                    is UpdateState.UpToDate -> "App is up to date"
                    is UpdateState.Available -> "New version available"
                    is UpdateState.Failed -> "Could not check for updates"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (state) {
                    UpdateState.Checking -> Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }
                    is UpdateState.UpToDate -> Text(
                        "You have version ${state.installed}, the newest release."
                    )
                    is UpdateState.Available -> Text(
                        "Version ${state.latest.version} is available, you have " +
                            "${state.installed}. Download it now? Afterwards open the " +
                            "downloaded file to install it; your scans are kept."
                    )
                    is UpdateState.Failed -> Text(
                        "Please check the internet connection and try again " +
                            "(installed: ${state.installed}).\n\nDetails: ${state.reason}"
                    )
                }
                if (state != UpdateState.Checking) {
                    Text(
                        buildAnnotatedString {
                            append("Latest release: ")
                            withLink(
                                LinkAnnotation.Url(
                                    releaseUrl,
                                    TextLinkStyles(
                                        SpanStyle(
                                            color = MaterialTheme.colorScheme.primary,
                                            textDecoration = TextDecoration.Underline
                                        )
                                    )
                                )
                            ) { append(releaseUrl.removePrefix("https://")) }
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            if (state is UpdateState.Available) {
                Button(onClick = {
                    open(state.latest.apkUrl ?: state.latest.pageUrl)
                    onDismiss()
                }) { Text("Download") }
            } else {
                TextButton(onClick = onDismiss) { Text("OK") }
            }
        },
        dismissButton = {
            if (state is UpdateState.Available) {
                TextButton(onClick = onDismiss) { Text("Not now") }
            }
        }
    )
}

/** The scanned code, or null when the scanner was closed without a result. */
private fun scannedText(result: ActivityResult): String? =
    result.data?.getStringExtra(ScanActivity.EXTRA_SCANNED_TEXT)
        ?.takeIf { result.resultCode == android.app.Activity.RESULT_OK }

/* -------------------------------------------------------------- inventory -- */

/**
 * The place every following inventory scan is saved with. Without one, each bottle
 * scan asks for its place right after, so a record never has only one half.
 */
@Composable
private fun PlaceCard(
    place: String?,
    scannedHereToday: Int,
    onScanPlace: () -> Unit,
    onRemovePlace: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    text = "CURRENT PLACE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .weight(1f)
                )
                // Keeps the row the same height whether or not the remove button shows.
                Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    if (place != null) {
                        IconButton(onClick = onRemovePlace) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove place")
                        }
                    }
                }
            }

            if (place != null) {
                Text(text = place, style = IdTextStyle, modifier = Modifier.padding(end = 8.dp))
                Text(
                    text = "$scannedHereToday bottle(s) scanned here today",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
                OutlinedButton(onClick = onScanPlace, modifier = Modifier.padding(top = 10.dp)) {
                    Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Scan another place", modifier = Modifier.padding(start = 8.dp))
                }
            } else {
                Text(
                    text = "No place set. Scan the place to keep it for all following bottles, " +
                        "or tap Scan chemical and scan the place right after each bottle.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Button(onClick = onScanPlace, modifier = Modifier.padding(top = 10.dp)) {
                    Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Scan place", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

/** A scanned bottle/place pair that still needs confirming or a batch number. */
private data class PendingInventory(
    val bottle: String,
    val place: String,
    /** True when the place came from the kept place, so there is nothing to keep. */
    val placeIsKept: Boolean
) : Serializable

@Composable
private fun ConfirmInventoryDialog(
    pending: PendingInventory,
    needsBatch: Boolean,
    /** The earlier inventory scan of the same bottle, if it was already counted. */
    previous: ScanRecord?,
    onSave: (keepPlace: Boolean, batch: String) -> Unit,
    onDiscard: () -> Unit
) {
    var batch by rememberSaveable(pending) { mutableStateOf("") }
    val canSave = !needsBatch || batch.isNotBlank()

    AlertDialog(
        // Both codes have been scanned; closing by accident must not throw them away.
        onDismissRequest = {},
        title = { Text("Save inventory scan") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (previous != null) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Text(
                            text = InventoryDuplicates.warning(previous, pending.place),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
                SectionLabel("Bottle")
                CodeBox(pending.bottle)
                SectionLabel("Place", topPadding = 14.dp)
                CodeBox(pending.place)
                if (needsBatch) {
                    SectionLabel("Batch / lot number", topPadding = 14.dp)
                    OutlinedTextField(
                        value = batch,
                        onValueChange = { batch = it },
                        label = { Text("Internal batch / lot number") },
                        supportingText = { Text("Required for this type of code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (pending.placeIsKept) {
                    Button(
                        onClick = { onSave(false, batch.trim()) },
                        enabled = canSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                    ) { Text("Save") }
                } else {
                    Button(
                        onClick = { onSave(true, batch.trim()) },
                        enabled = canSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                    ) { Text("Save and keep this place") }
                    OutlinedButton(
                        onClick = { onSave(false, batch.trim()) },
                        enabled = canSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) { Text("Save this bottle only") }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDiscard) { Text("Discard") }
        }
    )
}

@Composable
private fun CodeBox(code: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = code,
            style = IdTextStyle,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

/* ----------------------------------------------------------------- status -- */

private val ScanStatus.icon: ImageVector
    get() = when (this) {
        ScanStatus.OPENED -> Icons.Outlined.LockOpen
        ScanStatus.TRASH -> Icons.Outlined.DeleteOutline
        ScanStatus.USED -> Icons.Outlined.CheckCircle
        ScanStatus.INVENTORY -> Icons.Outlined.Inventory2
    }

@Composable
private fun ScanStatus.containerColor(): Color = when (this) {
    ScanStatus.OPENED -> MaterialTheme.colorScheme.secondaryContainer
    ScanStatus.TRASH -> MaterialTheme.colorScheme.errorContainer
    ScanStatus.USED -> MaterialTheme.colorScheme.tertiaryContainer
    ScanStatus.INVENTORY -> MaterialTheme.colorScheme.primaryContainer
}

@Composable
private fun ScanStatus.contentColor(): Color = when (this) {
    ScanStatus.OPENED -> MaterialTheme.colorScheme.onSecondaryContainer
    ScanStatus.TRASH -> MaterialTheme.colorScheme.onErrorContainer
    ScanStatus.USED -> MaterialTheme.colorScheme.onTertiaryContainer
    ScanStatus.INVENTORY -> MaterialTheme.colorScheme.onPrimaryContainer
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
        ScanStatus.daily.forEach { status ->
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
    groupByPlace: Boolean,
    emptyTitle: String,
    emptyText: String,
    onCommentClick: (ScanRecord) -> Unit,
    onDelete: (ScanRecord) -> Unit
) {
    if (records.isEmpty()) {
        EmptyState(title = emptyTitle, text = emptyText)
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
        @Composable
        fun RecordItem(record: ScanRecord, accent: Color?, modifier: Modifier) {
            SwipeToRevealDelete(
                isOpen = openId == record.id,
                onOpened = { openId = record.id },
                onClosed = { if (openId == record.id) openId = null },
                onDelete = {
                    openId = null
                    onDelete(record)
                },
                modifier = modifier
            ) {
                ScanCard(
                    record = record,
                    accent = accent,
                    showLocation = !groupByPlace,
                    onClick = {
                        if (openId != null) openId = null else onCommentClick(record)
                    }
                )
            }
        }

        if (groupByPlace) {
            val groups = placeGroups(records)
            groups.forEachIndexed { index, group ->
                // Numbered from the oldest place, so a place keeps its number as new
                // places are scanned above it.
                val number = groups.size - index
                val accent = PlaceGroupColors[(number - 1) % PlaceGroupColors.size]
                item(key = "place-${group.first().id}") {
                    PlaceGroupHeader(
                        number = number,
                        place = group.first().location,
                        count = group.size,
                        accent = accent,
                        modifier = Modifier
                            .animateItem()
                            .padding(top = if (index == 0) 0.dp else 14.dp)
                    )
                }
                items(group, key = { it.id }) { record ->
                    RecordItem(record, accent, Modifier.animateItem())
                }
            }
        } else {
            items(records, key = { it.id }) { record ->
                RecordItem(record, null, Modifier.animateItem())
            }
        }
    }
}

/**
 * Okabe-Ito colours, chosen to stay distinguishable with the common forms of colour
 * vision deficiency; they also differ in lightness. Neighbouring places never share
 * a colour, and the numbered header carries the grouping for anyone who cannot rely
 * on colour at all.
 */
private val PlaceGroupColors = listOf(
    Color(0xFF0072B2), // blue
    Color(0xFFE69F00), // orange
    Color(0xFFCC79A7)  // reddish purple
)

/** Splits the (newest first) records into runs of consecutive scans at the same place. */
private fun placeGroups(records: List<ScanRecord>): List<List<ScanRecord>> {
    val groups = mutableListOf<MutableList<ScanRecord>>()
    records.forEach { record ->
        val current = groups.lastOrNull()
        if (current != null && current.first().location == record.location) {
            current.add(record)
        } else {
            groups.add(mutableListOf(record))
        }
    }
    return groups
}

@Composable
private fun PlaceGroupHeader(
    number: Int,
    place: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(accent.copy(alpha = 0.16f))
            .padding(end = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .background(accent)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (accent.luminance() > 0.4f) Color.Black else Color.White
            )
        }
        Icon(
            Icons.Outlined.Place,
            contentDescription = null,
            modifier = Modifier
                .padding(start = 10.dp)
                .size(16.dp)
        )
        Text(
            text = place.ifBlank { "No place" },
            style = IdTextStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(start = 6.dp)
                .weight(1f)
        )
        Text(
            text = "$count bottle(s)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp)
        )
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
private fun ScanCard(
    record: ScanRecord,
    onClick: () -> Unit,
    /** Colour of the place group the card belongs to, drawn as a bar on its left edge. */
    accent: Color? = null,
    showLocation: Boolean = true
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            if (accent != null) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(accent)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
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

                if (showLocation && record.location.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Place,
                            contentDescription = "Location",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 1.dp).size(14.dp)
                        )
                        Text(
                            text = record.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }

                if (record.status == ScanStatus.INVENTORY && record.batch.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Tag,
                            contentDescription = "Batch",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 1.dp).size(14.dp)
                        )
                        Text(
                            text = "Batch " + record.batch,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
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
                        text = if (record.status == ScanStatus.INVENTORY) "Tap to add a comment or edit the batch" else "Tap to add a comment",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, text: String) {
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
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 20.dp)
            )
            Text(
                text = text,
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
                ScanStatus.daily.forEach { status ->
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
    inventory: Boolean,
    onDismiss: () -> Unit,
    onExport: (ExportRange, StatusFilter, List<ScanRecord>) -> Unit
) {
    var range by remember { mutableStateOf(ExportRange.TODAY) }
    var split by remember { mutableStateOf(false) }
    var statusFilter by remember { mutableStateOf(StatusFilter.splitChoices.first()) }

    val inRange = remember(records, range) { range.filter(records) }
    // Inventory has a single status, so there is nothing to split. Without a split
    // the daily export covers every daily status.
    val effectiveFilter = when {
        inventory -> StatusFilter.INVENTORY
        split -> statusFilter
        else -> StatusFilter.ALL
    }
    val selected = remember(inRange, effectiveFilter) { effectiveFilter.filter(inRange) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Share, contentDescription = null) },
        title = { Text(if (inventory) "Send inventory by mail" else "Send scans by mail") },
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

                if (!inventory) {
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
                            StatusFilter.splitChoices.forEach { entry ->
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

/** Comment presets, in labelled groups so the 14 buttons stay easy to scan. */
private val COMMENT_PRESET_GROUPS: List<Pair<String, List<String>>> = listOf(
    "PbX₂" to listOf("PbI2", "PbBr2", "PbCl2"),
    "CsX" to listOf("CsI", "CsBr", "CsCl"),
    "FAX" to listOf("FAI", "FABr", "FACl"),
    "Solvents" to listOf("DMF", "DMSO", "ETOH", "IPA", "ACE")
)

/** Adds [word] to the end of the comment, comma-separated, with the cursor after it. */
private fun appendPreset(current: TextFieldValue, word: String): TextFieldValue {
    val existing = current.text.trimEnd()
    val separator = when {
        existing.isEmpty() -> ""
        existing.endsWith(",") -> " "
        else -> ", "
    }
    val updated = existing + separator + word
    return TextFieldValue(updated, TextRange(updated.length))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CommentPresets(onPick: (String) -> Unit) {
    Column(modifier = Modifier.padding(top = 14.dp)) {
        Text(
            text = "Tap to add to the comment",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        COMMENT_PRESET_GROUPS.forEach { (group, words) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Text(
                    text = group,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(62.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    words.forEach { word ->
                        SuggestionChip(
                            onClick = { onPick(word) },
                            label = { Text(word) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordEditDialog(
    record: ScanRecord,
    onDismiss: () -> Unit,
    onSave: (comment: String, batch: String) -> Unit
) {
    // TextFieldValue rather than String, so a preset can put the cursor after itself.
    var text by remember(record.id) {
        mutableStateOf(TextFieldValue(record.comment, TextRange(record.comment.length)))
    }
    var batch by remember(record.id) { mutableStateOf(record.batch) }
    // The batch number belongs to inventory scans; where the code requires one it
    // can be corrected here but not removed.
    val showBatch = record.status == ScanStatus.INVENTORY &&
        (ChemicalCode.needsBatch(record.uniqueId) || record.batch.isNotBlank())
    val batchRequired = record.status == ScanStatus.INVENTORY && ChemicalCode.needsBatch(record.uniqueId)
    val canSave = !batchRequired || batch.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (showBatch) "Edit details" else "Comment") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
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
                if (showBatch) {
                    OutlinedTextField(
                        value = batch,
                        onValueChange = { batch = it },
                        label = { Text("Internal batch / lot number") },
                        supportingText = if (batchRequired) {
                            { Text("Required for this type of code") }
                        } else {
                            null
                        },
                        isError = batchRequired && batch.isBlank(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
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
                CommentPresets(onPick = { word -> text = appendPreset(text, word) })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(text.text, batch.trim()) },
                enabled = canSave
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
