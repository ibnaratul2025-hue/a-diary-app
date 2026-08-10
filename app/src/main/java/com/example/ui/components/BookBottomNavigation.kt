package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DiarySection
import com.example.ui.theme.*
import com.example.util.DiaryLanguage

@Composable
fun BookBottomNavigation(
    currentSection: DiarySection,
    onSectionSelected: (DiarySection) -> Unit,
    language: DiaryLanguage = DiaryLanguage.ENGLISH,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp)
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = LeatherDarkBrown,
        contentColor = GoldFoil
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookNavItem(
                label = "প্রচ্ছদ",
                iconSelected = Icons.Filled.Book,
                iconUnselected = Icons.Outlined.Book,
                isSelected = currentSection == DiarySection.COVER,
                onClick = { onSectionSelected(DiarySection.COVER) }
            )

            BookNavItem(
                label = "সূচিপত্র",
                iconSelected = Icons.Filled.MenuBook,
                iconUnselected = Icons.Outlined.MenuBook,
                isSelected = currentSection == DiarySection.INDEX || currentSection == DiarySection.ABOUT_ME || currentSection == DiarySection.SEARCH || currentSection == DiarySection.TRASH || currentSection == DiarySection.FAVORITES || currentSection == DiarySection.ON_THIS_DAY || currentSection == DiarySection.MOOD_TRACKER || currentSection == DiarySection.STORAGE,
                onClick = { onSectionSelected(DiarySection.INDEX) }
            )

            BookNavItem(
                label = "ক্যালেন্ডার",
                iconSelected = Icons.Filled.CalendarMonth,
                iconUnselected = Icons.Outlined.CalendarMonth,
                isSelected = currentSection == DiarySection.CALENDAR,
                onClick = { onSectionSelected(DiarySection.CALENDAR) }
            )

            BookNavItem(
                label = "মানচিত্র",
                iconSelected = Icons.Filled.Map,
                iconUnselected = Icons.Outlined.Map,
                isSelected = currentSection == DiarySection.MAP,
                onClick = { onSectionSelected(DiarySection.MAP) }
            )

            BookNavItem(
                label = "স্মৃতিলেখা",
                iconSelected = Icons.Filled.AutoStories,
                iconUnselected = Icons.Outlined.AutoStories,
                isSelected = currentSection == DiarySection.DAILY_STORIES || currentSection == DiarySection.PAGE_OVERVIEW || currentSection == DiarySection.NEW_ENTRY || currentSection == DiarySection.EDIT_ENTRY,
                onClick = { onSectionSelected(DiarySection.DAILY_STORIES) }
            )
        }
    }
}

@Composable
private fun BookNavItem(
    label: String,
    iconSelected: ImageVector,
    iconUnselected: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) GoldFoil.copy(alpha = 0.25f) else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSelected) iconSelected else iconUnselected,
                contentDescription = label,
                tint = if (isSelected) GoldLight else GoldFoil.copy(alpha = 0.6f),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (isSelected) GoldLight else GoldFoil.copy(alpha = 0.6f)
        )
    }
}
