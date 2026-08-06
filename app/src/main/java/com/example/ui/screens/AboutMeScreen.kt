package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PersonalProfileEntity
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*

@Composable
fun AboutMeScreen(
    profile: PersonalProfileEntity,
    onSaveProfile: (PersonalProfileEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditing by remember { mutableStateOf(false) }

    var fullName by remember(profile) { mutableStateOf(profile.fullName) }
    var nickname by remember(profile) { mutableStateOf(profile.nickname) }
    var birthday by remember(profile) { mutableStateOf(profile.birthday) }
    var residence by remember(profile) { mutableStateOf(profile.residence) }
    var family by remember(profile) { mutableStateOf(profile.family) }
    var friends by remember(profile) { mutableStateOf(profile.friends) }
    var dreams by remember(profile) { mutableStateOf(profile.dreams) }
    var goals by remember(profile) { mutableStateOf(profile.goals) }
    var thingsILove by remember(profile) { mutableStateOf(profile.thingsILove) }
    var thingsIFear by remember(profile) { mutableStateOf(profile.thingsIFear) }
    var favoriteThings by remember(profile) { mutableStateOf(profile.favoriteThings) }
    var lifeStory by remember(profile) { mutableStateOf(profile.lifeStory) }
    var importantPeople by remember(profile) { mutableStateOf(profile.importantPeople) }
    var personalTimeline by remember(profile) { mutableStateOf(profile.personalTimeline) }

    PaperPageSurface(
        modifier = modifier,
        showRuledLines = true,
        showMarginLine = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PAGE 10",
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        color = InkMuted
                    )
                    Text(
                        text = "About Me",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                }

                IconButton(
                    onClick = {
                        if (isEditing) {
                            onSaveProfile(
                                profile.copy(
                                    fullName = fullName,
                                    nickname = nickname,
                                    birthday = birthday,
                                    residence = residence,
                                    family = family,
                                    friends = friends,
                                    dreams = dreams,
                                    goals = goals,
                                    thingsILove = thingsILove,
                                    thingsIFear = thingsIFear,
                                    favoriteThings = favoriteThings,
                                    lifeStory = lifeStory,
                                    importantPeople = importantPeople,
                                    personalTimeline = personalTimeline
                                )
                            )
                        }
                        isEditing = !isEditing
                    }
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                        contentDescription = if (isEditing) "Save Profile" else "Edit Profile",
                        tint = if (isEditing) RibbonCrimson else InkDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isEditing) {
                // Read-Only Physical Diary View
                ProfileDetailItem("Full Name", fullName)
                ProfileDetailItem("Nickname", nickname)
                ProfileDetailItem("Birthday", birthday)
                ProfileDetailItem("Where I Live", residence)
                ProfileDetailItem("My Family", family)
                ProfileDetailItem("My Friends", friends)
                ProfileDetailItem("My Dreams", dreams)
                ProfileDetailItem("My Goals", goals)
                ProfileDetailItem("Things I Love", thingsILove)
                ProfileDetailItem("Things I Fear", thingsIFear)
                ProfileDetailItem("My Favorite Things", favoriteThings)
                ProfileDetailItem("My Life Story", lifeStory)
                ProfileDetailItem("Important People", importantPeople)
                ProfileDetailItem("Personal Timeline", personalTimeline)
            } else {
                // Editable Fields
                EditableProfileField("Full Name", fullName) { fullName = it }
                EditableProfileField("Nickname", nickname) { nickname = it }
                EditableProfileField("Birthday", birthday) { birthday = it }
                EditableProfileField("Where I Live", residence) { residence = it }
                EditableProfileField("My Family", family, isMultiline = true) { family = it }
                EditableProfileField("My Friends", friends, isMultiline = true) { friends = it }
                EditableProfileField("My Dreams", dreams, isMultiline = true) { dreams = it }
                EditableProfileField("My Goals", goals, isMultiline = true) { goals = it }
                EditableProfileField("Things I Love", thingsILove, isMultiline = true) { thingsILove = it }
                EditableProfileField("Things I Fear", thingsIFear, isMultiline = true) { thingsIFear = it }
                EditableProfileField("My Favorite Things", favoriteThings, isMultiline = true) { favoriteThings = it }
                EditableProfileField("My Life Story", lifeStory, isMultiline = true) { lifeStory = it }
                EditableProfileField("Important People", importantPeople, isMultiline = true) { importantPeople = it }
                EditableProfileField("Personal Timeline", personalTimeline, isMultiline = true) { personalTimeline = it }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        onSaveProfile(
                            profile.copy(
                                fullName = fullName,
                                nickname = nickname,
                                birthday = birthday,
                                residence = residence,
                                family = family,
                                friends = friends,
                                dreams = dreams,
                                goals = goals,
                                thingsILove = thingsILove,
                                thingsIFear = thingsIFear,
                                favoriteThings = favoriteThings,
                                lifeStory = lifeStory,
                                importantPeople = importantPeople,
                                personalTimeline = personalTimeline
                            )
                        )
                        isEditing = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = InkDark, contentColor = PaperBackground),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Personal Details")
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun ProfileDetailItem(label: String, value: String) {
    if (value.isNotBlank()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = label.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontFamily = FontFamily.Serif,
                color = InkDark,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun EditableProfileField(
    label: String,
    value: String,
    isMultiline: Boolean = false,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = !isMultiline,
            minLines = if (isMultiline) 2 else 1,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = InkDark,
                unfocusedBorderColor = PaperLine,
                focusedContainerColor = PaperBackground,
                unfocusedContainerColor = PaperAged
            )
        )
    }
}
