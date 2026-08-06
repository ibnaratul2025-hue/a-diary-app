package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personal_profile")
data class PersonalProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "Ismail Ibna Ratul",
    val nickname: String = "Ismail",
    val birthday: String = "January 24, 2003",
    val residence: String = "Dhaka, Bangladesh",
    val family: String = "Parents, siblings, and loved ones who inspire my daily journey.",
    val friends: String = "True companions who share long conversations, coffee, and quiet dreams.",
    val dreams: String = "To craft meaningful technology and build a life of freedom, purpose, and impact.",
    val goals: String = "Financial independence, mastering systems design, and traveling across every district of Bangladesh.",
    val thingsILove: String = "Late night coding, warm rain on vintage tea cups, handwritten notes, and quiet morning walks.",
    val thingsIFear: String = "Unfulfilled promise, forgotten memories, and wasted time.",
    val favoriteThings: String = "Books, dark roast coffee, starry monsoon nights, minimalist tools, and serene nature.",
    val lifeStory: String = "Every chapter is written day by day. Through challenges, discoveries, and moments of quiet reflection, this life book captures the unfolding journey.",
    val importantPeople: String = "Family, close mentors, and lifelong friends who shape my world.",
    val personalTimeline: String = "2026: Began documenting life's story in a timeless digital diary."
)
