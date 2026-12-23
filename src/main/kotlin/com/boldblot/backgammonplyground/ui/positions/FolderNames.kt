package com.boldblot.backgammonplyground.ui.positions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.data.CategoryCount
import com.boldblot.backgammonplyground.ui.components.Tooltip

/** The folders saved position [id] is in, at the right: a click opens one. Read again when [refresh] changes. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FolderNames(app: PlyGroundApp, id: Long, refresh: Any?, onOpen: (Long) -> Unit, modifier: Modifier = Modifier) {
    val folders by produceState<List<CategoryCount>?>(null, id, refresh) {
        val ids = app.positions.categoriesOf(id).toSet()
        value = app.positions.categories().filter { it.id in ids }
    }
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    // Its height is kept while they are read, so that nothing below jumps.
    FlowRow(
        modifier.fillMaxWidth().heightIn(min = 22.dp), horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End), verticalArrangement = Arrangement.spacedBy(3.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        val list = folders ?: return@FlowRow
        if (list.isEmpty()) Text("In no folder", style = MaterialTheme.typography.labelMedium, color = quiet)
        list.forEach { f -> FolderChip(f.name) { onOpen(f.id) } }
    }
}

/** The folders of a row in a list ([folders]: id and name), at its top right corner. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FolderChips(folders: List<Pair<Long, String>>, onOpen: (Long) -> Unit, modifier: Modifier = Modifier) = FlowRow(
    modifier, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End), verticalArrangement = Arrangement.spacedBy(3.dp),
) { folders.forEach { (id, name) -> FolderChip(name) { onOpen(id) } } }

@Composable
private fun FolderChip(name: String, onOpen: () -> Unit) {
    val shape = RoundedCornerShape(5.dp)
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    Tooltip("Open the folder $name") {
        Surface(Modifier.clip(shape).clickable(onClick = onOpen), shape = shape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
            Row(Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.Folder, null, Modifier.size(13.dp), tint = quiet)
                Text(name, Modifier.widthIn(max = 220.dp), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
