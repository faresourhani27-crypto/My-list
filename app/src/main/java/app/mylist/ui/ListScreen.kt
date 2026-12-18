package app.mylist.ui

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mylist.R
import app.mylist.data.Project
import app.mylist.data.Todo
import app.mylist.data.TodoList
import app.mylist.ui.theme.MyListExtraColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.text.input.TextFieldValue.Companion.Saver as TextFieldValueSaver

private const val FINISHED_HEADER = "finished-header"
private const val ALL_CLEAR = "all-clear"

/** How long the Burst plays before a ticked to-do leaves the list (pop and sparks, a pause, the fade). */
private const val BURST_MS = 1140L
/** With animations turned off in the phone's settings, the ticked to-do waits this long, still. */
private const val STILL_MS = 700L

/** Apple's sheet and navigation curve. */
private val IosEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
/** A long, soft ease-out for gliding the list up to a new to-do. */
private val GlideEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
/** How a new to-do fades and drifts in once the list is still. */
private val EnterEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val OutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val OutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val InQuad = CubicBezierEasing(0.11f, 0f, 0.5f, 0f)
private val OutBack = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

private val WarmShadow = Color(0xFF8A5A00)

/** What the bottom sheet is open for. Saved as an Int so it survives rotation. */
private object Sheet {
    const val NONE = 0
    const val NEW_TODO = 1
    const val EDIT_TODO = 2
    const val NEW_PROJECT = 3
    const val EDIT_PROJECT = 4
}

