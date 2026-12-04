package info.cancertools.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import info.cancertools.data.local.BookmarkedCancerEntity
import info.cancertools.data.local.BookmarkedCtcaeEntity
import info.cancertools.data.local.BookmarkedStageEntity
import info.cancertools.data.model.CtcaeVersion
import info.cancertools.ui.common.ZoneImageMapper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    bookmarkedCancers: List<BookmarkedCancerEntity>,
    bookmarkedStages: List<BookmarkedStageEntity>,
    bookmarkedCtcae: List<BookmarkedCtcaeEntity>,
    onOpenCancer: (String) -> Unit,
    onRemoveCancer: (String) -> Unit,
    onRemoveStage: (BookmarkedStageEntity) -> Unit,
    onOpenCtcae: (BookmarkedCtcaeEntity) -> Unit,
    onRemoveCtcae: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        SecondaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Cancers (${bookmarkedCancers.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Stages (${bookmarkedStages.size})") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("CTCAE (${bookmarkedCtcae.size})") }
            )
        }

        when (selectedTab) {
            0 -> {
                if (bookmarkedCancers.isEmpty()) {
                    EmptyBookmarks("No bookmarked cancers yet")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarkedCancers, key = { it.cancerName }) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenCancer(item.cancerName) },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = ZoneImageMapper.imageForZone(item.zoneId)),
                                        contentDescription = item.zoneName,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.cancerName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            item.zoneName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onRemoveCancer(item.cancerName) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (bookmarkedStages.isEmpty()) {
                    EmptyBookmarks("No saved TNM stage calculations yet")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            bookmarkedStages,
                            key = { "${it.cancerName}_${it.tLevel}_${it.nLevel}_${it.mLevel}_${it.gLevel}" }
                        ) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.cancerName} • ${item.stageLevel}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = buildString {
                                                append("${item.tLevel} • ${item.nLevel} • ${item.mLevel}")
                                                if (item.gLevel != "-" && item.gLevel.isNotBlank()) {
                                                    append(" • ${item.gLevel}")
                                                }
                                            },
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    IconButton(onClick = { onRemoveStage(item) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (bookmarkedCtcae.isEmpty()) {
                    EmptyBookmarks("No bookmarked CTCAE events yet")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarkedCtcae, key = { "${it.eventName}_${it.version}" }) { item ->
                            val versionLabel = CtcaeVersion.fromRawName(item.version).displayName
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenCtcae(item) },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.eventName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "$versionLabel • ${item.socName}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onRemoveCtcae(item.eventName, item.version) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyBookmarks(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
