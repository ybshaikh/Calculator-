package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Translate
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppLanguage
import com.example.model.LocalizedLabels
import com.example.model.labelsFor
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.MaterialCalculatorScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.theme.SteelCalcTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.SteelCalcViewModel
import com.example.ui.viewmodel.formatWeight
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SteelCalcTheme {
                SteelCalcApp()
            }
        }
    }
}

@Composable
fun SteelCalcApp(
    viewModel: SteelCalcViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val calcState by viewModel.calculatorState.collectAsStateWithLifecycle()
    val materialState by viewModel.materialState.collectAsStateWithLifecycle()
    val converterState by viewModel.converterState.collectAsStateWithLifecycle()

    val labels = remember(language) { labelsFor(language) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    BackHandler(enabled = selectedTab != AppTab.CALCULATOR) {
        viewModel.selectTab(AppTab.CALCULATOR)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                SteelCalcTopHeader(
                    labels = labels,
                    language = language,
                    onToggleLanguage = viewModel::toggleLanguage
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == AppTab.CALCULATOR,
                            onClick = { viewModel.selectTab(AppTab.CALCULATOR) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == AppTab.CALCULATOR) {
                                        Icons.Filled.Calculate
                                    } else {
                                        Icons.Outlined.Calculate
                                    },
                                    contentDescription = labels.tabCalculator
                                )
                            },
                            label = {
                                Text(
                                    text = labels.tabCalculator,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_calculator")
                        )

                        NavigationBarItem(
                            selected = selectedTab == AppTab.MATERIAL,
                            onClick = { viewModel.selectTab(AppTab.MATERIAL) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == AppTab.MATERIAL) {
                                        Icons.Filled.Architecture
                                    } else {
                                        Icons.Outlined.Architecture
                                    },
                                    contentDescription = labels.tabMaterial
                                )
                            },
                            label = {
                                Text(
                                    text = labels.tabMaterial,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_material")
                        )

                        NavigationBarItem(
                            selected = selectedTab == AppTab.CONVERTER,
                            onClick = { viewModel.selectTab(AppTab.CONVERTER) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == AppTab.CONVERTER) {
                                        Icons.Filled.Straighten
                                    } else {
                                        Icons.Outlined.Straighten
                                    },
                                    contentDescription = labels.tabConverter
                                )
                            },
                            label = {
                                Text(
                                    text = labels.tabConverter,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_converter")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        NavigationRailItem(
                            selected = selectedTab == AppTab.CALCULATOR,
                            onClick = { viewModel.selectTab(AppTab.CALCULATOR) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == AppTab.CALCULATOR) {
                                        Icons.Filled.Calculate
                                    } else {
                                        Icons.Outlined.Calculate
                                    },
                                    contentDescription = labels.tabCalculator
                                )
                            },
                            label = { Text(labels.tabCalculator) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("rail_tab_calculator")
                        )

                        NavigationRailItem(
                            selected = selectedTab == AppTab.MATERIAL,
                            onClick = { viewModel.selectTab(AppTab.MATERIAL) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == AppTab.MATERIAL) {
                                        Icons.Filled.Architecture
                                    } else {
                                        Icons.Outlined.Architecture
                                    },
                                    contentDescription = labels.tabMaterial
                                )
                            },
                            label = { Text(labels.tabMaterial) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("rail_tab_material")
                        )

                        NavigationRailItem(
                            selected = selectedTab == AppTab.CONVERTER,
                            onClick = { viewModel.selectTab(AppTab.CONVERTER) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == AppTab.CONVERTER) {
                                        Icons.Filled.Straighten
                                    } else {
                                        Icons.Outlined.Straighten
                                    },
                                    contentDescription = labels.tabConverter
                                )
                            },
                            label = { Text(labels.tabConverter) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("rail_tab_converter")
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Crossfade(
                    targetState = selectedTab,
                    label = "tab_crossfade",
                    modifier = Modifier.fillMaxSize()
                ) { tab ->
                    when (tab) {
                        AppTab.CALCULATOR -> CalculatorScreen(
                            state = calcState,
                            labels = labels,
                            onDigit = viewModel::onCalcDigit,
                            onOperator = viewModel::onCalcOperator,
                            onPercent = viewModel::onCalcPercent,
                            onParenthesis = viewModel::onCalcParenthesis,
                            onToggleSign = viewModel::onCalcToggleSign,
                            onBackspace = viewModel::onCalcBackspace,
                            onClear = viewModel::onCalcClear,
                            onEquals = viewModel::onCalcEquals,
                            onReuseHistory = viewModel::onReuseHistory,
                            onClearHistory = viewModel::onClearHistory,
                            onSendToMaterial = viewModel::sendCurrentResultToMaterialLength
                        )

                        AppTab.MATERIAL -> MaterialCalculatorScreen(
                            state = materialState,
                            labels = labels,
                            onSelectShape = viewModel::onSelectShape,
                            onDimensionUnitChange = viewModel::onDimensionUnitChange,
                            onLengthUnitChange = viewModel::onLengthUnitChange,
                            onDim1Change = viewModel::onDim1Change,
                            onDim2Change = viewModel::onDim2Change,
                            onDim3Change = viewModel::onDim3Change,
                            onToggleEqualAngle = viewModel::onToggleEqualAngle,
                            onLengthChange = viewModel::onLengthChange,
                            onQuantityChange = viewModel::onQuantityChange,
                            onStepQuantity = viewModel::onStepQuantity,
                            onResetInputs = viewModel::onResetMaterialInputs,
                            onCopyWeight = { weight ->
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("Steel Weight", "${formatWeight(weight)} kg")
                                )
                                scope.launch {
                                    snackbarHostState.showSnackbar(labels.copiedToast)
                                }
                            },
                            onAddToList = {
                                viewModel.onAddCurrentMaterialToList()
                                scope.launch {
                                    snackbarHostState.showSnackbar(labels.addedToListToast)
                                }
                            },
                            onRemoveSavedItem = viewModel::onRemoveSavedMaterial,
                            onClearSavedItems = viewModel::onClearSavedMaterials
                        )

                        AppTab.CONVERTER -> UnitConverterScreen(
                            state = converterState,
                            labels = labels,
                            onInputChange = viewModel::onConverterInputChange,
                            onDirectionChange = viewModel::onConverterDirectionChange,
                            onSwapDirection = viewModel::onConverterSwapDirection,
                            onPrecisionChange = viewModel::onConverterPrecisionChange,
                            onApplyPresetMm = viewModel::onApplyConverterPresetMm,
                            onCopyResult = { text ->
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("Length Conversion", text)
                                )
                                scope.launch {
                                    snackbarHostState.showSnackbar(labels.convCopiedToast)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SteelCalcTopHeader(
    labels: LocalizedLabels,
    language: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Calculate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = labels.appTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleLanguage)
                    .testTag("language_toggle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Translate,
                        contentDescription = stringResource(R.string.cd_language_toggle),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "मराठी" else "EN",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