/** Waits [ms] on the screen's frame clock (so tests can move time on). */
private suspend fun waitMillis(ms: Long) {
    val start = withFrameMillis { it }
    while (withFrameMillis { it } - start < ms) Unit
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(vm: ListViewModel, playDoneSound: () -> Unit = {}) {
    val list by vm.list.collectAsStateWithLifecycle()
    val saveFailed by vm.saveFailed.collectAsStateWithLifecycle()
    // Done to-dos start hidden each time the app opens, until the person turns them on.
    var showDone by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var currentId by rememberSaveable { mutableLongStateOf(list.projects.first().id) }
    val current = list.projects.find { it.id == currentId } ?: list.projects.first()

    var sheet by rememberSaveable { mutableIntStateOf(Sheet.NONE) }
    var sheetTarget by rememberSaveable { mutableLongStateOf(0L) }
    var sheetText by rememberSaveable { mutableStateOf("") }
    // Counts sheet openings, so each one starts with fresh text.
    var sheetSession by rememberSaveable { mutableIntStateOf(0) }
    fun openSheet(kind: Int, target: Long = 0L, text: String = "") {
        sheetSession++
        sheet = kind
        sheetTarget = target
        sheetText = text
    }

    val density = LocalDensity.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val stillMotion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // To-dos ticked off whose Burst is still playing. They count as done at once, and leave the
    // list when it has played. The timing lives here, not in the row, so a row scrolled off
    // screen mid-Burst still leaves.
    val finishing = remember { mutableStateMapOf<Long, Job>() }
    fun tick(todo: Todo, checked: Boolean) {
        val running = finishing[todo.id]
        when {
            running != null -> { running.cancel(); finishing.remove(todo.id) }
            checked && !todo.isFinished -> {
                playDoneSound()
                finishing[todo.id] = scope.launch {
                    waitMillis(if (stillMotion) STILL_MS else BURST_MS)
                    vm.setFinished(todo.id, true)
                    finishing.remove(todo.id)
                }
            }
            !checked && todo.isFinished -> vm.setFinished(todo.id, false)
        }
    }

    /** A to-do just added, to bring into view and fade in. */
    var reveal by remember { mutableStateOf<Long?>(null) }

    val deletedMessage = stringResource(R.string.deleted)
    val undoLabel = stringResource(R.string.undo)
    fun delete(id: Long) {
        finishing.remove(id)?.cancel()
        if (!vm.delete(id)) return
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(deletedMessage, undoLabel, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) vm.undoDelete()
        }
    }

    val openCount: (Long) -> Int = { pid -> list.openIn(pid).count { it.id !in finishing } }

    val sheetOpen = sheet != Sheet.NONE
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                // While the sheet is open, screen readers only see the sheet.
                .then(if (sheetOpen) Modifier.clearAndSetSemantics {} else Modifier),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column(Modifier.background(MaterialTheme.colorScheme.background)) {
                    TitleBar(
                        scrollBehavior = scrollBehavior,
                        menuOpen = menuOpen,
                        onMenu = { menuOpen = it },
                        showDone = showDone,
                        onShowDone = { showDone = !showDone; menuOpen = false },
                        onNewProject = { menuOpen = false; openSheet(Sheet.NEW_PROJECT) },
                    )
                    ProjectChips(
                        projects = list.projects,
                        current = current.id,
                        count = openCount,
                        onTap = { p ->
                            if (p.id == current.id) openSheet(Sheet.EDIT_PROJECT, p.id, p.name) else currentId = p.id
                        },
                        onHold = { p ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentId = p.id
                            openSheet(Sheet.EDIT_PROJECT, p.id, p.name)
                        },
                    )
                    CountLine(openCount(current.id))
                }
            },
            floatingActionButton = {
                NewTodoButton(onClick = { openSheet(Sheet.NEW_TODO, current.id) })
            },
            floatingActionButtonPosition = FabPosition.Center,
            snackbarHost = {
                SnackbarHost(snackbar) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        actionColor = MaterialTheme.colorScheme.inversePrimary,
                    )
                }
            },
        ) { padding ->
            Column(Modifier.padding(padding).fillMaxSize()) {
                if (saveFailed) {
                    Text(
                        stringResource(R.string.save_failed),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .padding(16.dp)
                            .semantics { liveRegion = LiveRegionMode.Assertive },
                    )
                }
                // Switching projects slides the list a little towards the project tapped.
                AnimatedContent(
                    targetState = current.id,
                    transitionSpec = {
                        val from = list.projects.indexOfFirst { it.id == initialState }
                        val to = list.projects.indexOfFirst { it.id == targetState }
                        val dir = if (to >= from) 1 else -1
                        val inX = with(density) { 22.dp.roundToPx() }
                        val outX = with(density) { 18.dp.roundToPx() }
                        (fadeIn(tween(380, easing = IosEasing)) + slideInHorizontally(tween(380, easing = IosEasing)) { dir * inX })
                            .togetherWith(fadeOut(tween(150)) + slideOutHorizontally(tween(150)) { -dir * outX })
                    },
                    label = "project",
                    modifier = Modifier.weight(1f),
                ) { pid ->
                    val project = list.projects.find { it.id == pid } ?: return@AnimatedContent
                    ProjectPane(
                        list = list,
                        project = project,
                        showDone = showDone,
                        finishing = finishing.keys,
                        reveal = reveal,
                        onRevealed = { reveal = null },
                        scrollBehavior = scrollBehavior,
                        onTick = ::tick,
                        onEdit = { openSheet(Sheet.EDIT_TODO, it.id, it.text) },
                        onDelete = ::delete,
                        onMove = vm::move,
                        onNudge = vm::nudge,
                    )
                }
            }
        }

        val keepOne = list.projects.size < 2
        val editProject = list.projects.find { it.id == sheetTarget }
        val projectTodos = editProject?.let { list.openIn(it.id).size + list.finishedIn(it.id).size } ?: 0
        val spec = when (sheet) {
            Sheet.NEW_TODO -> SheetSpec(
                title = stringResource(R.string.new_todo_in, current.name),
                label = stringResource(R.string.todo_label),
                confirm = stringResource(R.string.add),
                capitalization = KeyboardCapitalization.Sentences,
            )
            Sheet.EDIT_TODO -> SheetSpec(
                title = stringResource(R.string.edit_todo),
                label = stringResource(R.string.todo_label),
                confirm = stringResource(R.string.save),
                capitalization = KeyboardCapitalization.Sentences,
                delete = stringResource(R.string.delete),
            )
            Sheet.NEW_PROJECT -> SheetSpec(
                title = stringResource(R.string.new_project),
                label = stringResource(R.string.project_label),
                confirm = stringResource(R.string.save),
                capitalization = KeyboardCapitalization.Words,
            )
            Sheet.EDIT_PROJECT -> SheetSpec(
                title = stringResource(R.string.edit_project),
                label = stringResource(R.string.project_label),
                confirm = stringResource(R.string.save),
                capitalization = KeyboardCapitalization.Words,
                delete = stringResource(R.string.delete_project),
                deleteAsk = if (projectTodos > 0) {
                    pluralStringResource(R.plurals.delete_project_with, projectTodos, projectTodos)
                } else {
                    null
                },
                deleteRefusal = if (keepOne) stringResource(R.string.keep_one_project) else null,
            )
            else -> null
        }
        BottomSheet(
            spec = spec,
            session = sheetSession,
            initialText = sheetText,
            onDismiss = { sheet = Sheet.NONE },
            onConfirm = { text ->
                val kind = sheet
                sheet = Sheet.NONE
                when (kind) {
                    Sheet.NEW_TODO -> if (text.isNotBlank()) reveal = vm.add(text, sheetTarget)
                    Sheet.EDIT_TODO -> vm.edit(sheetTarget, text)
                    Sheet.NEW_PROJECT -> vm.addProject(text)?.let { currentId = it }
                    Sheet.EDIT_PROJECT -> vm.renameProject(sheetTarget, text)
                }
            },
            onDelete = {
                val kind = sheet
                sheet = Sheet.NONE
                when (kind) {
                    Sheet.EDIT_TODO -> delete(sheetTarget)
                    Sheet.EDIT_PROJECT -> {
                        val i = list.projects.indexOfFirst { it.id == sheetTarget }
                        val next = list.projects.getOrNull(i + 1) ?: list.projects.getOrNull(i - 1)
                        if (next != null) currentId = next.id
                        vm.deleteProject(sheetTarget)
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TitleBar(
    scrollBehavior: TopAppBarScrollBehavior,
    menuOpen: Boolean,
    onMenu: (Boolean) -> Unit,
    showDone: Boolean,
    onShowDone: () -> Unit,
    onNewProject: () -> Unit,
) {
    LargeTopAppBar(
        title = { Text(stringResource(R.string.app_name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        actions = {
            Box {
                IconButton(onClick = { onMenu(true) }) {
                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more_options))
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { onMenu(false) },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.show_done)) },
                        leadingIcon = { Checkbox(checked = showDone, onCheckedChange = null) },
                        onClick = onShowDone,
                        modifier = Modifier.semantics {
                            role = Role.Checkbox
                            toggleableState = ToggleableState(showDone)
                        },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.new_project)) },
                        leadingIcon = {
                            Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        onClick = onNewProject,
                    )
                }
            }
        },
        // Grows with the phone's text size so the title is never cut off.
        expandedHeight = 64.dp + 72.dp * LocalDensity.current.fontScale.coerceAtLeast(1f),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
        scrollBehavior = scrollBehavior,
    )
}

