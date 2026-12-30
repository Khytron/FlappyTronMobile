package com.khytron.flappytron.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khytron.flappytron.data.FlashcardDeck
import com.khytron.flappytron.data.FlashcardRepository
import com.khytron.flappytron.game.QuizQuestion

@Composable
internal fun PixelFlashcardsIconButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderCol = PanelBorder
    val parchmentCol = PanelParchment
    val darkTextCol = FlappyDarkText
    RetroSquareIconButton(
        size = size,
        contentDescription = "Flashcards",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        // Back amber card
        drawRect(ArcadeAmber, topLeft = Offset(2.0f * u, 0.8f * u), size = Size(6.8f * u, 6.2f * u))
        drawRect(borderCol, topLeft = Offset(2.0f * u, 0.8f * u), size = Size(6.8f * u, 0.9f * u))
        // Front parchment card with purple top header band and crisp text bars
        drawRect(parchmentCol, topLeft = Offset(0.8f * u, 2.4f * u), size = Size(7.4f * u, 6.6f * u))
        drawRect(ArcadePurple, topLeft = Offset(0.8f * u, 2.4f * u), size = Size(7.4f * u, 1.8f * u))
        // Border around front card
        drawRect(borderCol, topLeft = Offset(0.8f * u, 2.4f * u), size = Size(7.4f * u, 0.7f * u))
        drawRect(borderCol, topLeft = Offset(0.8f * u, 8.3f * u), size = Size(7.4f * u, 0.7f * u))
        drawRect(borderCol, topLeft = Offset(0.8f * u, 2.4f * u), size = Size(0.7f * u, 6.6f * u))
        drawRect(borderCol, topLeft = Offset(7.5f * u, 2.4f * u), size = Size(0.7f * u, 6.6f * u))
        // Card text lines
        drawRect(darkTextCol, topLeft = Offset(2.2f * u, 5.2f * u), size = Size(4.6f * u, 0.85f * u))
        drawRect(darkTextCol, topLeft = Offset(2.2f * u, 6.7f * u), size = Size(3.2f * u, 0.85f * u))
    }
}

private enum class FlashcardScreenMode {
    DECK_LIST,
    CREATE_DECK,
    IMPORT_DECK,
    SHARE_DECK,
    DECK_DETAIL,
    EDIT_QUESTION,
}

