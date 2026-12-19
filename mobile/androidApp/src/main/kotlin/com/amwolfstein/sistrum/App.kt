package com.amwolfstein.sistrum

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.library.model.LibraryPlaylist
import com.amwolfstein.sistrum.player.PlaybackState
import com.amwolfstein.sistrum.smart.MoodDensityGrid
import com.amwolfstein.sistrum.ui.components.AnchoredPopupMenuHost
import com.amwolfstein.sistrum.ui.components.LibrarySortHeaderButton
import com.amwolfstein.sistrum.ui.components.LibrarySortOption
import com.amwolfstein.sistrum.ui.components.LocalTrackSelectionHost
import com.amwolfstein.sistrum.ui.components.MaterialSymbols
import com.amwolfstein.sistrum.ui.components.SistrumBottomSheet
import com.amwolfstein.sistrum.ui.components.SistrumDialog
import com.amwolfstein.sistrum.ui.components.SistrumGlassIconButton
import com.amwolfstein.sistrum.ui.components.SistrumPillButtonVariant
import com.amwolfstein.sistrum.ui.components.StackPageHeader
import com.amwolfstein.sistrum.ui.components.TrackContextBottomSheet
import com.amwolfstein.sistrum.ui.components.TrackContextBottomSheetRequest
import com.amwolfstein.sistrum.ui.components.TrackSelection
import com.amwolfstein.sistrum.ui.components.TrackSelectionBar
import com.amwolfstein.sistrum.ui.components.TrackSelectionHost
import com.amwolfstein.sistrum.ui.components.TrackSelectionSaver
import com.amwolfstein.sistrum.ui.navigation.AppDestinationContent
import com.amwolfstein.sistrum.ui.navigation.CompactNavigationHeight
import com.amwolfstein.sistrum.ui.navigation.ContentScrollDirection
import com.amwolfstein.sistrum.ui.navigation.FloatingNavigationBottomMargin
import com.amwolfstein.sistrum.ui.navigation.FloatingNavigationContentGap
import com.amwolfstein.sistrum.ui.navigation.FloatingNavigationHeight
import com.amwolfstein.sistrum.ui.navigation.FullScreenPlayer
import com.amwolfstein.sistrum.ui.navigation.MiniPlayerHeight
import com.amwolfstein.sistrum.ui.navigation.MiniPlayerNavigationGap
import com.amwolfstein.sistrum.ui.navigation.NavigationChrome
import com.amwolfstein.sistrum.ui.navigation.NavigationChromeScrollAccumulator
import com.amwolfstein.sistrum.ui.navigation.PlayerFoldingFeature
import com.amwolfstein.sistrum.ui.navigation.showsMiniPlayer
import com.amwolfstein.sistrum.ui.navigation.titleRes
import com.amwolfstein.sistrum.ui.screens.AlbumSortOption
import com.amwolfstein.sistrum.ui.screens.ArtistSortOption
import com.amwolfstein.sistrum.ui.screens.ComposerSortOption
import com.amwolfstein.sistrum.ui.screens.CreateEqualizerProfileBottomSheet
import com.amwolfstein.sistrum.ui.screens.CreatePlaylistBottomSheet
import com.amwolfstein.sistrum.ui.screens.EqualizerProfileMenuBottomSheet
import com.amwolfstein.sistrum.ui.screens.GenreSortOption
import com.amwolfstein.sistrum.ui.screens.SmartPlaylistEditorSheet
import com.amwolfstein.sistrum.ui.screens.TrackSortOption
import com.amwolfstein.sistrum.ui.screens.smartPlaylistEditorInput
import com.amwolfstein.sistrum.ui.theme.LocalSistrumColors
import com.amwolfstein.sistrum.ui.theme.SistrumTheme
import com.amwolfstein.sistrum.update.AppUpdate
import com.amwolfstein.sistrum.update.AppUpdateDialog
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import java.time.LocalTime