/** The row of projects under the title, each with its number of to-dos left. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProjectChips(
    projects: List<Project>,
    current: Long,
    count: (Long) -> Int,
    onTap: (Project) -> Unit,
    onHold: (Project) -> Unit,
) {
    val rowState = rememberLazyListState()
    val index = projects.indexOfFirst { it.id == current }
    LaunchedEffect(current, projects.size) {
        val info = rowState.layoutInfo
        val item = info.visibleItemsInfo.find { it.index == index }
        val fullyVisible = item != null && item.offset >= info.viewportStartOffset &&
            item.offset + item.size <= info.viewportEndOffset
        if (index >= 0 && !fullyVisible) rowState.animateScrollToItem(index)
    }
    val holdLabel = stringResource(R.string.rename_or_delete)
    LazyRow(
        state = rowState,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        items(projects, key = { it.id }) { p ->
            val selected = p.id == current
            val bg by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                tween(300, easing = IosEasing),
                label = "chip",
            )
            val ink = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .animateItem()
                    .minimumInteractiveComponentSize()
                    .shadow(2.dp, CircleShape, ambientColor = WarmShadow, spotColor = WarmShadow)
                    .clip(CircleShape)
                    .background(bg)
                    .combinedClickable(
                        onClick = { onTap(p) },
                        onLongClick = { onHold(p) },
                        onLongClickLabel = holdLabel,
                    )
                    .semantics { this.selected = selected; role = Role.Tab }
                    .heightIn(min = 42.dp)
                    .padding(horizontal = 15.dp),
            ) {
                Text(
                    p.name,
                    color = ink,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 220.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    count(p.id).toString(),
                    color = if (selected) ink.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                )
            }
        }
    }
}

/** "6 to-dos": the current project's to-dos left. Done ones never count. */
@Composable
private fun CountLine(open: Int) {
    Text(
        pluralStringResource(R.plurals.todo_count, open, open),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 4.dp),
    )
}

