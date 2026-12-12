package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.CyberIcons
import com.example.ui.components.CyberMatrixGridBackground
import com.example.ui.components.PulsingTelemetryDot
import com.example.ui.components.RoeAuthorizationDialog
import com.example.ui.screens.AuditScreen
import com.example.ui.screens.CryptoScreen
import com.example.ui.screens.CyberAcademyScreen
import com.example.ui.screens.ForumRoute
import com.example.ui.screens.QwerAiScreen
import com.example.ui.screens.ReconScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.CyberTheme
import com.example.ui.viewmodel.QwerViewModel

const val ROUTE_AUDIT = "audit"
const val ROUTE_FORUM = "forum"
const val ROUTE_AI = "qwer_ai"
const val ROUTE_LAB = "lab"
const val ROUTE_ACADEMY = "academy"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavDestinationItem(
        route = ROUTE_AUDIT,
        labelRes = R.string.nav_audit,
        selectedIcon = CyberIcons.Security,
        unselectedIcon = CyberIcons.SecurityOutlined,
        testTag = "nav_tab_audit"
    ),
    NavDestinationItem(
        route = ROUTE_FORUM,
        labelRes = R.string.nav_forum,
        selectedIcon = CyberIcons.Forum,
        unselectedIcon = CyberIcons.ForumOutlined,
        testTag = "nav_tab_forum"
    ),
    NavDestinationItem(
        route = ROUTE_AI,
        labelRes = R.string.nav_ai,
        selectedIcon = CyberIcons.AutoAwesome,
        unselectedIcon = CyberIcons.AutoAwesome,
        testTag = "nav_tab_ai"
    ),
    NavDestinationItem(
        route = ROUTE_LAB,
        labelRes = R.string.nav_lab,
        selectedIcon = CyberIcons.Radar,
        unselectedIcon = CyberIcons.Radar,
        testTag = "nav_tab_lab"
    ),
    NavDestinationItem(
        route = ROUTE_ACADEMY,
        labelRes = R.string.nav_academy,
        selectedIcon = CyberIcons.School,
        unselectedIcon = CyberIcons.SchoolOutlined,
        testTag = "nav_tab_academy"
    )
)