@Composable
internal fun App(
    uiState: AppUiState = AppUiState(),
    destinations: AppDestinationModels = AppDestinationModels(),
    playback: PlaybackModel = PlaybackModel(),
    onIntent: (AppIntent) -> Unit = {},
    onFullScreenPlayerVisibilityChanged: (Boolean) -> Unit = {},
    playerFoldingFeatures: List<PlayerFoldingFeature> = emptyList(),
    appUpdate: AppUpdate? = null,
    onDismissAppUpdate: () -> Unit = {},
    moodAnalysisEnabled: Boolean = false,
    loadMoodGrid: suspend () -> MoodDensityGrid? = { null },
    recheckMoodAnalysis: suspend () -> Boolean = { moodAnalysisEnabled },
    searchRequest: Int = 0,
) {
    val library = destinations.library
    val settings = destinations.settings
    val tracksUiState = library.tracks.state
    val artistsUiState = library.artists.state
    val albumsUiState = library.albums.state
    val genresUiState = library.genres.state
    val composersUiState = library.composers.state
    val playlistsUiState = library.playlists.state
    val playbackState = playback.state
    val playbackQueue = playback.queue
    SistrumTheme(themeMode = uiState.themeMode, accentHex = uiState.accentColor) {
        appUpdate?.let { update ->
            AppUpdateDialog(
                update = update,
                onDismiss = onDismissAppUpdate,
                onUpdate = { onIntent(AppIntent.OpenExternalUrl(it)) },
            )
        }
        var searchFocusPending by remember { mutableStateOf(false) }
        val trackSelectionState = rememberSaveable(stateSaver = TrackSelectionSaver) { mutableStateOf(TrackSelection()) }
        val trackSelection = remember(trackSelectionState) { TrackSelectionHost(trackSelectionState) }
        CompositionLocalProvider(
            LocalTrackSelectionHost provides trackSelection,
            com.amwolfstein.sistrum.ui.shell.LocalSearchFocus provides
                com.amwolfstein.sistrum.ui.shell.SearchFocus(searchFocusPending) {
                    searchFocusPending = false
                },
            com.amwolfstein.sistrum.ui.components.LocalMoodRadioMenuActions provides
                com.amwolfstein.sistrum.ui.components.MoodRadioMenuActions(
                    playback.moodRadioEligibleTrackIds,
                    playback.onStartMoodRadio,
                ),
        ) {
            val hazeState = if (uiState.reduceTransparency) null else rememberHazeState()
            val currentStackPage = uiState.stackFor(uiState.selectedDestination).currentStackPage(uiState.selectedDestination)
            val homeListState = remember(uiState.pageStateGenerationFor(AppDestination.Home, AppStackPage.Root)) { LazyListState() }
            val insightListState = remember(uiState.pageStateGenerationFor(AppDestination.Insight, AppStackPage.Root)) { LazyListState() }
            val libraryListState = remember(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.Root)) { LazyListState() }
            val tracksListState =
                remember(
                    uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryTracks),
                    tracksUiState.sortOption,
                    tracksUiState.sortOrder,
                ) {
                    LazyListState()
                }
            val artistsListState =
                remember(
                    uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryArtists),
                    artistsUiState.sortOption,
                    artistsUiState.sortOrder,
                ) {
                    LazyListState()
                }
            val albumsListState =
                remember(
                    uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryAlbums),
                    albumsUiState.sortOption,
                    albumsUiState.sortOrder,
                    albumsUiState.layoutMode,
                ) {
                    LazyListState()
                }
            val artistDetailsListState =
                remember(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.ArtistDetails), uiState.selectedArtistId) {
                    LazyListState()
                }
            val genreDetailsListState =
                remember(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.GenreDetails), uiState.selectedGenreId) {
                    LazyListState()
                }
            val composerDetailsListState =
                remember(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.ComposerDetails), uiState.selectedComposerId) {
                    LazyListState()
                }
            val genresListState =
                remember(
                    uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryGenres),
                    genresUiState.sortOption,
                    genresUiState.sortOrder,
                ) {
                    LazyListState()
                }
            val composersListState =
                remember(
                    uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryComposers),
                    composersUiState.sortOption,
                    composersUiState.sortOrder,
                ) {
                    LazyListState()
                }
            val playlistsListState =
                remember(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryPlaylists)) { LazyListState() }
            homeListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Home, AppStackPage.Root))
            insightListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Insight, AppStackPage.Root))
            libraryListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.Root))
            tracksListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryTracks))
            artistsListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryArtists))
            albumsListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryAlbums))
            artistDetailsListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.ArtistDetails))
            genreDetailsListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.GenreDetails))
            composerDetailsListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.ComposerDetails))
            genresListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryGenres))
            composersListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryComposers))
            playlistsListState.resetAfterPagePop(uiState.pageStateGenerationFor(AppDestination.Library, AppStackPage.LibraryPlaylists))
            val coroutineScope = rememberCoroutineScope()
            var previousDestination by remember { mutableStateOf(uiState.selectedDestination) }
            var previousHeaderWasBlurred by remember { mutableStateOf(false) }
            val destinationChanged = previousDestination != uiState.selectedDestination
            val animateHeaderChanges = !destinationChanged
            val currentPage = currentStackPage.page
            var settingsContentScrolled by remember { mutableStateOf(false) }
            var previousStackPage by remember { mutableStateOf(currentStackPage) }
            val isForwardHeaderTransition = currentStackPage.index >= previousStackPage.index
            val showsMiniPlayer = playbackState.showsMiniPlayer()
            var isFullScreenPlayerVisible by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                // Restore fullscreen system bars after Activity recreation.
                if (isFullScreenPlayerVisible) onFullScreenPlayerVisibilityChanged(true)
            }
            var isFullScreenPlayerOpeningFromSwipe by remember { mutableStateOf(false) }
            var fullScreenPlayerDragProgress by remember { mutableFloatStateOf(0f) }
            var isFullScreenPlayerDragging by remember { mutableStateOf(false) }
            var pendingFullScreenPlayerAction by remember { mutableStateOf<(() -> Unit)?>(null) }
            var trackContextSheet by remember { mutableStateOf<TrackContextBottomSheetRequest?>(null) }
            var playlistTargets by remember { mutableStateOf<List<LibraryPlaylist>>(emptyList()) }
            var playlistActionError by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(trackContextSheet) {
                val request = trackContextSheet
                playlistTargets = emptyList()
                if (request is TrackContextBottomSheetRequest.Playlist) {
                    library.playlists.compatibleTargets(request.trackIds).collect { playlistTargets = it }
                }
            }
            LaunchedEffect(library.playlists.actionErrors) {
                library.playlists.actionErrors?.collect { message -> playlistActionError = message }
            }
            var equalizerProfileSheet by remember { mutableStateOf<EqualizerProfileSheet?>(null) }
            var isNavigationCompact by remember { mutableStateOf(false) }
            var albumHeroColor by remember { mutableStateOf<Color?>(null) }
            val navigationScrollAccumulator = remember { NavigationChromeScrollAccumulator() }
            val navigationScrollThresholdPx = with(LocalDensity.current) { 24.dp.toPx() }

            fun setFullScreenPlayerVisible(visible: Boolean) {
                if (isFullScreenPlayerVisible == visible) return
                isFullScreenPlayerVisible = visible
                // System-bar content must be updated in the same user interaction as
                // the panel. Deferring this callback to LaunchedEffect can leave it
                // stale until an unrelated playback-state recomposition occurs.
                onFullScreenPlayerVisibilityChanged(visible)
            }

            fun closeFullScreenPlayerThen(action: () -> Unit) {
                if (!isFullScreenPlayerVisible) {
                    action()
                    return
                }
                pendingFullScreenPlayerAction = action
                setFullScreenPlayerVisible(false)
                isFullScreenPlayerOpeningFromSwipe = false
                isFullScreenPlayerDragging = false
                fullScreenPlayerDragProgress = 0f
            }
            LaunchedEffect(showsMiniPlayer) {
                if (!showsMiniPlayer) {
                    // Keep the chrome geometry while destinations and pages change.
                    // Playback ending is the only transition that invalidates a
                    // compact mini-player layout.
                    isNavigationCompact = false
                    navigationScrollAccumulator.reset()
                    setFullScreenPlayerVisible(false)
                    isFullScreenPlayerOpeningFromSwipe = false
                    isFullScreenPlayerDragging = false
                    fullScreenPlayerDragProgress = 0f
                }
            }
            val navigationChromeHeight =
                when {
                    showsMiniPlayer && isNavigationCompact -> CompactNavigationHeight
                    showsMiniPlayer -> FloatingNavigationHeight + MiniPlayerHeight + MiniPlayerNavigationGap
                    else -> FloatingNavigationHeight
                }
            val targetNavigationBottomPadding =
                navigationChromeHeight + FloatingNavigationBottomMargin + FloatingNavigationContentGap +
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val navigationBottomPadding by animateDpAsState(
                targetValue = targetNavigationBottomPadding,
                animationSpec = tween(420, easing = FastOutSlowInEasing),
                label = "navigation-bottom-padding",
            )
            val pageTitle =
                when {
                    currentPage == AppStackPage.AlbumDetails || currentPage == AppStackPage.PlaylistDetails ||
                        currentPage == AppStackPage.ArtistDetails ||
                        currentPage == AppStackPage.GenreDetails ||
                        currentPage == AppStackPage.ComposerDetails -> {
                        ""
                    }

                    uiState.selectedDestination == AppDestination.Home && currentPage == AppStackPage.Root -> {
                        stringResource(
                            homeGreetingTitleRes(LocalTime.now().hour),
                        )
                    }

                    else -> {
                        stringResource(currentPage.titleRes(uiState.selectedDestination))
                    }
                }
            val showBack = currentPage != AppStackPage.Root
            val showLibrarySortAction =
                currentPage == AppStackPage.LibraryTracks ||
                    currentPage == AppStackPage.LibraryArtists || currentPage == AppStackPage.LibraryAlbums ||
                    currentPage == AppStackPage.LibraryGenres || currentPage == AppStackPage.LibraryComposers
            val showPlaylistAddAction = currentPage == AppStackPage.LibraryPlaylists
            // The search shortcut: leave fullscreen, open Search and let its field take focus.
            LaunchedEffect(searchRequest) {
                if (searchRequest > 0) {
                    searchFocusPending = true
                    closeFullScreenPlayerThen { onIntent(AppIntent.OpenPage(AppStackPage.LibrarySearch)) }
                }
            }
            var createPlaylistSheet by rememberSaveable(stateSaver = CreatePlaylistSheetRequestSaver) {
                mutableStateOf<CreatePlaylistSheetRequest?>(null)
            }
            var showSmartPlaylistSheet by rememberSaveable { mutableStateOf(false) }
            var smartEditorPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
            val importPlaylistLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument(),
                ) { uri ->
                    if (uri != null) library.playlists.onImport(uri)
                }
            var showLyricsInfoSheet by rememberSaveable { mutableStateOf(false) }
            BackHandler(enabled = showBack) { onIntent(AppIntent.NavigateBack) }

            val isContentScrolled by remember(
                uiState.selectedDestination,
                currentPage,
                homeListState,
                insightListState,
                libraryListState,
                tracksListState,
                artistsListState,
                albumsListState,
                artistDetailsListState,
                genreDetailsListState,
                composerDetailsListState,
                genresListState,
                composersListState,
                playlistsListState,
            ) {
                derivedStateOf {
                    when {
                        uiState.selectedDestination == AppDestination.Home && currentPage == AppStackPage.Root -> {
                            homeListState.firstVisibleItemIndex > 0 || homeListState.firstVisibleItemScrollOffset > 0
                        }

                        uiState.selectedDestination == AppDestination.Insight && currentPage == AppStackPage.Root -> {
                            insightListState.firstVisibleItemIndex > 0 || insightListState.firstVisibleItemScrollOffset > 0
                        }

                        uiState.selectedDestination == AppDestination.Library && currentPage == AppStackPage.Root -> {
                            libraryListState.firstVisibleItemIndex > 0 || libraryListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.LibraryTracks -> {
                            tracksListState.firstVisibleItemIndex > 0 || tracksListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.LibraryArtists -> {
                            artistsListState.firstVisibleItemIndex > 0 || artistsListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.LibraryAlbums -> {
                            albumsListState.firstVisibleItemIndex > 0 || albumsListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.ArtistDetails -> {
                            artistDetailsListState.firstVisibleItemIndex > 0 || artistDetailsListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.GenreDetails -> {
                            genreDetailsListState.firstVisibleItemIndex > 0 || genreDetailsListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.ComposerDetails -> {
                            composerDetailsListState.firstVisibleItemIndex > 0 || composerDetailsListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.LibraryGenres -> {
                            genresListState.firstVisibleItemIndex > 0 || genresListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.LibraryComposers -> {
                            composersListState.firstVisibleItemIndex > 0 || composersListState.firstVisibleItemScrollOffset > 0
                        }

                        currentPage == AppStackPage.LibraryPlaylists -> {
                            playlistsListState.firstVisibleItemIndex > 0 || playlistsListState.firstVisibleItemScrollOffset > 0
                        }

                        uiState.selectedDestination == AppDestination.Settings -> {
                            settingsContentScrolled
                        }

                        else -> {
                            false
                        }
                    }
                }
            }
            val showHeaderBlur =
                shouldShowHeaderBlur(
                    isContentScrolled = isContentScrolled,
                    destinationChanged = destinationChanged,
                    previousHeaderWasBlurred = previousHeaderWasBlurred,
                )
            SideEffect {
                previousDestination = uiState.selectedDestination
                previousHeaderWasBlurred = isContentScrolled
                previousStackPage = currentStackPage
            }
            AnchoredPopupMenuHost(
                hazeState = hazeState,
                dismissKey = currentStackPage,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppDestinationContent(
                        stackPage = currentStackPage,
                        themeMode = uiState.themeMode,
                        reduceTransparency = uiState.reduceTransparency,
                        hazeState = hazeState,
                        navigationBottomPadding = navigationBottomPadding,
                        homeListState = homeListState,
                        insightListState = insightListState,
                        libraryListState = libraryListState,
                        tracksListState = tracksListState,
                        artistsListState = artistsListState,
                        albumsListState = albumsListState,
                        genresListState = genresListState,
                        composersListState = composersListState,
                        playlistsListState = playlistsListState,
                        selectedAlbumId = uiState.selectedAlbumId,
                        selectedPlaylistId = uiState.selectedPlaylistId,
                        selectedArtistId = uiState.selectedArtistId,
                        selectedGenreId = uiState.selectedGenreId,
                        selectedComposerId = uiState.selectedComposerId,
                        artistDetailsListState = artistDetailsListState,
                        genreDetailsListState = genreDetailsListState,
                        composerDetailsListState = composerDetailsListState,
                        onIntent = onIntent,
                        destinations = destinations,
                        playbackQueue = playbackQueue,
                        onTrackPlayNext = playback.onTrackPlayNext,
                        onTrackAddToQueue = playback.onTrackAddToQueue,
                        onTrackFavoriteToggle = playback.onFavoriteToggle,
                        onTrackContextBottomSheet = { request -> trackContextSheet = request },
                        onAlbumHeroColorChanged = { color ->
                            albumHeroColor = color
                            library.details.onHeroColorChanged(color)
                        },
                        onPlaylistEditSmart = { id ->
                            smartEditorPlaylistId = id
                            showSmartPlaylistSheet = true
                        },
                        onSettingsContentScrolled = { settingsContentScrolled = it },
                        onContentScroll = { delta ->
                            if (!showsMiniPlayer) return@AppDestinationContent
                            if (navigationScrollAccumulator.update(delta, navigationScrollThresholdPx)) {
                                isNavigationCompact = navigationScrollAccumulator.compact
                            }
                        },
                    )
                    AlbumHeroHeaderGradient(
                        color = albumHeroColor,
                        visible =
                            currentPage == AppStackPage.AlbumDetails || currentPage == AppStackPage.PlaylistDetails ||
                                currentPage == AppStackPage.GenreDetails ||
                                currentPage == AppStackPage.ComposerDetails,
                    )
                    if (currentPage != AppStackPage.ArtistDetails) {
                        StackPageHeader(
                            title = pageTitle,
                            hazeState = hazeState,
                            isContentScrolled = showHeaderBlur,
                            onBackClick =
                                if (showBack) {
                                    { onIntent(AppIntent.NavigateBack) }
                                } else {
                                    null
                                },
                            hasActions =
                                showLibrarySortAction || showPlaylistAddAction || currentPage == AppStackPage.SettingsEqualizer ||
                                    currentPage == AppStackPage.SettingsLyrics,
                            animateChanges = animateHeaderChanges,
                            titleStackKey = "${uiState.selectedDestination.name}:${currentPage.name}",
                            isForward = isForwardHeaderTransition,
                            backGlassTintAlpha =
                                if (currentPage == AppStackPage.AlbumDetails || currentPage == AppStackPage.PlaylistDetails ||
                                    currentPage == AppStackPage.GenreDetails ||
                                    currentPage == AppStackPage.ComposerDetails
                                ) {
                                    0.08f
                                } else {
                                    null
                                },
                        ) {
                            if (showPlaylistAddAction) {
                                Row {
                                    SistrumGlassIconButton(
                                        hazeState = hazeState,
                                        symbol = MaterialSymbols.Upload,
                                        label = stringResource(R.string.playlist_import),
                                        onClick = {
                                            importPlaylistLauncher.launch(
                                                arrayOf(
                                                    "audio/x-mpegurl",
                                                    "application/vnd.apple.mpegurl",
                                                    "audio/mpegurl",
                                                    "text/plain",
                                                    "application/octet-stream",
                                                ),
                                            )
                                        },
                                    )
                                    SistrumGlassIconButton(
                                        hazeState = hazeState,
                                        symbol = MaterialSymbols.Add,
                                        label = stringResource(R.string.playlist_create),
                                        onClick = { createPlaylistSheet = CreatePlaylistSheetRequest() },
                                    )
                                    SistrumGlassIconButton(
                                        hazeState = hazeState,
                                        symbol = MaterialSymbols.Tune,
                                        label = stringResource(R.string.playlist_new_smart),
                                        onClick = {
                                            smartEditorPlaylistId = null
                                            showSmartPlaylistSheet = true
                                        },
                                    )
                                }
                            } else if (currentPage == AppStackPage.SettingsEqualizer) {
                                SistrumGlassIconButton(
                                    hazeState = hazeState,
                                    symbol = MaterialSymbols.MoreVert,
                                    label = stringResource(R.string.equalizer_profile_menu),
                                    onClick = { equalizerProfileSheet = EqualizerProfileSheet.Menu },
                                )
                            } else if (currentPage == AppStackPage.SettingsLyrics) {
                                SistrumGlassIconButton(
                                    hazeState = hazeState,
                                    symbol = MaterialSymbols.Info,
                                    label = stringResource(R.string.lyrics_info_action),
                                    onClick = { showLyricsInfoSheet = true },
                                )
                            } else if (currentPage == AppStackPage.LibraryTracks) {
                                LibrarySortHeaderButton(
                                    hazeState = hazeState,
                                    options = TrackSortOption.entries.map { LibrarySortOption(it, it.labelRes) },
                                    selectedOption = tracksUiState.sortOption,
                                    sortOrder = tracksUiState.sortOrder,
                                    onSortOptionSelected = library.tracks.onSortOptionSelected,
                                    onToggleSortOrder = library.tracks.onToggleSortOrder,
                                )
                            } else if (currentPage == AppStackPage.LibraryArtists) {
                                LibrarySortHeaderButton(
                                    hazeState = hazeState,
                                    options =
                                        listOf(
                                            LibrarySortOption(ArtistSortOption.Name, R.string.sort_name),
                                            LibrarySortOption(ArtistSortOption.DateAdded, R.string.sort_date_added),
                                        ),
                                    selectedOption = artistsUiState.sortOption,
                                    sortOrder = artistsUiState.sortOrder,
                                    onSortOptionSelected = library.artists.onSortOptionSelected,
                                    onToggleSortOrder = library.artists.onToggleSortOrder,
                                )
                            } else if (currentPage == AppStackPage.LibraryAlbums) {
                                LibrarySortHeaderButton(
                                    hazeState = hazeState,
                                    options = AlbumSortOption.entries.map { LibrarySortOption(it, it.labelRes) },
                                    selectedOption = albumsUiState.sortOption,
                                    sortOrder = albumsUiState.sortOrder,
                                    onSortOptionSelected = library.albums.onSortOptionSelected,
                                    onToggleSortOrder = library.albums.onToggleSortOrder,
                                    layoutMode = albumsUiState.layoutMode,
                                    onLayoutModeSelected = library.albums.onLayoutModeSelected,
                                )
                            } else if (currentPage == AppStackPage.LibraryGenres) {
                                LibrarySortHeaderButton(
                                    hazeState = hazeState,
                                    options =
                                        listOf(
                                            LibrarySortOption(GenreSortOption.Name, R.string.sort_name),
                                            LibrarySortOption(GenreSortOption.DateAdded, R.string.sort_date_added),
                                        ),
                                    selectedOption = genresUiState.sortOption,
                                    sortOrder = genresUiState.sortOrder,
                                    onSortOptionSelected = library.genres.onSortOptionSelected,
                                    onToggleSortOrder = library.genres.onToggleSortOrder,
                                )
                            } else if (currentPage == AppStackPage.LibraryComposers) {
                                LibrarySortHeaderButton(
                                    hazeState = hazeState,
                                    options =
                                        listOf(
                                            LibrarySortOption(ComposerSortOption.Name, R.string.sort_name),
                                            LibrarySortOption(ComposerSortOption.DateAdded, R.string.sort_date_added),
                                        ),
                                    selectedOption = composersUiState.sortOption,
                                    sortOrder = composersUiState.sortOrder,
                                    onSortOptionSelected = library.composers.onSortOptionSelected,
                                    onToggleSortOrder = library.composers.onToggleSortOrder,
                                )
                            }
                        }
                    }
                    createPlaylistSheet?.let { request ->
                        CreatePlaylistBottomSheet(
                            onDismiss = { createPlaylistSheet = null },
                            onCreate = { name, artworkUri ->
                                createPlaylistSheet = null
                                request.trackIds?.let { library.playlists.onCreateWithTracks(name, artworkUri, it) }
                                    ?: library.playlists.onCreate(name, artworkUri)
                            },
                        )
                    }
                    if (showSmartPlaylistSheet) {
                        val editingId = smartEditorPlaylistId
                        // The details flow stores rows and their configs separately; the
                        // singular fields are derived only by this selector. Reading the
                        // raw state here opened an existing smart playlist without its
                        // rules, which disabled the editor and blocked saving.
                        val editingInput =
                            editingId
                                ?.let { smartPlaylistEditorInput(library.details.playlists, it) }
                        SmartPlaylistEditorSheet(
                            editing = editingId != null,
                            initialName = editingInput?.name.orEmpty(),
                            initialConfig = editingInput?.config,
                            moodAnalysisEnabled = moodAnalysisEnabled,
                            loadMoodGrid = loadMoodGrid,
                            recheckMoodAnalysis = recheckMoodAnalysis,
                            onDismiss = {
                                showSmartPlaylistSheet = false
                                smartEditorPlaylistId = null
                            },
                            onSave = { name, config ->
                                if (editingId != null) {
                                    library.playlists.onUpdateSmart(editingId, name, config)
                                } else {
                                    library.playlists.onCreateSmart(name, config)
                                }
                                showSmartPlaylistSheet = false
                                smartEditorPlaylistId = null
                            },
                        )
                    }
                    if (showLyricsInfoSheet) {
                        SistrumBottomSheet(
                            title = { Text(stringResource(R.string.lyrics_info_title)) },
                            onDismiss = { showLyricsInfoSheet = false },
                        ) {
                            Text(
                                text = stringResource(R.string.lyrics_info_description),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                                color = LocalSistrumColors.current.textMuted,
                            )
                        }
                    }
                    when (equalizerProfileSheet) {
                        EqualizerProfileSheet.Menu -> {
                            EqualizerProfileMenuBottomSheet(
                                isDefault = settings.equalizer.selectedProfile.isDefault,
                                onDismiss = { equalizerProfileSheet = null },
                                onCreate = { equalizerProfileSheet = EqualizerProfileSheet.Create },
                                onReset = {
                                    settings.onEqualizerProfileReset(settings.equalizer.presetKey)
                                    equalizerProfileSheet = null
                                },
                                onRename = { equalizerProfileSheet = EqualizerProfileSheet.Rename },
                                onDelete = { equalizerProfileSheet = EqualizerProfileSheet.DeleteConfirmation },
                            )
                        }

                        EqualizerProfileSheet.Rename -> {
                            CreateEqualizerProfileBottomSheet(
                                initialName = settings.equalizer.selectedProfile.name,
                                onDismiss = { equalizerProfileSheet = null },
                                onCreate = { name ->
                                    settings.onRename(settings.equalizer.presetKey, name)
                                    equalizerProfileSheet = null
                                },
                            )
                        }

                        EqualizerProfileSheet.Create -> {
                            CreateEqualizerProfileBottomSheet(
                                onDismiss = { equalizerProfileSheet = null },
                                onCreate = { name ->
                                    settings.onEqualizerProfileCreate(name)
                                    equalizerProfileSheet = null
                                },
                            )
                        }

                        EqualizerProfileSheet.DeleteConfirmation -> {
                            SistrumDialog(
                                title = stringResource(R.string.equalizer_profile_delete_title),
                                description = settings.equalizer.selectedProfile.name,
                                dismissLabel = stringResource(R.string.cancel),
                                onDismiss = { equalizerProfileSheet = null },
                                confirmLabel = stringResource(R.string.equalizer_profile_delete),
                                onConfirm = {
                                    settings.onEqualizerProfileDelete(settings.equalizer.presetKey)
                                    equalizerProfileSheet = null
                                },
                                confirmVariant = SistrumPillButtonVariant.Destructive,
                            )
                        }

                        null -> {
                            Unit
                        }
                    }
                    val currentPlaybackItem =
                        when (val state = playbackState) {
                            is PlaybackState.Preparing -> state.item
                            is PlaybackState.Playing -> state.item
                            is PlaybackState.Paused -> state.item
                            else -> null
                        }
                    val currentPlaybackTrackId = currentPlaybackItem?.trackId ?: ""
                    val currentPlaybackTrack = playback.queueTracks.firstOrNull { it.id == currentPlaybackTrackId }
                    NavigationChrome(
                        selectedDestination = uiState.selectedDestination,
                        playbackState = playbackState,
                        playbackQueue = playbackQueue,
                        hazeState = hazeState,
                        compact = showsMiniPlayer && isNavigationCompact,
                        onExpandClick = {
                            isNavigationCompact = false
                            navigationScrollAccumulator.reset()
                        },
                        onDestinationSelected = { destination ->
                            if (destination == uiState.selectedDestination) {
                                if (destination == AppDestination.Home) {
                                    coroutineScope.launch {
                                        homeListState.animateScrollToItem(0)
                                    }
                                } else if (destination == AppDestination.Insight) {
                                    coroutineScope.launch {
                                        insightListState.animateScrollToItem(0)
                                    }
                                } else if (destination == AppDestination.Library && currentPage == AppStackPage.Root) {
                                    coroutineScope.launch {
                                        libraryListState.animateScrollToItem(0)
                                    }
                                }
                            }
                            onIntent(AppIntent.SelectDestination(destination))
                        },
                        onPreviousClick = playback.onPrevious,
                        onPlayPauseClick = playback.onPlayPause,
                        onNextClick = playback.onNext,
                        onMiniPlayerDismiss = {
                            isNavigationCompact = false
                            navigationScrollAccumulator.reset()
                            playback.onMiniPlayerDismiss()
                        },
                        onOpenFullScreenPlayer = {
                            isFullScreenPlayerOpeningFromSwipe = false
                            setFullScreenPlayerVisible(true)
                        },
                        onFullScreenPlayerDrag = { progress ->
                            isFullScreenPlayerDragging = true
                            fullScreenPlayerDragProgress = progress
                        },
                        onFullScreenPlayerDragEnd = { shouldOpen ->
                            isFullScreenPlayerDragging = false
                            // A partial pull must not remain as the overlay's source of truth
                            // once the pointer is released. The overlay then animates to either
                            // its closed or fully-open resting state.
                            fullScreenPlayerDragProgress = 0f
                            isFullScreenPlayerOpeningFromSwipe = shouldOpen
                            setFullScreenPlayerVisible(shouldOpen)
                        },
                        contextTrack = currentPlaybackTrack,
                        onTrackContextBottomSheet = { request -> trackContextSheet = request },
                        onTrackFavoriteToggle = playback.onFavoriteToggle,
                        onTrackPlayNext = playback.onTrackPlayNext,
                        onTrackAddToQueue = playback.onTrackAddToQueue,
                        moodRadioEligibleTrackIds = playback.moodRadioEligibleTrackIds,
                        onStartMoodRadio = playback.onStartMoodRadio,
                        onTrackGoToAlbum = { albumId -> onIntent(AppIntent.OpenAlbumDetails(albumId)) },
                        onTrackGoToArtist = { artistId -> onIntent(AppIntent.OpenArtistDetails(artistId)) },
                        onRefreshLyrics = playback.onRefreshLyrics,
                        canRefreshLyrics = playback.canFindLyrics,
                        modifier =
                            Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(start = 20.dp, end = 20.dp, bottom = FloatingNavigationBottomMargin),
                    )
                    FullScreenPlayer(
                        foldingFeatures = playerFoldingFeatures,
                        visible = isFullScreenPlayerVisible,
                        dragProgress = fullScreenPlayerDragProgress,
                        isDragging = isFullScreenPlayerDragging,
                        openingFromMiniPlayerSwipe = isFullScreenPlayerOpeningFromSwipe,
                        playbackState = playbackState,
                        queue = playbackQueue,
                        queueTracks = playback.queueTracks,
                        lyrics = playback.lyrics,
                        lyricsLoading = playback.lyricsLoading,
                        lyricsFailed = playback.lyricsFailed,
                        lyricsGlowEnabled = playback.lyricsGlowEnabled,
                        artworkCrossfade = playback.artworkCrossfade,
                        blendArtworkDuringCrossfade = playback.blendArtworkDuringCrossfade,
                        livingArtworkBackground = playback.livingArtworkBackground,
                        livingArtworkStyle = playback.livingArtworkStyle,
                        showQualityBadge = playback.showFullscreenQualityBadge,
                        keepScreenOnForLyrics = playback.keepScreenOnForLyrics,
                        volume = playback.systemVolume,
                        onSeek = playback.onSeek,
                        onVolumeChange = playback.onSystemVolumeChange,
                        onPrevious = playback.onPrevious,
                        onPlayPause = playback.onPlayPause,
                        onNext = playback.onNext,
                        onQueueTrackSelected = playback.onQueueTrackSelected,
                        onQueueReordered = playback.onQueueReordered,
                        onQueueTrackRemoved = playback.onQueueTrackRemoved,
                        onShuffleChange = playback.onShuffleChange,
                        onRepeatModeChange = playback.onRepeatModeChange,
                        moodRadioEligibleTrackIds = playback.moodRadioEligibleTrackIds,
                        onStartMoodRadio = playback.onStartMoodRadio,
                        moodRadioActive = playback.moodRadioActive,
                        isFavorite = currentPlaybackItem?.isFavorite == true,
                        onFavoriteToggle = playback.onFavoriteToggle,
                        onTrackPlayNext = playback.onTrackPlayNext,
                        onTrackAddToQueue = playback.onTrackAddToQueue,
                        onTrackGoToAlbum = { albumId -> onIntent(AppIntent.OpenAlbumDetails(albumId)) },
                        onTrackGoToArtist = { artistId -> onIntent(AppIntent.OpenArtistDetails(artistId)) },
                        onTrackContextBottomSheet = { request -> trackContextSheet = request },
                        onRefreshLyrics = playback.onRefreshLyrics,
                        canRefreshLyrics = playback.canFindLyrics,
                        onCloseFullscreenThen = ::closeFullScreenPlayerThen,
                        onOpenMediaOutputSwitcher = playback.onOpenMediaOutputSwitcher,
                        onDismiss = {
                            setFullScreenPlayerVisible(false)
                            isFullScreenPlayerOpeningFromSwipe = false
                        },
                        onDismissAnimationFinished = {
                            pendingFullScreenPlayerAction?.let { action ->
                                pendingFullScreenPlayerAction = null
                                action()
                            }
                        },
                        hazeState = hazeState,
                        muted = playback.muted,
                        onToggleMute = playback.onToggleMute,
                        vinylArtwork = playback.vinylArtwork,
                        livingLyricsBackground = playback.livingLyricsBackground,
                    )
                    // Fullscreen and mini player disappear on failure, so the reason is shown over whatever is up.
                    val playbackFailure = playbackState as? PlaybackState.Failed
                    var dismissedFailure by rememberSaveable { mutableStateOf<String?>(null) }
                    if (playbackFailure != null && "${playbackFailure.trackId}:${playbackFailure.reason}" != dismissedFailure) {
                        val dismiss = { dismissedFailure = "${playbackFailure.trackId}:${playbackFailure.reason}" }
                        SistrumDialog(
                            title = stringResource(R.string.playback_error_title),
                            description = playbackFailure.reason,
                            dismissLabel = stringResource(R.string.ok),
                            onDismiss = dismiss,
                            confirmLabel = stringResource(R.string.ok),
                            onConfirm = dismiss,
                            showDismissButton = false,
                        )
                    } else if (playbackFailure == null) {
                        SideEffect { dismissedFailure = null }
                    }
                    TrackSelectionBar(
                        host = trackSelection,
                        queue = playbackQueue,
                        onPlayNext = playback.onTracksPlayNext,
                        onAddToQueue = playback.onTracksAddToQueue,
                        onFavorite = playback.onFavoriteToggle,
                        onAddToPlaylist = { ids -> trackContextSheet = TrackContextBottomSheetRequest.Playlist(ids, addOnly = true) },
                        onRemoveFromPlaylist = { playlistId, ids -> library.playlists.onMembershipChange(playlistId, ids, false) },
                        modifier =
                            Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(start = 20.dp, end = 20.dp, bottom = FloatingNavigationBottomMargin),
                    )
                    trackContextSheet?.let { request ->
                        TrackContextBottomSheet(
                            request = request,
                            onDismiss = { trackContextSheet = null },
                            onArtistSelected = { artist ->
                                trackContextSheet = null
                                onIntent(AppIntent.OpenArtistDetails(artist.id))
                            },
                            onSearchLyrics = playback.onSearchLyrics,
                            onLyricsSelected = playback.onLyricsSelected,
                            onEditMetadata = { track ->
                                trackContextSheet = null
                                playback.onEditMetadata(track)
                            },
                            onOpenFile = playback.onOpenFile,
                            onShareFile = playback.onShareFile,
                            playlists = playlistTargets,
                            onPlaylistMembershipChange = library.playlists.onMembershipChange,
                            onCreatePlaylistRequested = { trackIds ->
                                trackContextSheet = null
                                createPlaylistSheet = CreatePlaylistSheetRequest(trackIds = trackIds)
                            },
                        )
                    }
                    // At app level: a restored export can fail while any screen is up.
                    val playlistExportError by library.playlists.exportError.collectAsState()
                    (playlistActionError ?: playlistExportError)?.let { message ->
                        val dismiss = {
                            if (playlistActionError != null) {
                                playlistActionError = null
                            } else {
                                library.playlists.onDismissExportError()
                            }
                        }
                        SistrumDialog(
                            title = stringResource(R.string.playlist_error),
                            description = message,
                            dismissLabel = stringResource(R.string.ok),
                            onDismiss = dismiss,
                            confirmLabel = stringResource(R.string.ok),
                            onConfirm = dismiss,
                        )
                    }
                }
            }
            BackHandler(enabled = isFullScreenPlayerVisible) {
                setFullScreenPlayerVisible(false)
                isFullScreenPlayerOpeningFromSwipe = false
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppPreview() {
    App()
}