/** One project's to-dos, and its done ones when they are shown. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProjectPane(
    list: TodoList,
    project: Project,
    showDone: Boolean,
    finishing: Set<Long>,
    reveal: Long?,
    onRevealed: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onTick: (Todo, Boolean) -> Unit,
    onEdit: (Todo) -> Unit,
    onDelete: (Long) -> Unit,
    onMove: (Long, Long) -> Unit,
    onNudge: (Long, Int) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val open = list.openIn(project.id)
    val done = list.finishedIn(project.id)
    val lazyListState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(lazyListState) { from, to ->
        // Only open to-dos (keyed by their Long id) take part in reordering.
        val fromId = from.key as? Long
        val toId = to.key as? Long
        if (fromId != null && toId != null) {
            onMove(fromId, toId)
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
    }

    // A new to-do takes its place at once but stays invisible; the list glides up to it, and
    // once the list is still it fades and drifts in.
    val revealing = reveal != null && open.any { it.id == reveal }
    val enter = remember(reveal) { Animatable(if (revealing) 0f else 1f) }
    val glow = remember(reveal) { Animatable(0f) }
    LaunchedEffect(reveal) {
        if (!revealing) return@LaunchedEffect
        waitMillis(120) // the sheet starts moving away first, then the list follows
        coroutineScope {
            launch { lazyListState.glideToTop(density.density) }
            launch { scrollBehavior.state.let { s -> Animatable(s.heightOffset).animateTo(0f, tween(520, easing = GlideEasing)) { s.heightOffset = value } } }
        }
        coroutineScope {
            launch { enter.animateTo(1f, tween(560, easing = EnterEasing)) }
            launch {
                waitMillis(180)
                glow.animateTo(1f, tween(270, easing = LinearEasing))
                glow.animateTo(0f, tween(1530, easing = IosEasing))
            }
        }
        onRevealed()
    }

    if (open.isEmpty() && (!showDone || done.isEmpty())) {
        EmptyList(project.name, Modifier.fillMaxSize())
        return
    }
    val lastIndex = open.lastIndex
    LazyColumn(
        state = lazyListState,
        // Room at the bottom so the last to-do never hides behind the New to-do button.
        contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
        modifier = Modifier.fillMaxSize().testTag("todo-list"),
    ) {
        if (open.isEmpty()) {
            item(key = ALL_CLEAR) {
                Text(
                    stringResource(R.string.all_done),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp).animateItem(),
                )
            }
        }
        itemsIndexed(open, key = { _, todo -> todo.id }) { position, todo ->
            val isNew = todo.id == reveal
            ReorderableItem(reorderState, key = todo.id) { isDragging ->
                SwipeToDelete(onDelete = { onDelete(todo.id) }) {
                    TodoRow(
                        todo = todo,
                        isDragging = isDragging,
                        finishing = todo.id in finishing,
                        glow = if (isNew) glow.value else 0f,
                        onFinished = { onTick(todo, it) },
                        onEdit = { onEdit(todo) },
                        onDelete = { onDelete(todo.id) },
                        onMoveUp = if (position > 0) ({ onNudge(todo.id, -1) }) else null,
                        onMoveDown = if (position < lastIndex) ({ onNudge(todo.id, 1) }) else null,
                        dragHandle = {
                            IconButton(
                                onClick = {},
                                modifier = Modifier.draggableHandle(
                                    onDragStarted = {
                                        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                    },
                                    onDragStopped = {
                                        haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                    },
                                ),
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_drag_handle),
                                    contentDescription = stringResource(R.string.drag_to_reorder),
                                    tint = MaterialTheme.colorScheme.outline,
                                )
                            }
                        },
                        modifier = Modifier
                            .then(
                                if (isNew) {
                                    Modifier.graphicsLayer {
                                        val p = enter.value
                                        alpha = p
                                        translationY = (1f - p) * -6.dp.toPx()
                                        scaleX = 0.985f + 0.015f * p
                                        scaleY = scaleX
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .longPressDraggableHandle(
                                onDragStarted = {
                                    haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                },
                                onDragStopped = {
                                    haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                },
                            ),
                    )
                }
            }
        }
        if (showDone && done.isNotEmpty()) {
            item(key = FINISHED_HEADER) {
                DoneHeader(
                    count = done.size,
                    modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null),
                )
            }
            items(done, key = { "finished-${it.id}" }) { todo ->
                Box(Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)) {
                    SwipeToDelete(onDelete = { onDelete(todo.id) }) {
                        TodoRow(
                            todo = todo,
                            isDragging = false,
                            finishing = false,
                            glow = 0f,
                            onFinished = { onTick(todo, it) },
                            onEdit = { onEdit(todo) },
                            onDelete = { onDelete(todo.id) },
                            dragHandle = null,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Scrolls to the top with a long, soft ease-out instead of the default spring. The distance to
 * rows above the screen isn't measured yet, so it is estimated from the rows on screen; a small
 * leftover is finished off afterwards.
 */