@Composable
fun QwerApp(
    viewModel: QwerViewModel = viewModel()
) {
    val colors = CyberTheme.colors
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val isRoeConfirmed by viewModel.isRoeConfirmed.collectAsStateWithLifecycle()
    val customTargets by viewModel.customTargets.collectAsStateWithLifecycle()
    val showRoeDialog by viewModel.showRoeDialog.collectAsStateWithLifecycle()
    val targetInput by viewModel.targetInput.collectAsStateWithLifecycle()
    val webAuditState by viewModel.webAuditState.collectAsStateWithLifecycle()
    val apiPathInput by viewModel.apiPathInput.collectAsStateWithLifecycle()
    val apiMethod by viewModel.apiMethod.collectAsStateWithLifecycle()
    val apiProbeState by viewModel.apiProbeState.collectAsStateWithLifecycle()

    val reconDomainInput by viewModel.reconDomainInput.collectAsStateWithLifecycle()
    val dnsReconState by viewModel.dnsReconState.collectAsStateWithLifecycle()
    val ctSubdomainState by viewModel.ctSubdomainState.collectAsStateWithLifecycle()
    val rdapState by viewModel.rdapState.collectAsStateWithLifecycle()
    val portScanState by viewModel.portScanState.collectAsStateWithLifecycle()
    val savedReports by viewModel.savedReports.collectAsStateWithLifecycle()
    val telemetryLogs by viewModel.telemetryLogs.collectAsStateWithLifecycle()

    val cryptoSubTab by viewModel.cryptoSubTab.collectAsStateWithLifecycle()
    val jwtInput by viewModel.jwtInput.collectAsStateWithLifecycle()
    val jwtAuditResult by viewModel.jwtAuditResult.collectAsStateWithLifecycle()
    val hashInput by viewModel.hashInput.collectAsStateWithLifecycle()
    val hmacSecret by viewModel.hmacSecret.collectAsStateWithLifecycle()
    val hashOutput by viewModel.hashOutput.collectAsStateWithLifecycle()
    val passwordInput by viewModel.passwordInput.collectAsStateWithLifecycle()
    val passwordAudit by viewModel.passwordAudit.collectAsStateWithLifecycle()
    val codecMode by viewModel.codecMode.collectAsStateWithLifecycle()
    val codecInput by viewModel.codecInput.collectAsStateWithLifecycle()
    val codecOutput by viewModel.codecOutput.collectAsStateWithLifecycle()

    val academySubTab by viewModel.academySubTab.collectAsStateWithLifecycle()
    val selectedEducationLevel by viewModel.selectedEducationLevel.collectAsStateWithLifecycle()
    val educationModule by viewModel.educationModule.collectAsStateWithLifecycle()
    val phishingUrlInput by viewModel.phishingUrlInput.collectAsStateWithLifecycle()
    val phishingAnalysis by viewModel.phishingAnalysis.collectAsStateWithLifecycle()
    val solvedCtfIds by viewModel.solvedCtfIds.collectAsStateWithLifecycle()
    val solvedCodingIds by viewModel.solvedCodingIds.collectAsStateWithLifecycle()
    val selectedCodingLesson by viewModel.selectedCodingLesson.collectAsStateWithLifecycle()
    val codingEditorInput by viewModel.codingEditorInput.collectAsStateWithLifecycle()
    val codingRunResult by viewModel.codingRunResult.collectAsStateWithLifecycle()
    val checkedHygieneIds by viewModel.checkedHygieneIds.collectAsStateWithLifecycle()
    val academyXp by viewModel.academyXp.collectAsStateWithLifecycle()
    val threatCategoryFilter by viewModel.threatCategoryFilter.collectAsStateWithLifecycle()
    val liveCveFeed by viewModel.liveCveFeed.collectAsStateWithLifecycle()
    val isFeedLoading by viewModel.isFeedLoading.collectAsStateWithLifecycle()
    val serverEduModule by viewModel.serverEduModule.collectAsStateWithLifecycle()
    val serverHealthTarget by viewModel.serverHealthTarget.collectAsStateWithLifecycle()
    val serverHealthState by viewModel.serverHealthState.collectAsStateWithLifecycle()
    val virtualServerState by viewModel.virtualServerState.collectAsStateWithLifecycle()
    val apexCommand by viewModel.apexCommand.collectAsStateWithLifecycle()
    val apexScopeInput by viewModel.apexScopeInput.collectAsStateWithLifecycle()
    val apexStackInput by viewModel.apexStackInput.collectAsStateWithLifecycle()
    val apexDataInput by viewModel.apexDataInput.collectAsStateWithLifecycle()
    val apexSelectedChains by viewModel.apexSelectedChains.collectAsStateWithLifecycle()
    val apexCvssMetrics by viewModel.apexCvssMetrics.collectAsStateWithLifecycle()
    val apexReport by viewModel.apexReport.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiInput by viewModel.aiInput.collectAsStateWithLifecycle()
    val aiAttachedBitmap by viewModel.aiAttachedBitmap.collectAsStateWithLifecycle()
    val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()
    val aiBriefTopicInput by viewModel.aiBriefTopicInput.collectAsStateWithLifecycle()
    val aiBriefState by viewModel.aiBriefState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    @Suppress("DEPRECATION")
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

    val shareText: (String) -> Unit = { content ->
        val ok = runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Ringkasan Eksekutif Keamanan QWER")
                putExtra(Intent.EXTRA_TEXT, content.take(48_000))
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan Laporan Audit QWER"))
        }.isSuccess
        if (!ok) {
            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(content))
            viewModel.notifyCopied("Ringkasan eksekutif")
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.voidBg)
    ) {
        val useRail = maxWidth >= 600.dp

        CyberMatrixGridBackground(modifier = Modifier.fillMaxSize())

        var labSubTab by rememberSaveable { mutableIntStateOf(0) }

        val hideAiFab = currentDestination?.route == ROUTE_AI ||
            currentDestination?.route == ROUTE_FORUM ||
            (currentDestination?.route == ROUTE_ACADEMY && academySubTab == 5)

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                QwerThemeTopBar(
                    isDarkTheme = isDarkTheme,
                    onSelectTheme = viewModel::setThemeMode
                )
            },
            floatingActionButton = {
                if (!hideAiFab) {
                    ExtendedFloatingActionButton(
                        onClick = { navigateTo(ROUTE_AI) },
                        icon = {
                            Icon(
                                imageVector = CyberIcons.AutoAwesome,
                                contentDescription = "Buka Qwer AI"
                            )
                        },
                        text = {
                            Text(
                                text = "Qwer AI",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        containerColor = colors.cyan,
                        contentColor = colors.onAccent,
                        modifier = Modifier.testTag("fab_qwer_ai")
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = colors.surface,
                        contentColor = colors.textPrimary
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    NavItemIcon(
                                        item = item,
                                        selected = selected,
                                        vaultCount = savedReports.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.emerald,
                                    selectedTextColor = colors.emerald,
                                    indicatorColor = colors.elevated,
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = colors.surface,
                        contentColor = colors.textPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    NavItemIcon(
                                        item = item,
                                        selected = selected,
                                        vaultCount = savedReports.size
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.emerald,
                                    selectedTextColor = colors.emerald,
                                    indicatorColor = colors.elevated,
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_AUDIT,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        composable(ROUTE_AUDIT) {
                            AuditScreen(
                                targetInput = targetInput,
                                customTargets = customTargets,
                                isRoeConfirmed = isRoeConfirmed,
                                auditState = webAuditState,
                                telemetryLogs = telemetryLogs,
                                apiPath = apiPathInput,
                                apiMethod = apiMethod,
                                apiProbeState = apiProbeState,
                                onTargetChanged = viewModel::updateTargetInput,
                                onSaveCustomPreset = viewModel::saveCurrentTargetAsCustomPreset,
                                onRemoveCustomPreset = viewModel::removeCustomPreset,
                                onRunAudit = viewModel::runWebAudit,
                                onToggleRoe = {
                                    if (isRoeConfirmed) {
                                        viewModel.revokeRoeAuthorization()
                                    } else {
                                        viewModel.openRoeDialog()
                                    }
                                },
                                onSaveToVault = viewModel::saveCurrentWebAudit,
                                onShareReport = { res -> shareText(viewModel.formatWebAuditReport(res)) },
                                onApiPathChanged = viewModel::updateApiPathInput,
                                onApiMethodSelected = viewModel::selectApiMethod,
                                onRunApiProbe = viewModel::runApiProbe,
                                academyXp = academyXp,
                                 rankTitle = viewModel.rankForXp(academyXp),
                                 isDarkTheme = isDarkTheme,
                                 onSelectTheme = viewModel::setThemeMode,
                                 selectedLevel = selectedEducationLevel,
                                 educationModule = educationModule,
                                 coreConceptGuides = viewModel.coreConceptGuides,
                                 onSelectLevel = viewModel::selectEducationLevel,
                                 onOpenAcademy = {
                                     viewModel.selectAcademySubTab(0)
                                     navigateTo(ROUTE_ACADEMY)
                                 },
                                 onOpenItServer = {
                                     viewModel.selectAcademySubTab(2)
                                     navigateTo(ROUTE_ACADEMY)
                                 },
                                 onOpenApex = {
                                     viewModel.selectAcademySubTab(4)
                                     navigateTo(ROUTE_ACADEMY)
                                 },
                                 onOpenQwerAi = {
                                     navigateTo(ROUTE_AI)
                                 },
                                 onOpenForum = {
                                     navigateTo(ROUTE_FORUM)
                                 },
                                 onCopied = viewModel::notifyCopied
                            )
                        }
                        composable(ROUTE_FORUM) {
                            ForumRoute(
                                snackbarHostState = snackbarHostState,
                                onCopied = viewModel::notifyCopied
                            )
                        }
                        composable(ROUTE_AI) {
                            QwerAiScreen(
                                selectedLevel = selectedEducationLevel,
                                activeTargetHost = targetInput.trim().ifBlank { "qwer.dev" },
                                messages = aiMessages,
                                inputText = aiInput,
                                attachedBitmap = aiAttachedBitmap,
                                chatState = aiChatState,
                                briefTopicInput = aiBriefTopicInput,
                                briefState = aiBriefState,
                                onSelectLevel = viewModel::selectEducationLevel,
                                onInputChanged = viewModel::updateAiInput,
                                onAttachBitmap = viewModel::attachAiBitmap,
                                onSendPrompt = viewModel::sendAiPrompt,
                                onClearChat = viewModel::clearAiChat,
                                onBriefTopicChanged = viewModel::updateAiBriefTopicInput,
                                onGenerateBrief = viewModel::generateAiDefenseBrief,
                                onCopied = viewModel::notifyCopied
                            )
                        }
                        composable(ROUTE_LAB) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(colors.surface.copy(alpha = 0.94f))
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = labSubTab == 0,
                                        onClick = { labSubTab = 0 },
                                        label = { Text(stringResource(R.string.nav_recon)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.emeraldDim,
                                            selectedLabelColor = colors.emerald
                                        ),
                                        modifier = Modifier.testTag("lab_subtab_recon")
                                    )
                                    FilterChip(
                                        selected = labSubTab == 1,
                                        onClick = { labSubTab = 1 },
                                        label = { Text(stringResource(R.string.nav_crypto)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.cyanDim,
                                            selectedLabelColor = colors.cyan
                                        ),
                                        modifier = Modifier.testTag("lab_subtab_crypto")
                                    )
                                    FilterChip(
                                        selected = labSubTab == 2,
                                        onClick = { labSubTab = 2 },
                                        label = {
                                            val suffix = if (savedReports.isNotEmpty()) " (${savedReports.size})" else ""
                                            Text("${stringResource(R.string.nav_vault)}$suffix")
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.emeraldDim,
                                            selectedLabelColor = colors.emerald
                                        ),
                                        modifier = Modifier.testTag("lab_subtab_vault")
                                    )
                                }
                                when (labSubTab) {
                                    0 -> ReconScreen(
                                        domainInput = reconDomainInput,
                                        dnsState = dnsReconState,
                                        ctState = ctSubdomainState,
                                        rdapState = rdapState,
                                        portState = portScanState,
                                        telemetryLogs = telemetryLogs,
                                        onDomainChanged = viewModel::updateReconDomainInput,
                                        onRunDnsRecon = { viewModel.runDnsRecon() },
                                        onRunCtDiscovery = viewModel::runCtSubdomainDiscovery,
                                        onRunRdapLookup = viewModel::runRdapLookup,
                                        onRunPortProbe = viewModel::runPortProbe,
                                        onSaveReconToVault = viewModel::saveCurrentReconToVault,
                                        onCopied = viewModel::notifyCopied
                                    )
                                    1 -> CryptoScreen(
                                        activeSubTab = cryptoSubTab,
                                        jwtInput = jwtInput,
                                        jwtAudit = jwtAuditResult,
                                        hashInput = hashInput,
                                        hmacSecret = hmacSecret,
                                        hashOutput = hashOutput,
                                        passwordInput = passwordInput,
                                        passwordAudit = passwordAudit,
                                        codecMode = codecMode,
                                        codecInput = codecInput,
                                        codecOutput = codecOutput,
                                        onSelectSubTab = viewModel::selectCryptoSubTab,
                                        onJwtChanged = viewModel::updateJwtInput,
                                        onHashInputsChanged = viewModel::updateHashInputs,
                                        onPasswordChanged = viewModel::updatePasswordInput,
                                        onGeneratePassword = viewModel::generateRandomSecurePassword,
                                        onSelectCodecMode = viewModel::selectCodecMode,
                                        onCodecInputChanged = viewModel::updateCodecInput,
                                        onEncodeCodec = viewModel::encodeCodecInput,
                                        onDecodeCodec = viewModel::decodeCodecInput,
                                        onCopied = viewModel::notifyCopied
                                    )
                                    else -> VaultScreen(
                                        reports = savedReports,
                                        onDeleteReport = viewModel::deleteVaultReport,
                                        onClearVault = viewModel::clearVault,
                                        onShareMarkdown = shareText,
                                        onCopied = viewModel::notifyCopied
                                    )
                                }
                            }
                        }
                        composable(ROUTE_ACADEMY) {
                            CyberAcademyScreen(
                                activeSubTab = academySubTab,
                                selectedLevel = selectedEducationLevel,
                                educationModule = educationModule,
                                phishingUrlInput = phishingUrlInput,
                                phishingAnalysis = phishingAnalysis,
                                ctfMissions = viewModel.ctfMissions,
                                solvedCtfIds = solvedCtfIds,
                                codingLessons = viewModel.codingLessons,
                                selectedCodingLesson = selectedCodingLesson,
                                solvedCodingIds = solvedCodingIds,
                                codingEditorInput = codingEditorInput,
                                codingRunResult = codingRunResult,
                                academyXp = academyXp,
                                rankTitle = viewModel.rankForXp(academyXp),
                                glossaryTerms = viewModel.glossaryTerms,
                                coreConceptGuides = viewModel.coreConceptGuides,
                                hygieneChecklist = viewModel.hygieneChecklist,
                                checkedHygieneIds = checkedHygieneIds,
                                hackerReels = viewModel.hackerReels,
                                globalCities = viewModel.globalCities,
                                globalThreatArcs = viewModel.globalThreatArcs,
                                threatCategoryFilter = threatCategoryFilter,
                                liveCveFeed = liveCveFeed,
                                isFeedLoading = isFeedLoading,
                                serverEduModule = serverEduModule,
                                serverHealthTarget = serverHealthTarget,
                                serverHealthState = serverHealthState,
                                virtualServerState = virtualServerState,
                                apexCommand = apexCommand,
                                apexScopeInput = apexScopeInput,
                                apexStackInput = apexStackInput,
                                apexDataInput = apexDataInput,
                                apexPresets = viewModel.apexPresets,
                                apexChainCatalog = viewModel.apexChainCatalog,
                                apexSelectedChains = apexSelectedChains,
                                apexCvssMetrics = apexCvssMetrics,
                                apexReport = apexReport,
                                activeTargetHost = targetInput.trim().ifBlank { "qwer.dev" },
                                aiMessages = aiMessages,
                                aiInput = aiInput,
                                aiAttachedBitmap = aiAttachedBitmap,
                                aiChatState = aiChatState,
                                aiBriefTopicInput = aiBriefTopicInput,
                                aiBriefState = aiBriefState,
                                onSelectSubTab = viewModel::selectAcademySubTab,
                                onSelectLevel = viewModel::selectEducationLevel,
                                onPhishingUrlChanged = viewModel::updatePhishingUrlInput,
                                onRunPhishingCheck = viewModel::runPhishingAnalysis,
                                onSubmitCtf = viewModel::submitCtfAnswer,
                                onSelectCodingLesson = viewModel::selectCodingLesson,
                                onCodingInputChanged = viewModel::updateCodingEditorInput,
                                onRunCodingSandbox = viewModel::runCodingSandbox,
                                onLoadViralDemo = viewModel::loadViralDemoToEditor,
                                onToggleHygiene = viewModel::toggleHygieneItem,
                                onPracticeFromReel = viewModel::jumpToPracticeFromReel,
                                onSelectThreatCategory = viewModel::selectThreatCategory,
                                onRefreshCveFeed = viewModel::refreshGlobalCveFeed,
                                onServerHealthHostChanged = viewModel::updateServerHealthTarget,
                                onRunServerHealthCheck = viewModel::runServerHealthCheck,
                                onRunServerCommand = viewModel::runServerTerminalCommand,
                                onSelectApexCommand = viewModel::selectApexCommand,
                                onApexInputsChanged = viewModel::updateApexInputs,
                                onLoadApexPreset = viewModel::loadApexPreset,
                                onToggleApexChainSignal = viewModel::toggleApexChainSignal,
                                onUpdateApexCvssMetrics = viewModel::updateApexCvssMetrics,
                                onExecuteApexAnalysis = viewModel::executeApexAnalysis,
                                onSaveApexToVault = viewModel::saveCurrentApexToVault,
                                onShareMarkdown = shareText,
                                onAiInputChanged = viewModel::updateAiInput,
                                onAiAttachBitmap = viewModel::attachAiBitmap,
                                onSendAiPrompt = viewModel::sendAiPrompt,
                                onClearAiChat = viewModel::clearAiChat,
                                onAiBriefTopicChanged = viewModel::updateAiBriefTopicInput,
                                onGenerateAiBrief = viewModel::generateAiDefenseBrief,
                                onCopied = viewModel::notifyCopied
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRoeDialog) {
        RoeAuthorizationDialog(
            onConfirm = viewModel::confirmRoeAuthorization,
            onDismiss = viewModel::dismissRoeDialog
        )
    }
}

@Composable
private fun QwerThemeTopBar(
    isDarkTheme: Boolean,
    onSelectTheme: (Boolean) -> Unit
) {
    val colors = CyberTheme.colors
    Surface(
        color = colors.surface.copy(alpha = 0.96f),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.emeraldDim)
                            .border(1.dp, colors.emerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = CyberIcons.Security,
                            contentDescription = "QWER Cyber",
                            tint = colors.emerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "QWER",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            PulsingTelemetryDot(color = colors.emerald)
                        }
                        Text(
                            text = if (isDarkTheme) "Layar Hitam • Cyber SOC" else "Layar Putih • Cyber Paper",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Dual Black / White Cyber Screen Switcher
                Surface(
                    shape = CircleShape,
                    color = colors.elevated,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.testTag("theme_mode_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        ThemeSegmentButton(
                            label = "Hitam",
                            icon = CyberIcons.DarkMode,
                            selected = isDarkTheme,
                            onClick = { onSelectTheme(true) },
                            tag = "theme_mode_dark"
                        )
                        ThemeSegmentButton(
                            label = "Putih",
                            icon = CyberIcons.LightMode,
                            selected = !isDarkTheme,
                            onClick = { onSelectTheme(false) },
                            tag = "theme_mode_light"
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.border.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun ThemeSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val colors = CyberTheme.colors
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .background(if (selected) colors.emerald else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Mode $label",
            tint = if (selected) colors.onAccent else colors.textSecondary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colors.onAccent else colors.textSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun NavItemIcon(
    item: NavDestinationItem,
    selected: Boolean,
    vaultCount: Int
) {
    val colors = CyberTheme.colors
    val icon = if (selected) item.selectedIcon else item.unselectedIcon
    val label = stringResource(item.labelRes)
    if (item.route == ROUTE_LAB && vaultCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = colors.emerald,
                    contentColor = colors.onAccent
                ) {
                    Text(vaultCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
