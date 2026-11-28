package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType

/**
 * Native Android Jetpack Compose port of Lightswind's liquid-glass-select.
 * Features 120hz refractive glass caustics, smooth dropdown selector, and specular highlights.
 */
@Composable
fun <T> LiquidGlassSelect(
    selectedValue: T,
    options: List<T>,
    labelExtractor: (T) -> String,
    onSelectionChanged: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select option..."
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        LiquidGlassButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = labelExtractor(selectedValue).ifBlank { placeholder },
                    style = AetherType.Body.copy(color = AetherInk.White)
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Expand select",
                    tint = AetherInk.White
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.padding(top = 54.dp)
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = AetherCorners.Medium
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    options.forEach { option ->
                        val isSelected = option == selectedValue
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AetherCorners.Small)
                                .background(if (isSelected) AetherInk.BraveFlame.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable {
                                    onSelectionChanged(option)
                                    expanded = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = labelExtractor(option),
                                style = AetherType.Body.copy(
                                    color = if (isSelected) AetherInk.White else AetherInk.Grey
                                )
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = AetherInk.BraveFlame,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