private suspend fun LazyListState.glideToTop(density: Float) {
    if (firstVisibleItemIndex == 0 && firstVisibleItemScrollOffset == 0) return
    val visible = layoutInfo.visibleItemsInfo
    val average = if (visible.isEmpty()) 0.0 else visible.map { it.size }.average()
    val distance = (firstVisibleItemIndex * average + firstVisibleItemScrollOffset).toFloat()
    val duration = (420 + distance / density * 0.18f).roundToInt().coerceIn(520, 950)
    animateScrollBy(-distance * 1.04f, tween(duration, easing = GlideEasing))
    if (firstVisibleItemIndex != 0 || firstVisibleItemScrollOffset != 0) animateScrollToItem(0)
}

/** The soft "New to-do" pill centred above the gesture bar. Screen readers hear "Add a to-do". */
@Composable
private fun NewTodoButton(onClick: () -> Unit) {
    val name = stringResource(R.string.add_todo)
    val shape = CircleShape
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .shadow(10.dp, shape, ambientColor = WarmShadow, spotColor = WarmShadow)
            .height(52.dp)
            .semantics { contentDescription = name },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 20.dp, end = 24.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.new_todo_button), style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp))
        }
    }
}

@Composable
private fun EmptyList(projectName: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.empty_title, projectName),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.empty_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DoneHeader(count: Int, modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.done_heading, count),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 24.dp, bottom = 4.dp, start = 20.dp, end = 20.dp)
            .semantics { heading() },
    )
}

@Composable
private fun SwipeToDelete(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val state = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = state,
        onDismiss = { onDelete() },
        backgroundContent = {
            val towardsEnd = state.dismissDirection == SwipeToDismissBoxValue.StartToEnd
            Box(
                contentAlignment = if (towardsEnd) Alignment.CenterStart else Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MyListExtraColors.swipeDelete(isSystemInDarkTheme()))
                    .padding(horizontal = 24.dp),
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White)
            }
        },
    ) {
        content()
    }
}

