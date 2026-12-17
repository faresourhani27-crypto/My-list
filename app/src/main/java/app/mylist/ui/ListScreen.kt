package app.mylist.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.text.input.TextFieldValue.Companion.Saver as TextFieldValueSaver
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.ripple
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import app.mylist.ui.theme.MyListExtraColors
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mylist.R
import app.mylist.data.Todo
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** The id the bottom sheet is opened with to add a new to-do; saved to-dos start at 1. */
private const val NEW_TODO = 0L
private const val FINISHED_HEADER = "finished-header"
private const val ALL_CLEAR = "all-clear"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(vm: ListViewModel) {
    val list by vm.list.collectAsStateWithLifecycle()
    val saveFailed by vm.saveFailed.collectAsStateWithLifecycle()
    // Finished to-dos start hidden each time the app opens, until the person turns them on.
    var showFinished by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingText by rememberSaveable { mutableStateOf("") }
    // Counts sheet openings, so each one starts with fresh text.
    var sheetSession by rememberSaveable { mutableIntStateOf(0) }
    fun openSheet(id: Long, text: String) {
        sheetSession++
        editingId = id
        editingText = text
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val deletedMessage = stringResource(R.string.deleted)
    val undoLabel = stringResource(R.string.undo)
    fun delete(id: Long) {
        if (!vm.delete(id)) return
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(deletedMessage, undoLabel, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) vm.undoDelete()
        }
    }

    val lazyListState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(lazyListState) { from, to ->
        // Only open to-dos (keyed by their Long id) take part in reordering.
        val fromId = from.key as? Long
        val toId = to.key as? Long
        if (fromId != null && toId != null) {
            vm.move(fromId, toId)
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
    }

    val sheetOpen = editingId != null
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                // While the sheet is open, screen readers only see the sheet.
                .then(if (sheetOpen) Modifier.clearAndSetSemantics {} else Modifier),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                LargeTopAppBar(
                    title = {
                        Column {
                            Text(stringResource(R.string.app_name))
                            // The count sits under the big title; it goes when the bar collapses.
                            if (scrollBehavior.state.collapsedFraction < 0.5f) {
                                CountLine(
                                    open = list.open.size,
                                    finished = if (showFinished) list.finished.size else 0,
                                )
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more_options))
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.show_finished)) },
                                    leadingIcon = { Checkbox(checked = showFinished, onCheckedChange = null) },
                                    onClick = {
                                        showFinished = !showFinished
                                        menuOpen = false
                                    },
                                    modifier = Modifier.semantics {
                                        role = Role.Checkbox
                                        toggleableState = ToggleableState(showFinished)
                                    },
                                )
                            }
                        }
                    },
                    // Grows with the phone's text size so the title and count are never cut off.
                    expandedHeight = 64.dp + 104.dp * LocalDensity.current.fontScale.coerceAtLeast(1f),
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background,
                    ),
                    scrollBehavior = scrollBehavior,
                )
            },
            floatingActionButton = {
                NewTodoButton(onClick = { openSheet(NEW_TODO, "") })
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
                if (list.open.isEmpty() && list.finished.isEmpty()) {
                    EmptyList(Modifier.weight(1f))
                    return@Column
                }
                LazyColumn(
                    state = lazyListState,
                    // Room at the bottom so the last to-do never hides behind the New to-do button.
                    contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    if (list.open.isEmpty()) {
                        item(key = ALL_CLEAR) {
                            Text(
                                stringResource(R.string.all_done),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp).animateItem(),
                            )
                        }
                    }
                    val lastIndex = list.open.lastIndex
                    itemsIndexed(list.open, key = { _, todo -> todo.id }) { position, todo ->
                        ReorderableItem(reorderState, key = todo.id) { isDragging ->
                            SwipeToDelete(onDelete = { delete(todo.id) }) {
                                TodoRow(
                                    todo = todo,
                                    isDragging = isDragging,
                                    onFinished = { vm.setFinished(todo.id, it) },
                                    onEdit = { openSheet(todo.id, todo.text) },
                                    onDelete = { delete(todo.id) },
                                    onMoveUp = if (position > 0) ({ vm.nudge(todo.id, -1) }) else null,
                                    onMoveDown = if (position < lastIndex) ({ vm.nudge(todo.id, 1) }) else null,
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
                                    modifier = Modifier.longPressDraggableHandle(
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
                    if (showFinished && list.finished.isNotEmpty()) {
                        item(key = FINISHED_HEADER) {
                            FinishedHeader(
                                modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null),
                            )
                        }
                        items(list.finished, key = { "finished-${it.id}" }) { todo ->
                            Box(Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)) {
                                SwipeToDelete(onDelete = { delete(todo.id) }) {
                                    TodoRow(
                                        todo = todo,
                                        isDragging = false,
                                        onFinished = { vm.setFinished(todo.id, it) },
                                        onEdit = { openSheet(todo.id, todo.text) },
                                        onDelete = { delete(todo.id) },
                                        dragHandle = null,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        TodoSheet(
            id = editingId,
            session = sheetSession,
            initialText = editingText,
            onDismiss = { editingId = null },
            onSave = { id, text ->
                if (id == NEW_TODO) vm.add(text) else vm.edit(id, text)
                editingId = null
            },
            onDelete = { id ->
                editingId = null
                delete(id)
            },
        )
    }
}

/** "6 to-dos", or "4 to-dos, 2 finished" while finished ones are shown. Hidden ones never count. */
@Composable
private fun CountLine(open: Int, finished: Int) {
    val openText = pluralStringResource(R.plurals.todo_count, open, open)
    Text(
        if (finished > 0) pluralStringResource(R.plurals.count_with_finished, finished, openText, finished) else openText,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 2.dp),
    )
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

private val WarmShadow = Color(0xFF8A5A00)

@Composable
private fun EmptyList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.empty_title),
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
private fun FinishedHeader(modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.finished_heading),
        style = MaterialTheme.typography.titleSmall,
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
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.White,
                )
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
    val checkboxName = stringResource(
        if (todo.isFinished) R.string.mark_not_finished else R.string.mark_finished,
        todo.text,
    )
    // No card: a plain row on the page, with a hairline under the text, like a paper checklist.
    // It only lifts (with a shadow) while it is being dragged.
    Surface(
        color = MaterialTheme.colorScheme.background,
        shadowElevation = elevation,
        modifier = modifier.fillMaxWidth(),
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
                    checked = todo.isFinished,
                    onCheckedChange = onFinished,
                    description = checkboxName,
                    modifier = Modifier.testTag("tick-${todo.id}"),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = todo.text,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (todo.isFinished) FontWeight.Normal else FontWeight.SemiBold,
                    textDecoration = if (todo.isFinished) TextDecoration.LineThrough else null,
                    color = if (todo.isFinished) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClickLabel = stringResource(R.string.edit)) { onEdit() }
                        .padding(vertical = 18.dp),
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
 * Screen readers hear a checkbox named after the to-do.
 */
@Composable
private fun TickCircle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String,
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
            val stroke = 2.dp.toPx()
            val radius = size.minDimension / 2f
            if (filled < 1f) drawCircle(ring, radius = radius - stroke / 2f, style = Stroke(stroke))
            if (filled > 0f) {
                drawCircle(fill, radius = radius * filled)
                val path = Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.67f)
                    lineTo(size.width * 0.73f, size.height * 0.36f)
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

/**
 * The sheet for adding or editing a to-do, shown while [id] is set. It is drawn in the app's own
 * window rather than a new one, and sits on top of the keyboard, so it rises together with the
 * keyboard instead of opening first and then being pushed up by it.
 */
@Composable
private fun TodoSheet(
    id: Long?,
    session: Int,
    initialText: String,
    onDismiss: () -> Unit,
    onSave: (id: Long, text: String) -> Unit,
    onDelete: (id: Long) -> Unit,
) {
    // Keeps showing the last to-do while the sheet slides away.
    var shownId by remember { mutableLongStateOf(id ?: NEW_TODO) }
    if (id != null) shownId = id
    val open = id != null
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
            key(session) {
                SheetContent(
                    isNew = shownId == NEW_TODO,
                    initialText = initialText,
                    onDismiss = close,
                    onSave = { text ->
                        keyboard?.hide()
                        onSave(shownId, text)
                    },
                    onDelete = {
                        keyboard?.hide()
                        onDelete(shownId)
                    },
                )
            }
        }
    }
}

@Composable
private fun SheetContent(
    isNew: Boolean,
    initialText: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
) {
    var value by rememberSaveable(stateSaver = TextFieldValueSaver) {
        mutableStateOf(TextFieldValue(initialText, selection = TextRange(initialText.length)))
    }
    val focus = remember { FocusRequester() }
    val canSave = value.text.isNotBlank()
    LaunchedEffect(Unit) { focus.requestFocus() }

    // Pull the sheet down to close it.
    val scope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }
    var height by remember { mutableIntStateOf(0) }
    val dragState = rememberDraggableState { delta ->
        scope.launch { dragOffset.snapTo((dragOffset.value + delta).coerceAtLeast(0f)) }
    }
    val title = stringResource(if (isNew) R.string.new_todo else R.string.edit_todo)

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
            .semantics { paneTitle = title },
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
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(stringResource(R.string.todo_label)) },
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canSave) onSave(value.text) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            Spacer(Modifier.height(16.dp))
            // No Cancel: back, tapping outside or pulling the panel down closes it.
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isNew) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.delete))
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { onSave(value.text) },
                    enabled = canSave,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    contentPadding = PaddingValues(horizontal = 28.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(if (isNew) R.string.add else R.string.save))
                }
            }
        }
    }
}
