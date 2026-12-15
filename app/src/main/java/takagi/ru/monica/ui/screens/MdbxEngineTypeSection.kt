package takagi.ru.monica.ui.screens

import takagi.ru.monica.ui.components.MonicaExpandableContent
import takagi.ru.monica.ui.components.MonicaExpansionChevron
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import takagi.ru.monica.R
import takagi.ru.monica.data.MdbxEngineType
import takagi.ru.monica.data.MdbxTigaMode

@Composable
fun MdbxEngineTypeSection(
    selectedEngine: MdbxEngineType,
    onEngineChange: (MdbxEngineType) -> Unit,
    remote: Boolean,
    selectedTigaMode: MdbxTigaMode? = null,
    onTigaModeChange: ((MdbxTigaMode) -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val engineLabel = if (selectedEngine == MdbxEngineType.KOTLIN_MDBX1) "MDBX 1" else "MDBX 2"
    val summary = listOfNotNull(engineLabel, selectedTigaMode?.label).joinToString(" · ")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
            ListItem(
                headlineContent = {
                    Text("数据库选项", fontWeight = FontWeight.SemiBold)
                },
                supportingContent = { Text(summary) },
                leadingContent = {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                },
                trailingContent = {
                    MonicaExpansionChevron(
                        expanded,
                        contentDescription = if (expanded) "收起数据库选项" else "展开数据库选项"
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
            )
            MonicaExpandableContent(expanded) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider()
                    Text("数据库引擎", style = MaterialTheme.typography.labelLarge)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val engines = MdbxEngineType.entries
                        engines.forEachIndexed { index, engine ->
                            SegmentedButton(
                                selected = selectedEngine == engine,
                                onClick = { onEngineChange(engine) },
                                shape = SegmentedButtonDefaults.itemShape(index, engines.size)
                            ) {
                                Text(if (engine == MdbxEngineType.KOTLIN_MDBX1) "MDBX 1" else "MDBX 2")
                            }
                        }
                    }
                    Text(
                        text = when {
                            selectedEngine == MdbxEngineType.RUST_MDBX2 && remote ->
                                "MDBX 2 使用增量同步；远端 .mdbx 仅作为加密 bootstrap"
                            selectedEngine == MdbxEngineType.RUST_MDBX2 ->
                                "MDBX 2 使用 Rust 引擎与本地加密存储"
                            else -> "MDBX 1 保持现有兼容格式与整文件同步"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (selectedTigaMode != null && onTigaModeChange != null) {
                        HorizontalDivider()
                        Text(stringResource(R.string.mdbx_tiga_section), style = MaterialTheme.typography.labelLarge)
                        Text(
                            stringResource(
                                when (selectedTigaMode) {
                                    MdbxTigaMode.POWER -> R.string.mdbx_tiga_power_desc
                                    MdbxTigaMode.MULTI -> R.string.mdbx_tiga_multi_desc
                                    MdbxTigaMode.SKY -> R.string.mdbx_tiga_sky_desc
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            MdbxTigaMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = selectedTigaMode == mode,
                                    onClick = { onTigaModeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index, MdbxTigaMode.entries.size)
                                ) {
                                    Text(mode.label)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
