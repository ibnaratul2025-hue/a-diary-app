package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocationMemoryEntity
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*

data class DivisionRegion(
    val name: String,
    val centerOffset: Offset,
    val color: Color
)

@Composable
fun BangladeshMapScreen(
    locationMemories: List<LocationMemoryEntity>,
    selectedLocation: LocationMemoryEntity?,
    onSelectLocation: (LocationMemoryEntity?) -> Unit,
    onAddLocationMemory: (placeName: String, division: String, district: String, lat: Double, lng: Double, date: String, notes: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    PaperPageSurface(
        modifier = modifier,
        showRuledLines = false,
        showMarginLine = false
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "আমার সোনার বাংলা • স্মৃতির মানচিত্র",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = RibbonCrimson
                    )
                    Text(
                        text = "বাংলাদেশের জীবন স্মৃতিকথা",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                }

                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(InkDark)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Location",
                        tint = PaperBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Division Filter Row
            var selectedDivisionFilter by remember { mutableStateOf("ALL") }
            val divisions = listOf(
                "ALL" to "সব বিভাগ",
                "Dhaka" to "ঢাকা",
                "Chittagong" to "চট্টগ্রাম",
                "Sylhet" to "সিলেট",
                "Rajshahi" to "রাজশাহী",
                "Khulna" to "খুলনা",
                "Barisal" to "বরিশাল",
                "Rangpur" to "রংপুর",
                "Mymensingh" to "ময়মনসিংহ"
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(divisions) { (key, label) ->
                    val isSelected = selectedDivisionFilter == key
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedDivisionFilter = key },
                        color = if (isSelected) InkDark else PaperAged,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) GoldFoil else PaperLine)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) PaperBackground else InkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val filteredMemories = remember(locationMemories, selectedDivisionFilter) {
                if (selectedDivisionFilter == "ALL") locationMemories
                else locationMemories.filter { it.division.equals(selectedDivisionFilter, ignoreCase = true) }
            }

            // Interactive Map Canvas Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE8F1F5)) // Soft bay/water background
                    .border(1.5.dp, PaperLine, RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.8f, 3.5f)
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }
            ) {
                // Bangladesh Map Graphic Surface
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                ) {
                    // Vintage Map Illustration
                    Image(
                        painter = painterResource(id = R.drawable.img_bangladesh_map),
                        contentDescription = "Bangladesh Map",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Render Interactive Location Memory Pins on Canvas Coordinates
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Coordinates mapping for Bangladesh bounding box (Lat: 20.5 to 26.6, Lng: 88.0 to 92.7)
                        filteredMemories.forEach { memory ->
                            val normX = ((memory.longitude - 88.0) / (92.7 - 88.0)).toFloat().coerceIn(0.1f, 0.9f)
                            val normY = (1.0f - ((memory.latitude - 20.5) / (26.6 - 20.5))).toFloat().coerceIn(0.1f, 0.9f)

                            val pinX = normX * w
                            val pinY = normY * h

                            // Outer pin aura
                            drawCircle(
                                color = GoldFoil.copy(alpha = 0.4f),
                                radius = 22f,
                                center = Offset(pinX, pinY)
                            )
                            // Pin head
                            drawCircle(
                                color = RibbonCrimson,
                                radius = 12f,
                                center = Offset(pinX, pinY)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5f,
                                center = Offset(pinX, pinY)
                            )
                        }
                    }

                    // Touch Hit Areas for Location Memories
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val w = maxWidth
                        val h = maxHeight

                        filteredMemories.forEach { memory ->
                            val normX = ((memory.longitude - 88.0) / (92.7 - 88.0)).toFloat().coerceIn(0.1f, 0.9f)
                            val normY = (1.0f - ((memory.latitude - 20.5) / (26.6 - 20.5))).toFloat().coerceIn(0.1f, 0.9f)

                            val posX = w * normX
                            val posY = h * normY

                            Box(
                                modifier = Modifier
                                    .offset(x = posX - 20.dp, y = posY - 20.dp)
                                    .size(40.dp)
                                    .clickable { onSelectLocation(memory) }
                            )
                        }
                    }
                }

                // Map Reset Zoom Floating Action Button
                FloatingActionButton(
                    onClick = {
                        scale = 1f
                        offsetX = 0f
                        offsetY = 0f
                    },
                    containerColor = PaperBackground,
                    contentColor = InkDark,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Reset Zoom", modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Visited Locations Horizontal Carousel
            Text(
                text = "LIFE LOCATIONS IN BANGLADESH (${locationMemories.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = InkMuted
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(locationMemories) { memory ->
                    val isSelected = selectedLocation?.id == memory.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectLocation(memory) }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) RibbonCrimson else PaperLine,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        color = if (isSelected) PaperAged else PaperBackground
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = RibbonCrimson,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = memory.placeName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    color = InkDark
                                )
                                Text(
                                    text = "${memory.division} • ${memory.visitDate}",
                                    fontSize = 10.sp,
                                    color = InkMuted
                                )
                            }
                        }
                    }
                }
            }

            // Selected Location Details Card
            if (selectedLocation != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, GoldFoil, RoundedCornerShape(8.dp)),
                    color = PaperAged
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = selectedLocation.placeName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = InkDark
                            )
                            Text(
                                text = selectedLocation.visitDate,
                                fontSize = 12.sp,
                                color = GoldFoil,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Division: ${selectedLocation.division} (${selectedLocation.latitude}, ${selectedLocation.longitude})",
                            fontSize = 11.sp,
                            color = InkMuted
                        )
                        if (selectedLocation.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "“${selectedLocation.notes}”",
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Serif,
                                color = InkDark
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddLocationMemoryDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, div, dist, lat, lng, date, notes ->
                onAddLocationMemory(name, div, dist, lat, lng, date, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AddLocationMemoryDialog(
    onDismiss: () -> Unit,
    onSave: (placeName: String, division: String, district: String, lat: Double, lng: Double, date: String, notes: String) -> Unit
) {
    var placeName by remember { mutableStateOf("") }
    var division by remember { mutableStateOf("Dhaka") }
    var district by remember { mutableStateOf("") }
    var visitDate by remember { mutableStateOf("July 2026") }
    var notes by remember { mutableStateOf("") }
    var latStr by remember { mutableStateOf("23.8103") }
    var lngStr by remember { mutableStateOf("90.4125") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Memory Location in Bangladesh") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = placeName,
                    onValueChange = { placeName = it },
                    label = { Text("Place Name (e.g., Sreemangal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = division,
                    onValueChange = { division = it },
                    label = { Text("Division (Dhaka, Sylhet, Chittagong...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = visitDate,
                    onValueChange = { visitDate = it },
                    label = { Text("Visit Date") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = latStr,
                        onValueChange = { latStr = it },
                        label = { Text("Latitude") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lngStr,
                        onValueChange = { lngStr = it },
                        label = { Text("Longitude") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Personal Notes & Memories") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (placeName.isNotBlank()) {
                        val lat = latStr.toDoubleOrNull() ?: 23.8103
                        val lng = lngStr.toDoubleOrNull() ?: 90.4125
                        onSave(placeName, division, district, lat, lng, visitDate, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = InkDark)
            ) {
                Text("Save Place Memory")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
