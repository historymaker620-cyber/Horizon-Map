package com.example.data

data class Badge(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val requirement: String,
    val isUnlocked: Boolean = false
) {
    companion object {
        val ALL_BADGES = listOf(
            Badge(
                id = "first_step",
                title = "Waypoint Pioneer",
                description = "Embarqued on your career transformation by clearing your very first practice quest.",
                emoji = "🧭",
                requirement = "Complete 1 waypoint quest"
            ),
            Badge(
                id = "pathfinder",
                title = "Apex Pathfinder",
                description = "Demonstrated diligence by successfully clearing 3 waypoint quests in a course path.",
                emoji = "🔥",
                requirement = "Complete 3 waypoint quests"
            ),
            Badge(
                id = "course_complete",
                title = "Atlas Champion",
                description = "Mastered a complete career readiness track by clearing all course milestones.",
                emoji = "🏆",
                requirement = "Complete all course waypoints"
            ),
            Badge(
                id = "xp_200",
                title = "Horizon Elite Scholar",
                description = "Sustained deep professional development to accumulate 200 XP or more.",
                emoji = "🌟",
                requirement = "Earn 200 total XP"
            ),
            Badge(
                id = "profile_sync",
                title = "Self-Aware Cartographer",
                description = "Personalized the career simulation map with active skills, intentions, and certifications.",
                emoji = "🗺️",
                requirement = "Save explorer profile details"
            )
        )
    }
}

data class CelebrationEvent(
    val title: String,
    val subtitle: String,
    val xpAwarded: Int,
    val streakUpdated: Int,
    val unlockedBadge: Badge? = null
)