@Composable
internal fun FlashcardsOverlay(
    repository: FlashcardRepository,
    pixelFont: FontFamily,
    onDeckActivatedOrEdited: () -> Unit,
    onClose: () -> Unit,
) {
    var mode by remember { mutableStateOf(FlashcardScreenMode.DECK_LIST) }
    var decks by remember { mutableStateOf(repository.getAllDecks()) }
    var activeDeckId by remember { mutableStateOf(repository.getActiveDeckId()) }
    var selectedDeckId by remember { mutableStateOf<String?>(null) }

    // Create-deck form state
    var newDeckTitle by remember { mutableStateOf("") }
    var createDeckError by remember { mutableStateOf<String?>(null) }

    // Delete-deck inline confirm state
    var pendingDeleteDeckId by remember { mutableStateOf<String?>(null) }

    // Import / Share deck code state
    var importCodeText by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }
    var shareCodeText by remember { mutableStateOf("") }
    var shareCopied by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Deck-detail state
    var searchQuery by remember { mutableStateOf("") }
    var expandedCardIndices by remember { mutableStateOf(setOf<Int>()) }
    var pendingDeleteQuestionIdx by remember { mutableStateOf<Int?>(null) }

    // Add / Edit question form state
    var editingQuestionIndex by remember { mutableIntStateOf(-1) }
    var qPrompt by remember { mutableStateOf("") }
    var qAnswers by remember { mutableStateOf("") }
    var qHint by remember { mutableStateOf("") }
    var qError by remember { mutableStateOf<String?>(null) }

    fun refreshState(notifyGame: Boolean = false) {
        decks = repository.getAllDecks()
        activeDeckId = repository.getActiveDeckId()
        if (notifyGame) {
            onDeckActivatedOrEdited()
        }
    }

    val customCount = (decks.size - 1).coerceAtLeast(0)
    val selectedDeck = decks.firstOrNull { it.id == selectedDeckId }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99162E32))
            .imePadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
        ) {
            when (mode) {
                FlashcardScreenMode.DECK_LIST -> {
                    DeckListContent(
                        decks = decks,
                        customCount = customCount,
                        activeDeckId = activeDeckId,
                        pendingDeleteDeckId = pendingDeleteDeckId,
                        pixelFont = pixelFont,
                        onOpenDeck = { deck ->
                            selectedDeckId = deck.id
                            searchQuery = ""
                            expandedCardIndices = emptySet()
                            pendingDeleteQuestionIdx = null
                            mode = FlashcardScreenMode.DECK_DETAIL
                        },
                        onActivateDeck = { deck ->
                            if (repository.setActiveDeck(deck.id)) {
                                refreshState(notifyGame = true)
                            }
                        },
                        onRequestDeleteDeck = { deckId ->
                            pendingDeleteDeckId = deckId
                        },
                        onConfirmDeleteDeck = { deckId ->
                            repository.deleteDeck(deckId)
                            pendingDeleteDeckId = null
                            refreshState(notifyGame = true)
                        },
                        onCancelDeleteDeck = {
                            pendingDeleteDeckId = null
                        },
                        onNewCardClick = {
                            if (customCount < FlashcardRepository.MAX_CUSTOM_DECKS) {
                                newDeckTitle = ""
                                createDeckError = null
                                mode = FlashcardScreenMode.CREATE_DECK
                            }
                        },
                        onImportClick = {
                            if (customCount < FlashcardRepository.MAX_CUSTOM_DECKS) {
                                importCodeText = ""
                                importError = null
                                mode = FlashcardScreenMode.IMPORT_DECK
                            }
                        },
                        onClose = onClose,
                    )
                }

                FlashcardScreenMode.IMPORT_DECK -> {
                    ImportDeckContent(
                        codeText = importCodeText,
                        errorMessage = importError,
                        pixelFont = pixelFont,
                        onCodeChange = {
                            importCodeText = it
                            importError = null
                        },
                        onPaste = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            if (clipText.isNotBlank()) {
                                importCodeText = clipText.trim()
                                importError = null
                            } else {
                                importError = "Clipboard is empty."
                            }
                        },
                        onCancel = {
                            mode = FlashcardScreenMode.DECK_LIST
                        },
                        onImport = {
                            repository.importDeckCode(importCodeText)
                                .onSuccess { imported ->
                                    refreshState(notifyGame = false)
                                    selectedDeckId = imported.id
                                    searchQuery = ""
                                    expandedCardIndices = emptySet()
                                    pendingDeleteQuestionIdx = null
                                    mode = FlashcardScreenMode.DECK_DETAIL
                                }
                                .onFailure { err ->
                                    importError = err.message ?: "Could not import deck."
                                }
                        },
                    )
                }

                FlashcardScreenMode.SHARE_DECK -> {
                    ShareDeckContent(
                        deckTitle = selectedDeck?.title ?: "Custom Deck",
                        shareCode = shareCodeText,
                        copied = shareCopied,
                        pixelFont = pixelFont,
                        onCopy = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("FlappyTron Deck Code", shareCodeText))
                            shareCopied = true
                        },
                        onSend = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "FlappyTron Deck: ${selectedDeck?.title.orEmpty()}")
                                putExtra(Intent.EXTRA_TEXT, shareCodeText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Flashcard Deck"))
                        },
                        onBack = {
                            mode = FlashcardScreenMode.DECK_DETAIL
                        },
                    )
                }

                FlashcardScreenMode.CREATE_DECK -> {
                    CreateDeckContent(
                        titleText = newDeckTitle,
                        errorMessage = createDeckError,
                        pixelFont = pixelFont,
                        onTitleChange = { raw ->
                            newDeckTitle = raw.take(FlashcardRepository.MAX_DECK_TITLE_LENGTH)
                            createDeckError = null
                        },
                        onCancel = {
                            mode = FlashcardScreenMode.DECK_LIST
                        },
                        onCreate = {
                            repository.createDeck(newDeckTitle)
                                .onSuccess { created ->
                                    refreshState(notifyGame = false)
                                    selectedDeckId = created.id
                                    searchQuery = ""
                                    expandedCardIndices = emptySet()
                                    pendingDeleteQuestionIdx = null
                                    mode = FlashcardScreenMode.DECK_DETAIL
                                }
                                .onFailure { err ->
                                    createDeckError = err.message ?: "Could not create deck."
                                }
                        },
                    )
                }

                FlashcardScreenMode.DECK_DETAIL -> {
                    if (selectedDeck == null) {
                        mode = FlashcardScreenMode.DECK_LIST
                    } else {
                        DeckDetailContent(
                            deck = selectedDeck,
                            isActive = selectedDeck.id == activeDeckId,
                            searchQuery = searchQuery,
                            expandedCardIndices = expandedCardIndices,
                            pendingDeleteQuestionIdx = pendingDeleteQuestionIdx,
                            pixelFont = pixelFont,
                            onSearchChange = { searchQuery = it },
                            onToggleCard = { idx ->
                                expandedCardIndices = if (idx in expandedCardIndices) {
                                    expandedCardIndices - idx
                                } else {
                                    expandedCardIndices + idx
                                }
                            },
                            onActivate = {
                                if (repository.setActiveDeck(selectedDeck.id)) {
                                    refreshState(notifyGame = true)
                                }
                            },
                            onAddQuestion = {
                                editingQuestionIndex = -1
                                qPrompt = ""
                                qAnswers = ""
                                qHint = ""
                                qError = null
                                mode = FlashcardScreenMode.EDIT_QUESTION
                            },
                            onShareDeck = {
                                repository.exportDeckCode(selectedDeck.id)
                                    .onSuccess { code ->
                                        shareCodeText = code
                                        shareCopied = false
                                        mode = FlashcardScreenMode.SHARE_DECK
                                    }
                            },
                            onEditQuestion = { idx, question ->
                                editingQuestionIndex = idx
                                qPrompt = question.prompt
                                qAnswers = question.acceptedAnswers.joinToString(", ")
                                qHint = question.hint
                                qError = null
                                mode = FlashcardScreenMode.EDIT_QUESTION
                            },
                            onRequestDeleteQuestion = { idx ->
                                pendingDeleteQuestionIdx = idx
                            },
                            onConfirmDeleteQuestion = { idx ->
                                repository.deleteQuestion(selectedDeck.id, idx)
                                pendingDeleteQuestionIdx = null
                                expandedCardIndices = expandedCardIndices - idx
                                refreshState(notifyGame = true)
                            },
                            onCancelDeleteQuestion = {
                                pendingDeleteQuestionIdx = null
                            },
                            onBack = {
                                pendingDeleteQuestionIdx = null
                                mode = FlashcardScreenMode.DECK_LIST
                            },
                        )
                    }
                }

                FlashcardScreenMode.EDIT_QUESTION -> {
                    if (selectedDeck == null || selectedDeck.isDefault) {
                        mode = FlashcardScreenMode.DECK_LIST
                    } else {
                        EditQuestionContent(
                            deckTitle = selectedDeck.title,
                            isEditing = editingQuestionIndex >= 0,
                            prompt = qPrompt,
                            answers = qAnswers,
                            hint = qHint,
                            errorMessage = qError,
                            pixelFont = pixelFont,
                            onPromptChange = {
                                qPrompt = it
                                qError = null
                            },
                            onAnswersChange = {
                                qAnswers = it
                                qError = null
                            },
                            onHintChange = {
                                qHint = it
                                qError = null
                            },
                            onCancel = {
                                mode = FlashcardScreenMode.DECK_DETAIL
                            },
                            onSave = {
                                val res = if (editingQuestionIndex >= 0) {
                                    repository.updateQuestion(
                                        selectedDeck.id,
                                        editingQuestionIndex,
                                        qPrompt,
                                        qAnswers,
                                        qHint,
                                    )
                                } else {
                                    repository.addQuestion(
                                        selectedDeck.id,
                                        qPrompt,
                                        qAnswers,
                                        qHint,
                                    )
                                }
                                res.onSuccess {
                                    refreshState(notifyGame = true)
                                    mode = FlashcardScreenMode.DECK_DETAIL
                                }.onFailure { err ->
                                    qError = err.message ?: "Could not save question."
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeckListContent(
    decks: List<FlashcardDeck>,
    customCount: Int,
    activeDeckId: String,
    pendingDeleteDeckId: String?,
    pixelFont: FontFamily,
    onOpenDeck: (FlashcardDeck) -> Unit,
    onActivateDeck: (FlashcardDeck) -> Unit,
    onRequestDeleteDeck: (String) -> Unit,
    onConfirmDeleteDeck: (String) -> Unit,
    onCancelDeleteDeck: () -> Unit,
    onNewCardClick: () -> Unit,
    onImportClick: () -> Unit,
    onClose: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(ArcadePurple, RoundedCornerShape(4.dp))
            .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 5.dp),
    ) {
        Text(
            text = "FLASHCARDS",
            fontFamily = pixelFont,
            fontSize = 24.sp,
            color = Color.White,
        )
    }

    Spacer(modifier = Modifier.height(6.dp))

    Text(
        text = "CUSTOM: $customCount / ${FlashcardRepository.MAX_CUSTOM_DECKS}  •  Tap a deck to browse or edit",
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        color = FlappyDarkText,
        textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(10.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 180.dp, max = 330.dp)
            .background(PanelInset, RoundedCornerShape(6.dp))
            .border(2.dp, PanelBevelBottom, RoundedCornerShape(6.dp))
            .padding(8.dp),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(decks, key = { _, deck -> deck.id }) { _, deck ->
                val isActive = deck.id == activeDeckId
                val confirmingDelete = pendingDeleteDeckId == deck.id
                DeckRow(
                    deck = deck,
                    isActive = isActive,
                    confirmingDelete = confirmingDelete,
                    pixelFont = pixelFont,
                    onClick = { onOpenDeck(deck) },
                    onUseClick = { onActivateDeck(deck) },
                    onDeleteRequest = { onRequestDeleteDeck(deck.id) },
                    onDeleteConfirm = { onConfirmDeleteDeck(deck.id) },
                    onDeleteCancel = onCancelDeleteDeck,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    val atLimit = customCount >= FlashcardRepository.MAX_CUSTOM_DECKS
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RetroAccentButton(
            label = if (atLimit) "MAX 10/10" else "+ NEW",
            pixelFont = pixelFont,
            backgroundColor = if (atLimit) PanelBevelBottom else ArcadeAmber,
            textColor = if (atLimit) FlappyDarkText else Color.White,
            onClick = onNewCardClick,
            modifier = Modifier.weight(1f),
        )
        RetroAccentButton(
            label = "IMPORT",
            pixelFont = pixelFont,
            backgroundColor = if (atLimit) PanelBevelBottom else ArcadePurple,
            textColor = if (atLimit) FlappyDarkText else Color.White,
            onClick = onImportClick,
            modifier = Modifier.weight(0.95f),
        )
        RetroAccentButton(
            label = "CLOSE",
            pixelFont = pixelFont,
            backgroundColor = ArcadeGreen,
            onClick = onClose,
            modifier = Modifier.weight(0.88f),
        )
    }
}

@Composable
private fun DeckRow(
    deck: FlashcardDeck,
    isActive: Boolean,
    confirmingDelete: Boolean,
    pixelFont: FontFamily,
    onClick: () -> Unit,
    onUseClick: () -> Unit,
    onDeleteRequest: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
) {
    val rowBg = if (isActive) SelfHighlightRow else PanelParchment
    val rowBorder = if (isActive) ArcadeAmber else PanelBevelBottom

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg, RoundedCornerShape(6.dp))
            .border(1.5.dp, rowBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deck.title,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = FlappyDarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val qCount = deck.questions.size
                val tag = if (deck.isDefault) "DEFAULT" else "CUSTOM"
                Text(
                    text = "$tag • $qCount card${if (qCount == 1) "" else "s"}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = if (deck.isDefault) ArcadePurple else FlappyDarkText,
                )
            }

            if (isActive) {
                SmallBadge(label = "ACTIVE", bgColor = ArcadeGreen, pixelFont = pixelFont)
            } else if (deck.questions.isNotEmpty()) {
                SmallActionChip(
                    label = "USE",
                    bgColor = ArcadeGreen,
                    pixelFont = pixelFont,
                    onClick = onUseClick,
                )
            } else {
                SmallBadge(label = "EMPTY", bgColor = PanelBevelBottom, textColor = FlappyDarkText, pixelFont = pixelFont)
            }

            if (!deck.isDefault && !confirmingDelete) {
                SmallActionChip(
                    label = "DEL",
                    bgColor = ArcadeCoral,
                    pixelFont = pixelFont,
                    onClick = onDeleteRequest,
                )
            }
        }

        if (confirmingDelete) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Delete this deck?",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = ArcadeCoral,
                    modifier = Modifier.weight(1f),
                )
                SmallActionChip(
                    label = "YES",
                    bgColor = ArcadeCoral,
                    pixelFont = pixelFont,
                    onClick = onDeleteConfirm,
                )
                SmallActionChip(
                    label = "NO",
                    bgColor = PanelBevelBottom,
                    textColor = FlappyDarkText,
                    pixelFont = pixelFont,
                    onClick = onDeleteCancel,
                )
            }
        }
    }
}