@Composable
private fun TodoRow(
    todo: Todo,
    isDragging: Boolean,
    finishing: Boolean,
    glow: Float,
    onFinished: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    dragHandle: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
) {
    val moveUpLabel = stringResource(R.string.move_up)
    val moveDownLabel = stringResource(R.string.move_down)
    val deleteLabel = stringResource(R.string.delete)
    val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp, label = "drag elevation")
    val done = todo.isFinished || finishing
    val checkboxName = stringResource(if (done) R.string.mark_not_finished else R.string.mark_finished, todo.text)

    // The Burst: the circle pops, amber sparks fly out, a line strikes the text through, then
    // the row fades. The list takes the to-do away when it has played (see ListScreen).
    val strike = remember { Animatable(if (todo.isFinished) 1f else 0f) }
    val sparks = remember { Animatable(0f) }
    val pop = remember { Animatable(1f) }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(finishing) {
        if (!finishing) {
            if (!todo.isFinished) strike.snapTo(0f)
            sparks.snapTo(0f); pop.snapTo(1f); fade.snapTo(1f)
            return@LaunchedEffect
        }
        coroutineScope {
            launch {
                pop.animateTo(1.35f, tween(140, easing = OutCubic))
                pop.animateTo(1f, tween(220, easing = OutBack))
            }
            launch { sparks.animateTo(1f, tween(520, easing = OutExpo)) }
            launch { strike.animateTo(1f, tween(260, easing = OutCubic)) }
        }
        fade.animateTo(0f, tween(240, delayMillis = 380, easing = InQuad))
    }

    val accent = MaterialTheme.colorScheme.primary
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val background = MaterialTheme.colorScheme.background
    // No card: a plain row on the page, with a hairline under the text, like a paper checklist.
    // It only lifts (with a shadow) while it is being dragged.
    Surface(
        color = if (glow > 0f) lerp(background, accent, 0.18f * glow) else background,
        shadowElevation = elevation,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = fade.value
                val s = 0.96f + 0.04f * fade.value
                scaleX = s
                scaleY = s
            },
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .testTag("row-${todo.id}")
                    // Built only when a screen reader asks, not on every change to the list.
                    .semantics {
                        customActions = buildList {
                            if (onMoveUp != null) add(CustomAccessibilityAction(moveUpLabel) { onMoveUp(); true })
                            if (onMoveDown != null) add(CustomAccessibilityAction(moveDownLabel) { onMoveDown(); true })
                            add(CustomAccessibilityAction(deleteLabel) { onDelete(); true })
                        }
                    }
                    .padding(start = 8.dp, end = 4.dp),
            ) {
                // 48dp touch area with the 24dp circle in its middle: the circle sits 20dp in.
                TickCircle(
                    checked = done,
                    onCheckedChange = onFinished,
                    description = checkboxName,
                    pop = pop.value,
                    sparks = sparks.value,
                    modifier = Modifier.testTag("tick-${todo.id}"),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = todo.text,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (done) FontWeight.Normal else FontWeight.SemiBold,
                    color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    onTextLayout = { layout = it },
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClickLabel = stringResource(R.string.edit)) { onEdit() }
                        .padding(vertical = 18.dp)
                        .drawWithContent {
                            drawContent()
                            val l = layout ?: return@drawWithContent
                            val p = strike.value
                            if (p <= 0f) return@drawWithContent
                            val over = 3.dp.toPx()
                            for (line in 0 until l.lineCount) {
                                val y = l.getLineTop(line) + (l.getLineBottom(line) - l.getLineTop(line)) * 0.52f
                                val start = l.getLineLeft(line) - over
                                val width = l.getLineRight(line) - l.getLineLeft(line) + 2 * over
                                drawLine(
                                    accent,
                                    Offset(start, y),
                                    Offset(start + width * p, y),
                                    strokeWidth = 2.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        },
                )
                if (dragHandle != null) {
                    dragHandle()
                } else {
                    Spacer(Modifier.size(16.dp))
                }
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(start = 62.dp),
            )
        }
    }
}

/**
 * The round tick box: an empty ring, filled with the accent and a tick once the to-do is done.
 * [pop] scales the circle and [sparks] (0 to 1) throws ten amber sparks out of it, for the Burst.
 * Screen readers hear a checkbox named after the to-do.
 */
