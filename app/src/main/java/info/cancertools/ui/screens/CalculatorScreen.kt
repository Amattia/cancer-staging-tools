package info.cancertools.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import info.cancertools.data.local.BookmarkedStageEntity
import info.cancertools.data.model.BodyZone
import info.cancertools.data.model.StagingResult
import info.cancertools.data.parser.MedicalXmlParser

@Composable
fun CalculatorScreen(
    zones: List<BodyZone>,
    isLoading: Boolean,
    bookmarkedStages: List<BookmarkedStageEntity>,
    onToggleStageBookmark: (cancerName: String, result: StagingResult, isBookmarked: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val stageableZones = remember(zones) {
        zones.mapNotNull { z ->
            val tnmCancers = z.cancers.filter { it.tnmOn && it.stages.isNotEmpty() }
            if (tnmCancers.isNotEmpty()) z.copy(cancers = tnmCancers) else null
        }
    }

    if (stageableZones.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No staging data available")
        }
        return
    }

    var selectedZoneName by rememberSaveable { mutableStateOf(stageableZones.first().name) }
    val selectedZone = stageableZones.firstOrNull { it.name == selectedZoneName } ?: stageableZones.first()

    var selectedCancerName by rememberSaveable { mutableStateOf(selectedZone.cancers.first().name) }
    val selectedCancer = selectedZone.cancers.firstOrNull { it.name == selectedCancerName }
        ?: selectedZone.cancers.first()

    LaunchedEffect(selectedZone.id) {
        if (selectedZone.cancers.none { it.name == selectedCancerName }) {
            selectedCancerName = selectedZone.cancers.first().name
        }
    }

    val tOptions = remember(selectedCancer) {
        selectedCancer.stages.map { it.cleanT }.distinct()
    }
    var selectedT by rememberSaveable(selectedCancer.name) { mutableStateOf(tOptions.firstOrNull().orEmpty()) }
    if (selectedT !in tOptions) selectedT = tOptions.firstOrNull().orEmpty()

    val nOptions = remember(selectedCancer, selectedT) {
        selectedCancer.stages.filter { it.cleanT == selectedT }.map { it.cleanN }.distinct()
    }
    var selectedN by rememberSaveable(selectedCancer.name, selectedT) { mutableStateOf(nOptions.firstOrNull().orEmpty()) }
    if (selectedN !in nOptions) selectedN = nOptions.firstOrNull().orEmpty()

    val mOptions = remember(selectedCancer, selectedT, selectedN) {
        selectedCancer.stages
            .filter { it.cleanT == selectedT && it.cleanN == selectedN }
            .map { it.cleanM }
            .distinct()
    }
    var selectedM by rememberSaveable(selectedCancer.name, selectedT, selectedN) { mutableStateOf(mOptions.firstOrNull().orEmpty()) }
    if (selectedM !in mOptions) selectedM = mOptions.firstOrNull().orEmpty()

    val gOptions = remember(selectedCancer, selectedT, selectedN, selectedM) {
        selectedCancer.stages
            .filter { it.cleanT == selectedT && it.cleanN == selectedN && it.cleanM == selectedM }
            .map { it.cleanG }
            .distinct()
    }
    var selectedG by rememberSaveable(selectedCancer.name, selectedT, selectedN, selectedM) { mutableStateOf(gOptions.firstOrNull().orEmpty()) }
    if (selectedG !in gOptions) selectedG = gOptions.firstOrNull().orEmpty()

    val result = remember(selectedCancer, selectedT, selectedN, selectedM, selectedG) {
        MedicalXmlParser.calculateStage(selectedCancer, selectedT, selectedN, selectedM, selectedG)
    }

    val isBookmarked = result != null && bookmarkedStages.any {
        it.cancerName == selectedCancer.name &&
            it.tLevel == result.tParam.level &&
            it.nLevel == result.nParam.level &&
            it.mLevel == result.mParam.level &&
            it.gLevel == result.gParam.level
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTwoPane = maxWidth >= 720.dp

        if (isTwoPane) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TnmDropdown(
                            label = "Body Zone",
                            selected = selectedZone.name,
                            options = stageableZones.map { it.name },
                            onSelect = { selectedZoneName = it }
                        )
                    }
                    item {
                        TnmDropdown(
                            label = "Specific Cancer",
                            selected = selectedCancer.name,
                            options = selectedZone.cancers.map { it.name },
                            onSelect = { selectedCancerName = it }
                        )
                    }
                    item {
                        TnmDropdown(
                            label = "Primary Tumor (T)",
                            selected = selectedT,
                            options = tOptions,
                            onSelect = { selectedT = it }
                        )
                    }
                    item {
                        TnmDropdown(
                            label = "Lymph Nodes (N)",
                            selected = selectedN,
                            options = nOptions,
                            onSelect = { selectedN = it }
                        )
                    }
                    item {
                        TnmDropdown(
                            label = "Metastases (M)",
                            selected = selectedM,
                            options = mOptions,
                            onSelect = { selectedM = it }
                        )
                    }
                    if (gOptions.any { it != "-" && it.isNotBlank() }) {
                        item {
                            TnmDropdown(
                                label = "Grade (G)",
                                selected = selectedG,
                                options = gOptions,
                                onSelect = { selectedG = it }
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (result != null) {
                        item {
                            StageResultCard(
                                result = result,
                                notes = selectedCancer.notesS,
                                isBookmarked = isBookmarked,
                                onToggleBookmark = {
                                    onToggleStageBookmark(selectedCancer.name, result, isBookmarked)
                                }
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TnmDropdown(
                        label = "Body Zone",
                        selected = selectedZone.name,
                        options = stageableZones.map { it.name },
                        onSelect = { selectedZoneName = it }
                    )
                }
                item {
                    TnmDropdown(
                        label = "Specific Cancer",
                        selected = selectedCancer.name,
                        options = selectedZone.cancers.map { it.name },
                        onSelect = { selectedCancerName = it }
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            TnmDropdown(
                                label = "Primary Tumor (T)",
                                selected = selectedT,
                                options = tOptions,
                                onSelect = { selectedT = it }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            TnmDropdown(
                                label = "Lymph Nodes (N)",
                                selected = selectedN,
                                options = nOptions,
                                onSelect = { selectedN = it }
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            TnmDropdown(
                                label = "Metastases (M)",
                                selected = selectedM,
                                options = mOptions,
                                onSelect = { selectedM = it }
                            )
                        }
                        if (gOptions.any { it != "-" && it.isNotBlank() }) {
                            Box(modifier = Modifier.weight(1f)) {
                                TnmDropdown(
                                    label = "Grade (G)",
                                    selected = selectedG,
                                    options = gOptions,
                                    onSelect = { selectedG = it }
                                )
                            }
                        }
                    }
                }

                if (result != null) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        StageResultCard(
                            result = result,
                            notes = selectedCancer.notesS,
                            isBookmarked = isBookmarked,
                            onToggleBookmark = {
                                onToggleStageBookmark(selectedCancer.name, result, isBookmarked)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StageResultCard(
    result: StagingResult,
    notes: List<String>,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Resulting Stage",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = result.stageLevel,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save stage",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(10.dp))
            LegendRow(result.tParam.level, result.tParam.desc)
            LegendRow(result.nParam.level, result.nParam.desc)
            LegendRow(result.mParam.level, result.mParam.desc)
            if (result.gParam.level != "-") {
                LegendRow(result.gParam.level, result.gParam.desc)
            }
            if (notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Staging Notes",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                notes.forEach { note ->
                    Text(
                        text = "• $note",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendRow(code: String, description: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = code,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TnmDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