@Composable
private fun CreateDeckContent(
    titleText: String,
    errorMessage: String?,
    pixelFont: FontFamily,
    onTitleChange: (String) -> Unit,
    onCancel: () -> Unit,
    onCreate: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(ArcadeAmber, RoundedCornerShape(4.dp))
            .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 5.dp),
    ) {
        Text(
            text = "NEW FLASHCARD DECK",
            fontFamily = pixelFont,
            fontSize = 20.sp,
            color = Color.White,
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
        text = "Give your flashcard deck a name (max ${FlashcardRepository.MAX_DECK_TITLE_LENGTH} chars). You can add questions, answers, and optional hints right after.",
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        color = FlappyDarkText,
        textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(12.dp))

    RetroInputBox(
        value = titleText,
        onValueChange = onTitleChange,
        placeholder = "e.g. Biology Exam, Spanish...",
        singleLine = true,
        imeAction = ImeAction.Done,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = errorMessage.orEmpty(),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = ArcadeCoral,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${titleText.length}/${FlashcardRepository.MAX_DECK_TITLE_LENGTH}",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = FlappyDarkText,
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RetroAccentButton(
            label = "CANCEL",
            pixelFont = pixelFont,
            backgroundColor = PanelBevelBottom,
            textColor = FlappyDarkText,
            onClick = onCancel,
            modifier = Modifier.weight(1f),
        )
        RetroAccentButton(
            label = "CREATE",
            pixelFont = pixelFont,
            backgroundColor = ArcadeGreen,
            onClick = onCreate,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DeckDetailContent(
    deck: FlashcardDeck,
    isActive: Boolean,
    searchQuery: String,
    expandedCardIndices: Set<Int>,
    pendingDeleteQuestionIdx: Int?,
    pixelFont: FontFamily,
    onSearchChange: (String) -> Unit,
    onToggleCard: (Int) -> Unit,
    onActivate: () -> Unit,
    onAddQuestion: () -> Unit,
    onShareDeck: () -> Unit,
    onEditQuestion: (Int, QuizQuestion) -> Unit,
    onRequestDeleteQuestion: (Int) -> Unit,
    onConfirmDeleteQuestion: (Int) -> Unit,
    onCancelDeleteQuestion: () -> Unit,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .background(if (deck.isDefault) ArcadePurple else ArcadeAmber, RoundedCornerShape(4.dp))
                .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text(
                text = deck.title,
                fontFamily = pixelFont,
                fontSize = 18.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!deck.isDefault && deck.questions.isNotEmpty()) {
            SmallActionChip(
                label = "SHARE",
                bgColor = ArcadePurple,
                pixelFont = pixelFont,
                onClick = onShareDeck,
            )
        }
        SmallActionChip(
            label = "BACK",
            bgColor = PanelBevelBottom,
            textColor = FlappyDarkText,
            pixelFont = pixelFont,
            onClick = onBack,
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Use-in-game & Add-Q&A bar
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isActive) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .background(ArcadeGreen, RoundedCornerShape(6.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ACTIVE IN GAME",
                    fontFamily = pixelFont,
                    fontSize = 14.sp,
                    color = Color.White,
                )
            }
        } else {
            val canUse = deck.questions.isNotEmpty()
            RetroAccentButton(
                label = if (canUse) "USE IN GAME" else "ADD A Q&A FIRST",
                pixelFont = pixelFont,
                backgroundColor = if (canUse) ArcadeGreen else PanelBevelBottom,
                textColor = if (canUse) Color.White else FlappyDarkText,
                onClick = { if (canUse) onActivate() },
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp),
            )
        }

        if (!deck.isDefault) {
            RetroAccentButton(
                label = "+ ADD Q&A",
                pixelFont = pixelFont,
                backgroundColor = ArcadeAmber,
                onClick = onAddQuestion,
                modifier = Modifier
                    .weight(0.82f)
                    .height(38.dp),
            )
        }
    }

    if (!deck.isDefault) {
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "Practice mode: PB & Leaderboard require the Default deck",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = AccentPurpleText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    RetroInputBox(
        value = searchQuery,
        onValueChange = onSearchChange,
        placeholder = "Search ${deck.questions.size} cards...",
        singleLine = true,
        imeAction = ImeAction.Search,
    )

    Spacer(modifier = Modifier.height(8.dp))

    val trimmedQuery = searchQuery.trim()
    val filtered = remember(deck.questions, trimmedQuery) {
        deck.questions.mapIndexedNotNull { idx, q ->
            val matches = trimmedQuery.isEmpty() ||
                q.prompt.contains(trimmedQuery, ignoreCase = true) ||
                q.acceptedAnswers.any { it.contains(trimmedQuery, ignoreCase = true) } ||
                q.hint.contains(trimmedQuery, ignoreCase = true)
            if (matches) idx to q else null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp, max = 300.dp)
            .background(PanelInset, RoundedCornerShape(6.dp))
            .border(2.dp, PanelBevelBottom, RoundedCornerShape(6.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (filtered.isEmpty()) {
            Text(
                text = if (deck.questions.isEmpty()) {
                    "No questions yet.\nTap + ADD Q&A to add your first card!"
                } else {
                    "No matching cards found."
                },
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(filtered, key = { _, pair -> "${deck.id}_${pair.first}" }) { _, (originalIdx, question) ->
                    val expanded = originalIdx in expandedCardIndices
                    val confirmingDelete = pendingDeleteQuestionIdx == originalIdx
                    FlashcardItemRow(
                        number = originalIdx + 1,
                        question = question,
                        isEditable = !deck.isDefault,
                        expanded = expanded,
                        confirmingDelete = confirmingDelete,
                        pixelFont = pixelFont,
                        onToggle = { onToggleCard(originalIdx) },
                        onEdit = { onEditQuestion(originalIdx, question) },
                        onDeleteRequest = { onRequestDeleteQuestion(originalIdx) },
                        onDeleteConfirm = { onConfirmDeleteQuestion(originalIdx) },
                        onDeleteCancel = onCancelDeleteQuestion,
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Text(
        text = "Tap any card to flip and reveal answer${if (deck.isDefault) " & hint" else ""}",
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        color = FlappyDarkText,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun FlashcardItemRow(
    number: Int,
    question: QuizQuestion,
    isEditable: Boolean,
    expanded: Boolean,
    confirmingDelete: Boolean,
    pixelFont: FontFamily,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDeleteRequest: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (expanded) SelfHighlightRow else PanelParchment, RoundedCornerShape(6.dp))
            .border(1.5.dp, if (expanded) ArcadeAmber else PanelBevelBottom, RoundedCornerShape(6.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = "Q$number: ${question.prompt}",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = FlappyDarkText,
        )

        if (expanded) {
            Text(
                text = "A: ${question.acceptedAnswers.joinToString(" / ")}",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = AccentGreenText,
            )
            if (question.hint.isNotBlank()) {
                Text(
                    text = "Hint: ${question.hint}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = AccentPurpleText,
                )
            } else {
                Text(
                    text = "Hint: (none)",
                    fontFamily = FontFamily.Monospace,
                    fontStyle = FontStyle.Italic,
                    fontSize = 11.sp,
                    color = FlappyPlaceholderText,
                )
            }
        }

        if (isEditable) {
            if (confirmingDelete) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Delete card?",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = ArcadeCoral,
                        modifier = Modifier.weight(1f),
                    )
                    SmallActionChip(
                        label = "YES",
                        bgColor = ArcadeCoral,
                        pixelFont = pixelFont,
                        onClick = onDeleteConfirm,
                    )
                    SmallActionChip(
                        label = "NO",
                        bgColor = PanelBevelBottom,
                        textColor = FlappyDarkText,
                        pixelFont = pixelFont,
                        onClick = onDeleteCancel,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (expanded) "tap to hide" else "tap to flip",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontStyle = FontStyle.Italic,
                        color = FlappyPlaceholderText,
                        modifier = Modifier.weight(1f),
                    )
                    SmallActionChip(
                        label = "EDIT",
                        bgColor = ArcadeAmber,
                        pixelFont = pixelFont,
                        onClick = onEdit,
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    SmallActionChip(
                        label = "DEL",
                        bgColor = ArcadeCoral,
                        pixelFont = pixelFont,
                        onClick = onDeleteRequest,
                    )
                }
            }
        }
    }
}

@Composable
private fun EditQuestionContent(
    deckTitle: String,
    isEditing: Boolean,
    prompt: String,
    answers: String,
    hint: String,
    errorMessage: String?,
    pixelFont: FontFamily,
    onPromptChange: (String) -> Unit,
    onAnswersChange: (String) -> Unit,
    onHintChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 480.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .background(ArcadeAmber, RoundedCornerShape(4.dp))
                .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                .padding(horizontal = 14.dp, vertical = 5.dp),
        ) {
            Text(
                text = if (isEditing) "EDIT Q&A CARD" else "ADD Q&A CARD",
                fontFamily = pixelFont,
                fontSize = 20.sp,
                color = Color.White,
            )
        }

        Text(
            text = deckTitle,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = AccentPurpleText,
        )

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "QUESTION *",
                fontFamily = pixelFont,
                fontSize = 13.sp,
                color = FlappyDarkText,
            )
            RetroInputBox(
                value = prompt,
                onValueChange = onPromptChange,
                placeholder = "Type your question...",
                singleLine = false,
                maxLines = 3,
                minHeight = 68.dp,
                imeAction = ImeAction.Next,
            )
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "ANSWER *",
                fontFamily = pixelFont,
                fontSize = 13.sp,
                color = FlappyDarkText,
            )
            RetroInputBox(
                value = answers,
                onValueChange = onAnswersChange,
                placeholder = "e.g. Paris",
                singleLine = true,
                imeAction = ImeAction.Next,
            )
            Text(
                text = "Separate multiple accepted answers with commas",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = FlappyDarkText,
            )
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "HINT (OPTIONAL)",
                fontFamily = pixelFont,
                fontSize = 13.sp,
                color = FlappyDarkText,
            )
            RetroInputBox(
                value = hint,
                onValueChange = onHintChange,
                placeholder = "Optional hint...",
                singleLine = false,
                maxLines = 2,
                minHeight = 54.dp,
                imeAction = ImeAction.Done,
            )
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = ArcadeCoral,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            RetroAccentButton(
                label = "CANCEL",
                pixelFont = pixelFont,
                backgroundColor = PanelBevelBottom,
                textColor = FlappyDarkText,
                onClick = onCancel,
                modifier = Modifier.weight(1f),
            )
            RetroAccentButton(
                label = "SAVE",
                pixelFont = pixelFont,
                backgroundColor = ArcadeGreen,
                onClick = onSave,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun RetroInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean,
    maxLines: Int = 1,
    minHeight: Dp = 44.dp,
    imeAction: ImeAction = ImeAction.Done,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .background(Color.White, RoundedCornerShape(6.dp))
            .border(2.dp, PanelBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else maxLines,
            cursorBrush = SolidColor(FlappyDarkText),
            textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = FlappyDarkText,
            ),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = imeAction,
            ),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                Box(contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            color = FlappyPlaceholderText,
                            maxLines = if (singleLine) 1 else maxLines,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

@Composable
private fun SmallBadge(
    label: String,
    bgColor: Color,
    pixelFont: FontFamily,
    textColor: Color = Color.White,
) {
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .border(1.5.dp, PanelBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = pixelFont,
            fontSize = 11.sp,
            color = textColor,
        )
    }
}

@Composable
private fun SmallActionChip(
    label: String,
    bgColor: Color,
    pixelFont: FontFamily,
    textColor: Color = Color.White,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .border(1.5.dp, PanelBorder, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = pixelFont,
            fontSize = 12.sp,
            color = textColor,
        )
    }
}

@Composable
private fun ImportDeckContent(
    codeText: String,
    errorMessage: String?,
    pixelFont: FontFamily,
    onCodeChange: (String) -> Unit,
    onPaste: () -> Unit,
    onCancel: () -> Unit,
    onImport: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(ArcadePurple, RoundedCornerShape(4.dp))
            .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 5.dp),
    ) {
        Text(
            text = "IMPORT DECK CODE",
            fontFamily = pixelFont,
            fontSize = 20.sp,
            color = Color.White,
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
        text = "Paste a friend's ${FlashcardRepository.SHARE_CODE_PREFIX}... code below to add their flashcard deck.",
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        color = FlappyDarkText,
        textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(10.dp))

    RetroInputBox(
        value = codeText,
        onValueChange = onCodeChange,
        placeholder = "FTDECK1:...",
        singleLine = false,
        maxLines = 4,
        minHeight = 84.dp,
        imeAction = ImeAction.Done,
    )

    if (!errorMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = errorMessage,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = ArcadeCoral,
            textAlign = TextAlign.Center,
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RetroAccentButton(
            label = "PASTE",
            pixelFont = pixelFont,
            backgroundColor = ArcadeAmber,
            onClick = onPaste,
            modifier = Modifier.weight(0.9f),
        )
        RetroAccentButton(
            label = "IMPORT",
            pixelFont = pixelFont,
            backgroundColor = ArcadeGreen,
            onClick = onImport,
            modifier = Modifier.weight(1f),
        )
        RetroAccentButton(
            label = "BACK",
            pixelFont = pixelFont,
            backgroundColor = PanelBevelBottom,
            textColor = FlappyDarkText,
            onClick = onCancel,
            modifier = Modifier.weight(0.8f),
        )
    }
}

@Composable
private fun ShareDeckContent(
    deckTitle: String,
    shareCode: String,
    copied: Boolean,
    pixelFont: FontFamily,
    onCopy: () -> Unit,
    onSend: () -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(ArcadePurple, RoundedCornerShape(4.dp))
            .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 5.dp),
    ) {
        Text(
            text = "SHARE DECK CODE",
            fontFamily = pixelFont,
            fontSize = 20.sp,
            color = Color.White,
        )
    }

    Spacer(modifier = Modifier.height(6.dp))

    Text(
        text = deckTitle,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = FlappyDarkText,
    )

    Spacer(modifier = Modifier.height(10.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp, max = 140.dp)
            .background(Color.White, RoundedCornerShape(6.dp))
            .border(2.dp, PanelBorder, RoundedCornerShape(6.dp))
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
    ) {
        Text(
            text = shareCode,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = FlappyDarkText,
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RetroAccentButton(
            label = if (copied) "COPIED!" else "COPY",
            pixelFont = pixelFont,
            backgroundColor = if (copied) ArcadeGreen else ArcadeAmber,
            onClick = onCopy,
            modifier = Modifier.weight(1f),
        )
        RetroAccentButton(
            label = "SEND",
            pixelFont = pixelFont,
            backgroundColor = ArcadePurple,
            onClick = onSend,
            modifier = Modifier.weight(0.95f),
        )
        RetroAccentButton(
            label = "BACK",
            pixelFont = pixelFont,
            backgroundColor = PanelBevelBottom,
            textColor = FlappyDarkText,
            onClick = onBack,
            modifier = Modifier.weight(0.8f),
        )
    }
}