@Composable
private fun TickCircle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String,
    pop: Float,
    sparks: Float,
    modifier: Modifier = Modifier,
) {
    val ring = MaterialTheme.colorScheme.outline
    val fill = MaterialTheme.colorScheme.primary
    val tick = MaterialTheme.colorScheme.onPrimary
    val filled by animateFloatAsState(if (checked) 1f else 0f, tween(180), label = "tick fill")
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                role = Role.Checkbox,
                interactionSource = null,
                indication = ripple(bounded = false, radius = 22.dp),
            )
            .semantics { contentDescription = description },
    ) {
        Canvas(Modifier.size(24.dp)) {
            if (sparks > 0f && sparks < 1f) {
                val n = 10
                for (i in 0 until n) {
                    val angle = i / n.toFloat() * 2 * PI
                    val reach = (22 + (i % 2) * 8).dp.toPx() * sparks
                    drawCircle(
                        fill.copy(alpha = 1f - sparks),
                        radius = 3.dp.toPx() * 1.2f * (1f - sparks),
                        center = center + Offset((cos(angle) * reach).toFloat(), (sin(angle) * reach).toFloat()),
                    )
                }
            }
            val stroke = 2.dp.toPx()
            val radius = size.minDimension / 2f * pop
            if (filled < 1f) drawCircle(ring, radius = radius - stroke / 2f, style = Stroke(stroke))
            if (filled > 0f) {
                drawCircle(fill, radius = radius * filled)
                val path = Path().apply {
                    moveTo(center.x + (0.28f - 0.5f) * size.width * pop, center.y + (0.52f - 0.5f) * size.height * pop)
                    lineTo(center.x + (0.44f - 0.5f) * size.width * pop, center.y + (0.67f - 0.5f) * size.height * pop)
                    lineTo(center.x + (0.73f - 0.5f) * size.width * pop, center.y + (0.36f - 0.5f) * size.height * pop)
                }
                drawPath(
                    path,
                    tick.copy(alpha = filled),
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

/** What the bottom sheet shows: for a to-do or a project. */
private class SheetSpec(
    val title: String,
    val label: String,
    val confirm: String,
    val capitalization: KeyboardCapitalization,
    /** The delete button's text; no button when null. */
    val delete: String? = null,
    /** Asked on the button before deleting; deletes at once when null. */
    val deleteAsk: String? = null,
    /** Shown on the button instead of deleting. */
    val deleteRefusal: String? = null,
)

/**
 * The sheet for adding or editing a to-do or a project, shown while [spec] is set. It is drawn in
 * the app's own window rather than a new one, and sits on top of the keyboard, so it rises together
 * with the keyboard instead of opening first and then being pushed up by it.
 */
@Composable
private fun BottomSheet(
    spec: SheetSpec?,
    session: Int,
    initialText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onDelete: () -> Unit,
) {
    // Keeps showing the last contents while the sheet slides away.
    var shown by remember { mutableStateOf(spec) }
    if (spec != null) shown = spec
    val open = spec != null
    val keyboard = LocalSoftwareKeyboardController.current
    val close = {
        keyboard?.hide()
        onDismiss()
    }
    BackHandler(enabled = open, onBack = close)

    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(visible = open, enter = fadeIn(tween(150)), exit = fadeOut(tween(150))) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                    .pointerInput(Unit) { detectTapGestures { close() } }
                    .clearAndSetSemantics {},
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = slideInVertically(tween(200)) { it },
            exit = slideOutVertically(tween(150)) { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val s = shown ?: return@AnimatedVisibility
            key(session) {
                SheetContent(
                    spec = s,
                    initialText = initialText,
                    onDismiss = close,
                    onConfirm = { text ->
                        keyboard?.hide()
                        onConfirm(text)
                    },
                    onDelete = {
                        keyboard?.hide()
                        onDelete()
                    },
                )
            }
        }
    }
}

@Composable
private fun SheetContent(
    spec: SheetSpec,
    initialText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onDelete: () -> Unit,
) {
    var value by rememberSaveable(stateSaver = TextFieldValueSaver) {
        mutableStateOf(TextFieldValue(initialText, selection = TextRange(initialText.length)))
    }
    val focus = remember { FocusRequester() }
    val canSave = value.text.isNotBlank()
    LaunchedEffect(Unit) { focus.requestFocus() }
    var deleteText by remember { mutableStateOf(spec.delete) }
    var armed by remember { mutableStateOf(false) }

    // Pull the sheet down to close it.
    val scope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }
    var height by remember { mutableIntStateOf(0) }
    val dragState = rememberDraggableState { delta ->
        scope.launch { dragOffset.snapTo((dragOffset.value + delta).coerceAtLeast(0f)) }
    }

    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { height = it.height }
            .offset { IntOffset(0, dragOffset.value.roundToInt()) }
            .draggable(
                state = dragState,
                orientation = Orientation.Vertical,
                onDragStopped = { velocity ->
                    if (dragOffset.value > height / 3f || velocity > 1500f) {
                        onDismiss()
                    } else {
                        dragOffset.animateTo(0f)
                    }
                },
            )
            .semantics { paneTitle = spec.title },
    ) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Box(
                Modifier
                    .padding(vertical = 16.dp)
                    .align(Alignment.CenterHorizontally)
                    .size(width = 32.dp, height = 4.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(2.dp)),
            )
            Text(spec.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(spec.label) },
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
                keyboardOptions = KeyboardOptions(capitalization = spec.capitalization, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (canSave) onConfirm(value.text) }),
                singleLine = spec.capitalization == KeyboardCapitalization.Words,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            Spacer(Modifier.height(16.dp))
            // No Cancel: back, tapping outside or pulling the panel down closes it.
            Row(verticalAlignment = Alignment.CenterVertically) {
                val label = deleteText
                if (label != null) {
                    TextButton(
                        onClick = {
                            when {
                                spec.deleteRefusal != null -> deleteText = spec.deleteRefusal
                                spec.deleteAsk != null && !armed -> { armed = true; deleteText = spec.deleteAsk }
                                else -> onDelete()
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.heightIn(min = 48.dp).weight(1f, fill = false),
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(label)
                    }
                }
                Spacer(Modifier.weight(0.01f).widthIn(min = 8.dp))
                Button(
                    onClick = { onConfirm(value.text) },
                    enabled = canSave,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    contentPadding = PaddingValues(horizontal = 28.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(spec.confirm)
                }
            }
        }
    }
}
