package com.example.data

import kotlin.math.roundToInt

object CareerReadinessCalculator {

    object SkillMatcher {
        private val aliasGroups: List<Set<String>> = listOf(
            setOf("gcp", "google cloud", "google cloud platform"),
            setOf("aws", "amazon web services"),
            setOf("azure", "microsoft azure"),
            setOf("k8s", "kubernetes"),
            setOf("js", "javascript"),
            setOf("ts", "typescript"),
            setOf("py", "python"),
            setOf("golang", "go"),
            setOf("postgres", "postgresql"),
            setOf("node", "nodejs", "node.js"),
            setOf("tf", "terraform"),
            setOf("ml", "machine learning"),
            setOf("dl", "deep learning"),
            setOf("ai", "generative ai", "genai"),
            setOf("rest", "rest api", "rest apis", "restful apis"),
            setOf("ci/cd", "cicd", "ci cd", "github actions"),
            setOf("react", "reactjs", "react.js"),
            setOf("next", "nextjs", "next.js"),
            setOf("vue", "vuejs", "vue.js"),
            setOf("scikit", "scikit-learn", "sklearn"),
            setOf("rag", "rag & vector databases", "vector databases"),
            setOf("kafka", "event streaming (kafka)", "apache kafka"),
            setOf("spark", "apache spark", "apache spark & iceberg"),
            setOf("dbt", "data modeling & dbt"),
            setOf("opentelemetry", "observability & opentelemetry"),
            setOf("c++", "cpp"),
            setOf("c#", "csharp"),
            setOf("iam", "identity & access management"),
            setOf("appsec", "application security", "web application security"),
            setOf("devsecops", "cloud security"),
            setOf("compose", "jetpack compose"),
            setOf("stats", "statistics", "probability & statistics"),
            setOf("llm", "large language models", "llm evaluation & observability"),
            setOf("r", "r programming")
        )

        private val disjointPairs: Set<Pair<String, String>> = setOf(
            "java" to "javascript",
            "javascript" to "java",
            "sql" to "nosql",
            "nosql" to "sql",
            "c" to "c++",
            "c++" to "c",
            "c" to "c#",
            "c#" to "c",
            "c" to "css",
            "css" to "c",
            "git" to "github actions",
            "github actions" to "git",
            "r" to "react",
            "react" to "r",
            "r" to "rust",
            "rust" to "r",
            "go" to "mongodb",
            "mongodb" to "go"
        )

        fun normalize(skill: String): String =
            skill.trim().lowercase().replace(Regex("\\s+"), " ")

        private fun expandClauses(normalized: String): List<String> {
            val parts = normalized.split(Regex("[&/(),]+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            return (listOf(normalized) + parts).distinct()
        }

        private fun aliasGroupOf(norm: String): Set<String>? =
            aliasGroups.firstOrNull { norm in it }

        fun matches(skillA: String, skillB: String): Boolean {
            val a = normalize(skillA)
            val b = normalize(skillB)
            if (a.isEmpty() || b.isEmpty()) return false
            if (a == b) return true
            if ((a to b) in disjointPairs) return false

            val groupA = aliasGroupOf(a)
            val groupB = aliasGroupOf(b)
            if (groupA != null && groupB != null && groupA === groupB) return true

            val clausesA = expandClauses(a)
            val clausesB = expandClauses(b)
            for (ca in clausesA) {
                for (cb in clausesB) {
                    if (ca == cb) return true
                    if ((ca to cb) in disjointPairs) continue
                    val ga = aliasGroupOf(ca)
                    val gb = aliasGroupOf(cb)
                    if (ga != null && gb != null && ga === gb) return true
                }
            }

            // Whole-word boundary check only for sufficiently descriptive tokens (>= 4 chars)
            val shorter = if (a.length <= b.length) a else b
            val longer = if (a.length <= b.length) b else a
            if (shorter.length >= 4 && !shorter.contains(" ") && (shorter to longer) !in disjointPairs) {
                val boundaryRegex = Regex("(?<![a-z0-9+#.])${Regex.escape(shorter)}(?![a-z0-9+#])")
                if (boundaryRegex.containsMatchIn(longer)) return true
            }
            return false
        }

        fun matchesAny(target: String, pool: Collection<String>): Boolean =
            pool.any { matches(target, it) }
    }

    private val SKILL_PREREQUISITES: Map<String, List<String>> = mapOf(
        "kubernetes" to listOf("linux", "docker"),
        "docker" to listOf("linux", "git"),
        "terraform" to listOf("linux", "aws", "google cloud", "azure"),
        "pytorch" to listOf("python", "mathematics", "statistics"),
        "tensorflow" to listOf("python", "mathematics", "statistics"),
        "scikit-learn" to listOf("python", "statistics"),
        "machine learning" to listOf("python", "statistics", "sql"),
        "deep learning" to listOf("python", "machine learning", "pytorch"),
        "nlp" to listOf("python", "deep learning", "pytorch"),
        "computer vision" to listOf("python", "deep learning", "pytorch"),
        "mlops & model serving" to listOf("python", "docker", "machine learning"),
        "rag & vector databases" to listOf("python", "sql"),
        "llm evaluation & observability" to listOf("python", "rag & vector databases"),
        "prompt & tool orchestration" to listOf("python", "rag & vector databases"),
        "react" to listOf("html", "css", "javascript"),
        "next.js" to listOf("javascript", "react", "typescript"),
        "typescript" to listOf("javascript"),
        "airflow" to listOf("python", "sql"),
        "spark" to listOf("python", "sql"),
        "apache spark & iceberg" to listOf("python", "sql"),
        "event streaming (kafka)" to listOf("sql", "docker"),
        "kafka" to listOf("sql", "docker"),
        "system design" to listOf("sql", "rest apis", "docker"),
        "jetpack compose" to listOf("kotlin"),
        "coroutines" to listOf("kotlin"),
        "observability & opentelemetry" to listOf("linux", "docker"),
        "prometheus" to listOf("linux", "docker"),
        "grafana" to listOf("linux", "docker")
    )

    fun orderSkillsByPrerequisites(skills: List<String>): List<String> {
        val unique = skills.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { SkillMatcher.normalize(it) }
        if (unique.size <= 1) return unique

        val remaining = unique.toMutableList()
        val ordered = mutableListOf<String>()

        while (remaining.isNotEmpty()) {
            val nextIdx = remaining.indexOfFirst { candidate ->
                val normCand = SkillMatcher.normalize(candidate)
                val prereqs = SKILL_PREREQUISITES.entries
                    .firstOrNull { SkillMatcher.matches(it.key, normCand) }
                    ?.value
                    .orEmpty()
                prereqs.none { req ->
                    remaining.any { other ->
                        other !== candidate && SkillMatcher.matches(req, other)
                    }
                }
            }
            val pickIdx = if (nextIdx >= 0) nextIdx else 0
            ordered.add(remaining.removeAt(pickIdx))
        }
        return ordered
    }

    fun getRequiredSkillsForCareer(targetCareer: String): List<String> {
        val trimmed = targetCareer.trim()
        if (trimmed.isEmpty()) {
            return listOf("Python", "SQL", "Git", "System Design", "Docker", "Cloud Architecture")
        }

        val preset = PresetRoles.ROLES.find { it.name.equals(trimmed, ignoreCase = true) }
        if (preset != null) return preset.skills

        val oasis = HighVacancyRoles.findByTitle(trimmed)
        if (oasis != null) return oasis.requiredSkills

        val fuzzyPreset = PresetRoles.ROLES.firstOrNull {
            it.name.contains(trimmed, ignoreCase = true) || trimmed.contains(it.name, ignoreCase = true)
        }
        if (fuzzyPreset != null) return fuzzyPreset.skills

        val fuzzyOasis = HighVacancyRoles.ROLES.firstOrNull {
            it.title.contains(trimmed, ignoreCase = true) || trimmed.contains(it.title, ignoreCase = true)
        }
        if (fuzzyOasis != null) return fuzzyOasis.requiredSkills

        // Word-overlap scoring across both PresetRoles and HighVacancyRoles
        val stopWords = setOf("the", "and", "for", "with", "developer", "engineer", "specialist", "analyst", "architect")
        fun tokenizeRole(name: String): Set<String> =
            name.lowercase()
                .split(Regex("[^a-z0-9+]+"))
                .map {
                    when (it) {
                        "ml" -> "machine"
                        "ai" -> "intelligence"
                        "k8s" -> "kubernetes"
                        "sec", "appsec", "cybersec" -> "security"
                        "sre", "infra" -> "reliability"
                        "mobile" -> "android"
                        else -> it
                    }
                }
                .filter { it.length >= 2 }
                .toSet()

        val queryTokens = tokenizeRole(trimmed)
        val meaningfulQuery = queryTokens - stopWords

        data class ScoredRole(val skills: List<String>, val score: Double)
        val candidates = PresetRoles.ROLES.map { it.name to it.skills } +
            HighVacancyRoles.ROLES.map { it.title to it.requiredSkills }

        val best = candidates.map { (title, skills) ->
            val titleTokens = tokenizeRole(title)
            val strongHits = (meaningfulQuery intersect titleTokens).size * 3.0
            val weakHits = ((queryTokens intersect titleTokens) - meaningfulQuery).size * 0.5
            ScoredRole(skills, strongHits + weakHits)
        }.maxByOrNull { it.score }

        if (best != null && best.score >= 3.0) {
            return best.skills
        }

        return listOf("Python", "SQL", "Git", "System Design", "Docker", "Cloud Architecture")
    }

    fun evaluateReadiness(
        targetCareer: String,
        experienceLevel: String,
        ownedSkills: List<String>,
        neededSkills: List<String>,
        goals: String,
        completedCourses: List<String>,
        completedProjects: List<PortfolioProject>,
        completedStepCount: Int,
        totalRoadmapSteps: Int,
        verifiedSkills: Set<String> = emptySet()
    ): CareerReadinessReport {
        val required = getRequiredSkillsForCareer(targetCareer)
        val cleanOwned = ownedSkills.map { it.trim() }.filter { it.isNotEmpty() }
        val cleanVerified = verifiedSkills.map { it.trim() }.filter { it.isNotEmpty() }

        val matchedSkills = required.filter { SkillMatcher.matchesAny(it, cleanOwned) }
        val matchedCount = matchedSkills.size
        val verifiedMatchCount = matchedSkills.count { SkillMatcher.matchesAny(it, cleanVerified) }
        val weightedMatchScore = matchedSkills.sumOf { req ->
            if (SkillMatcher.matchesAny(req, cleanVerified)) 1.0 else 0.78
        }
        val technicalSkillsPct = if (required.isNotEmpty()) {
            val denominator = required.size.coerceAtMost(10).coerceAtLeast(1)
            ((weightedMatchScore / denominator) * 100.0).roundToInt().coerceIn(8, 100)
        } else 35

        // Portfolio & Projects (0-100): 0 -> 15%, 1 -> 55%, 2 -> 80%, 3+ -> 95-100%
        val relevantProjects = completedProjects.count { proj ->
            proj.targetCareer.equals(targetCareer, ignoreCase = true) ||
                proj.skillsDemonstrated.any { s -> SkillMatcher.matchesAny(s, required) }
        }
        val portfolioPct = when {
            completedProjects.isEmpty() -> 15
            completedProjects.size == 1 -> if (relevantProjects >= 1) 60 else 45
            completedProjects.size == 2 -> if (relevantProjects >= 1) 82 else 68
            else -> if (relevantProjects >= 2) 96 else 85
        }

        // Experience score
        val experiencePct = when (experienceLevel.lowercase()) {
            "advanced", "senior" -> 90
            "intermediate", "mid-level" -> 68
            "switcher" -> 42
            else -> 36
        }

        // Career Alignment: target selected + goal clarity + skill overlap
        val goalClarity = if (goals.trim().length >= 25) 25 else if (goals.trim().isNotEmpty()) 12 else 0
        val alignmentBase = ((matchedCount.toDouble() / required.size.coerceAtLeast(1)) * 75.0).roundToInt()
        val careerAlignmentPct = (alignmentBase + goalClarity).coerceIn(20, 100)

        // Learning Progress: completed courses + completed roadmap steps
        val stepRatio = if (totalRoadmapSteps > 0) {
            (completedStepCount.toDouble() / totalRoadmapSteps) * 65.0
        } else 0.0
        val courseBonus = (completedCourses.size * 12).coerceAtMost(45)
        val learningProgressPct = (stepRatio.roundToInt() + courseBonus).coerceIn(10, 100)

        // Profile Completeness
        var completeness = 20
        if (ownedSkills.size >= 3) completeness += 25 else if (ownedSkills.isNotEmpty()) completeness += 12
        if (goals.trim().length >= 15) completeness += 20
        if (targetCareer.isNotBlank()) completeness += 15
        if (completedCourses.isNotEmpty()) completeness += 10
        if (completedProjects.isNotEmpty()) completeness += 10
        val profileCompletenessPct = completeness.coerceIn(0, 100)

        val weightedScore = (
            technicalSkillsPct * 0.35 +
                portfolioPct * 0.22 +
                careerAlignmentPct * 0.16 +
                learningProgressPct * 0.14 +
                experiencePct * 0.08 +
                profileCompletenessPct * 0.05
            ).roundToInt().coerceIn(5, 99)

        val verifiedLabel = if (verifiedMatchCount > 0) " ($verifiedMatchCount verified)" else ""
        val dimensions = listOf(
            ReadinessDimension("Technical Skills", technicalSkillsPct, "$matchedCount of ${required.size} target competencies$verifiedLabel"),
            ReadinessDimension("Portfolio & Projects", portfolioPct, "${completedProjects.size} verified project${if (completedProjects.size == 1) "" else "s"}"),
            ReadinessDimension("Career Alignment", careerAlignmentPct, "Match with $targetCareer & stated goals"),
            ReadinessDimension("Learning Progress", learningProgressPct, "${completedCourses.size} courses • $completedStepCount steps done"),
            ReadinessDimension("Experience", experiencePct, "$experienceLevel preparation tier"),
            ReadinessDimension("Profile Completeness", profileCompletenessPct, "Skills, target role, goals & proof")
        )

        val tips = mutableListOf<ReadinessImprovementTip>()
        if (completedProjects.isEmpty()) {
            tips.add(
                ReadinessImprovementTip(
                    title = "Build one end-to-end portfolio project",
                    description = "Completing a qualifying project proves applied skill mastery for $targetCareer.",
                    potentialLift = "Portfolio 15% → ~60%"
                )
            )
        } else if (completedProjects.size == 1) {
            tips.add(
                ReadinessImprovementTip(
                    title = "Ship a second production-deployed project",
                    description = "Adding deployment, tests, and observability metrics strengthens technical proof.",
                    potentialLift = "Portfolio $portfolioPct% → ~82%"
                )
            )
        }
        val topMissing = required.filter { req -> !SkillMatcher.matchesAny(req, cleanOwned) }
        if (topMissing.isNotEmpty()) {
            val nextSkill = orderSkillsByPrerequisites(topMissing).firstOrNull() ?: topMissing.first()
            tips.add(
                ReadinessImprovementTip(
                    title = "Master core gap: $nextSkill",
                    description = "Closing $nextSkill removes a primary bottleneck in your $targetCareer map.",
                    potentialLift = "Technical Skills +${(100 / required.size.coerceAtLeast(5)).coerceIn(8, 18)}%"
                )
            )
        }
        if (completedStepCount < 3) {
            tips.add(
                ReadinessImprovementTip(
                    title = "Complete your next 2 Roadmap waypoints",
                    description = "Consistent step execution pushes your active journey forward and raises learning progress.",
                    potentialLift = "Learning Progress +18%"
                )
            )
        }
        val unverifiedTargetSkill = matchedSkills.firstOrNull { !SkillMatcher.matchesAny(it, cleanVerified) }
        if (unverifiedTargetSkill != null) {
            tips.add(
                ReadinessImprovementTip(
                    title = "Verify claimed skill: $unverifiedTargetSkill",
                    description = "Pass a quick scenario quiz in Profile to upgrade $unverifiedTargetSkill from self-declared to verified.",
                    potentialLift = "Technical Skills weight +22%"
                )
            )
        }
        if (goals.trim().length < 20) {
            tips.add(
                ReadinessImprovementTip(
                    title = "Clarify your target career intentions in Profile",
                    description = "Detailed career goals sharpen Gemini recommendations and alignment tracking.",
                    potentialLift = "Profile Completeness +20%"
                )
            )
        }
        if (tips.isEmpty()) {
            tips.add(
                ReadinessImprovementTip(
                    title = "Validate against real job descriptions",
                    description = "Use Analyze → Job Description to test readiness against live role postings.",
                    potentialLift = "Interview & Role Alignment"
                )
            )
        }

        return CareerReadinessReport(
            overallScore = weightedScore,
            targetCareer = targetCareer,
            technicalSkillsPct = technicalSkillsPct,
            portfolioPct = portfolioPct,
            careerAlignmentPct = careerAlignmentPct,
            learningProgressPct = learningProgressPct,
            profileCompletenessPct = profileCompletenessPct,
            experiencePct = experiencePct,
            dimensions = dimensions,
            biggestOpportunity = tips.first(),
            improvements = tips
        )
    }

    fun buildPersistentRoadmap(
        targetCareer: String,
        ownedSkills: List<String>,
        neededSkills: List<String>,
        experienceLevel: String,
        completedStepKeys: Set<String>,
        completedProjects: List<PortfolioProject>,
        optimizeForMasteredSkills: Boolean = false
    ): List<PersistentRoadmapNode> {
        val cleanOwned = ownedSkills.map { it.trim() }.filter { it.isNotEmpty() }
        val required = getRequiredSkillsForCareer(targetCareer)

        // Prioritize gaps cleanly via SkillMatcher and topological prerequisite order
        val missingRequired = required.filter { req -> !SkillMatcher.matchesAny(req, cleanOwned) }
        val extraNeeded = neededSkills.filter { need ->
            !SkillMatcher.matchesAny(need, cleanOwned) &&
                !SkillMatcher.matchesAny(need, missingRequired)
        }

        val orderedSkills = orderSkillsByPrerequisites(missingRequired + extraNeeded).take(4)
        val foundationSkills = orderSkillsByPrerequisites(required).take(2)
        val recommendedProject = PortfolioProjectCatalog.getPrimaryRecommendation(
            targetCareer = targetCareer,
            ownedSkills = ownedSkills,
            completedProjectTitles = completedProjects.map { it.title.lowercase() }.toSet()
        )

        val nodes = mutableListOf<PersistentRoadmapNode>()
        var stepNum = 1
        val weeksPerSkill = when (experienceLevel.lowercase()) {
            "beginner" -> "2–3 weeks"
            "advanced", "senior" -> "1 week"
            else -> "1–2 weeks"
        }

        // Step 1: Core foundation check or first critical skill
        val firstLearnSkill = orderedSkills.firstOrNull() ?: foundationSkills.firstOrNull() ?: "Core Fundamentals"
        val step1Id = "roadmap_${targetCareer}_learn_1"
        val firstAlreadyMastered = SkillMatcher.matchesAny(firstLearnSkill, cleanOwned)
        val shouldSkipMasteredFoundations = optimizeForMasteredSkills && orderedSkills.isEmpty()

        if (!shouldSkipMasteredFoundations) {
            nodes.add(
                PersistentRoadmapNode(
                    id = step1Id,
                    stepNumber = stepNum++,
                    phase = RoadmapPhase.LEARN,
                    title = if (optimizeForMasteredSkills && firstAlreadyMastered) {
                        "Fast-Tracked: $firstLearnSkill (Mastered)"
                    } else {
                        "Master $firstLearnSkill Foundations"
                    },
                    goal = if (optimizeForMasteredSkills && firstAlreadyMastered) {
                        "Already verified/owned in your profile — skipped to focus your effort on remaining gaps."
                    } else {
                        "Build working fluency in $firstLearnSkill for $targetCareer workflows."
                    },
                    requiredSkills = listOf(firstLearnSkill),
                    resources = HighVacancyRoles.getCoursesForSkill(firstLearnSkill),
                    estimatedEffort = if (optimizeForMasteredSkills && firstAlreadyMastered) "Verified ✓" else weeksPerSkill,
                    dependencies = listOf("Explorer Profile Skills"),
                    isCompleted = completedStepKeys.contains(step1Id) || firstAlreadyMastered,
                    isUnlocked = true
                )
            )
        }

        // Step 2: Second priority skill
        val secondSkill = orderedSkills.getOrNull(1) ?: foundationSkills.getOrNull(1)
        val secondAlreadyMastered = secondSkill != null && SkillMatcher.matchesAny(secondSkill, cleanOwned)
        if (secondSkill != null &&
            !SkillMatcher.matches(secondSkill, firstLearnSkill) &&
            !(optimizeForMasteredSkills && secondAlreadyMastered)
        ) {
            val step2Id = "roadmap_${targetCareer}_learn_2"
            val prevDone = nodes.lastOrNull()?.isCompleted ?: true
            nodes.add(
                PersistentRoadmapNode(
                    id = step2Id,
                    stepNumber = stepNum++,
                    phase = RoadmapPhase.LEARN,
                    title = "Learn $secondSkill & Applied Tooling",
                    goal = "Apply $secondSkill alongside $firstLearnSkill in structured labs.",
                    requiredSkills = listOf(secondSkill),
                    resources = HighVacancyRoles.getCoursesForSkill(secondSkill),
                    estimatedEffort = weeksPerSkill,
                    dependencies = listOf(nodes.lastOrNull()?.title ?: "Explorer Profile Skills"),
                    isCompleted = completedStepKeys.contains(step2Id) || secondAlreadyMastered,
                    isUnlocked = prevDone || secondAlreadyMastered
                )
            )
        }

        // Step 3: Practical Mini-Build (BUILD)
        val miniSkill = orderedSkills.getOrNull(2) ?: secondSkill ?: firstLearnSkill
        val step3Id = "roadmap_${targetCareer}_build_mini"
        val prevDone3 = nodes.lastOrNull()?.isCompleted ?: true
        nodes.add(
            PersistentRoadmapNode(
                id = step3Id,
                stepNumber = stepNum++,
                phase = RoadmapPhase.BUILD,
                title = "Complete Hands-On $miniSkill Lab Project",
                goal = "Bridge theory and execution by implementing a focused sandbox repository.",
                requiredSkills = listOf(firstLearnSkill, miniSkill).distinctBy { SkillMatcher.normalize(it) },
                resources = HighVacancyRoles.getCoursesForSkill(miniSkill),
                estimatedEffort = "1–2 weeks",
                dependencies = listOf(nodes.lastOrNull()?.title ?: "Core Stack Fluency"),
                isCompleted = completedStepKeys.contains(step3Id) || completedProjects.isNotEmpty(),
                isUnlocked = prevDone3
            )
        )

        // Step 4: Additional specialization skill ONLY if distinct from Step 1, Step 2, and Step 3
        val thirdSkill = orderedSkills.getOrNull(3)
        if (thirdSkill != null &&
            !SkillMatcher.matches(thirdSkill, firstLearnSkill) &&
            (secondSkill == null || !SkillMatcher.matches(thirdSkill, secondSkill)) &&
            !SkillMatcher.matches(thirdSkill, miniSkill)
        ) {
            val step4Id = "roadmap_${targetCareer}_learn_3"
            val prevDone4 = nodes.last().isCompleted
            val thirdMastered = SkillMatcher.matchesAny(thirdSkill, cleanOwned)
            nodes.add(
                PersistentRoadmapNode(
                    id = step4Id,
                    stepNumber = stepNum++,
                    phase = RoadmapPhase.LEARN,
                    title = "Specialize in $thirdSkill Architecture",
                    goal = "Strengthen production readiness and systems depth with $thirdSkill.",
                    requiredSkills = listOf(thirdSkill),
                    resources = HighVacancyRoles.getCoursesForSkill(thirdSkill),
                    estimatedEffort = weeksPerSkill,
                    dependencies = listOf(nodes.last().title),
                    isCompleted = completedStepKeys.contains(step4Id) || thirdMastered,
                    isUnlocked = prevDone4 || thirdMastered
                )
            )
        }

        // Step 5: Flagship Portfolio Project (BUILD)
        val step5Id = "roadmap_${targetCareer}_build_portfolio"
        val prevDone5 = nodes.last().isCompleted
        val hasCompletedTargetProj = completedProjects.any {
            it.title.equals(recommendedProject.title, ignoreCase = true) ||
                it.targetCareer.equals(targetCareer, ignoreCase = true)
        }
        nodes.add(
            PersistentRoadmapNode(
                id = step5Id,
                stepNumber = stepNum++,
                phase = RoadmapPhase.BUILD,
                title = "Build Portfolio Project: ${recommendedProject.title}",
                goal = recommendedProject.whyThisProject,
                requiredSkills = recommendedProject.skillsDemonstrated,
                resources = emptyList(),
                estimatedEffort = "2–3 weeks",
                dependencies = listOf(nodes.last().title),
                isCompleted = completedStepKeys.contains(step5Id) || hasCompletedTargetProj,
                isUnlocked = prevDone5 || hasCompletedTargetProj,
                linkedProjectId = recommendedProject.id
            )
        )

        // Step 6: Deploy & Document Proof (PROVE)
        val step6Id = "roadmap_${targetCareer}_prove_deploy"
        val prevDone6 = nodes.last().isCompleted
        nodes.add(
            PersistentRoadmapNode(
                id = step6Id,
                stepNumber = stepNum++,
                phase = RoadmapPhase.PROVE,
                title = "Deploy Project & Document Architecture",
                goal = "Publish live demo, automated tests, benchmarks, and clear architecture diagrams.",
                requiredSkills = listOf("Git", "Testing", "CI/CD"),
                resources = PresetRoles.getCoursesForSkill("Git"),
                estimatedEffort = "1 week",
                dependencies = listOf(nodes.last().title),
                isCompleted = completedStepKeys.contains(step6Id),
                isUnlocked = prevDone6
            )
        )

        // Step 7: Role-Specific Interview & Resume Proof (PROVE)
        val step7Id = "roadmap_${targetCareer}_prove_interview"
        val prevDone7 = nodes.last().isCompleted
        nodes.add(
            PersistentRoadmapNode(
                id = step7Id,
                stepNumber = stepNum,
                phase = RoadmapPhase.PROVE,
                title = "Prepare for $targetCareer Interviews",
                goal = "Practice system design trade-offs, domain scenarios, and quantify project outcomes.",
                requiredSkills = listOf("System Design", "Problem Solving"),
                resources = PresetRoles.getCoursesForSkill("System Design"),
                estimatedEffort = "1–2 weeks",
                dependencies = listOf(nodes.last().title),
                isCompleted = completedStepKeys.contains(step7Id),
                isUnlocked = prevDone7
            )
        )

        return nodes
    }

    fun pickNextBestStep(
        targetCareer: String,
        roadmapNodes: List<PersistentRoadmapNode>,
        readiness: CareerReadinessReport,
        recommendedProject: PortfolioProjectSpec,
        completedProjectsCount: Int
    ): NextBestStep {
        val currentNode = roadmapNodes.firstOrNull { !it.isCompleted && it.isUnlocked }
            ?: roadmapNodes.firstOrNull { !it.isCompleted }

        if (currentNode != null && currentNode.phase == RoadmapPhase.BUILD && currentNode.linkedProjectId != null) {
            return NextBestStep(
                title = "Build: ${recommendedProject.title}",
                phase = RoadmapPhase.BUILD,
                whyPriority = "You have core foundational skills ready. Shipping a concrete portfolio project currently yields the highest jump in Career Readiness.",
                estimatedEffort = currentNode.estimatedEffort,
                prerequisites = currentNode.dependencies,
                expectedReadinessImpact = "Portfolio ${readiness.portfolioPct}% → ~${(readiness.portfolioPct + 35).coerceAtMost(95)}%",
                actionTarget = "project"
            )
        }

        if (currentNode != null) {
            return NextBestStep(
                title = currentNode.title,
                phase = currentNode.phase,
                whyPriority = currentNode.goal,
                estimatedEffort = currentNode.estimatedEffort,
                prerequisites = currentNode.dependencies,
                expectedReadinessImpact = readiness.biggestOpportunity.potentialLift,
                actionTarget = "roadmap"
            )
        }

        return if (completedProjectsCount == 0) {
            NextBestStep(
                title = "Build: ${recommendedProject.title}",
                phase = RoadmapPhase.BUILD,
                whyPriority = "Demonstrate applied mastery for $targetCareer with a verifiable project.",
                estimatedEffort = "2–3 weeks",
                prerequisites = recommendedProject.skillsDemonstrated.take(2),
                expectedReadinessImpact = "Portfolio +35%",
                actionTarget = "project"
            )
        } else {
            NextBestStep(
                title = "Benchmark Readiness Against Live Job Postings",
                phase = RoadmapPhase.PROVE,
                whyPriority = "Your core steps are complete. Run a Job Description Analysis in Analyze to uncover any niche hiring gaps.",
                estimatedEffort = "15 mins",
                prerequisites = listOf("Completed Roadmap Core"),
                expectedReadinessImpact = "Targeted Interview Prep",
                actionTarget = "analyze"
            )
        }
    }

    fun buildJourneyStages(roadmapNodes: List<PersistentRoadmapNode>): List<JourneyStage> {
        var foundCurrent = false
        return roadmapNodes.take(5).mapIndexed { idx, node ->
            when {
                node.isCompleted -> JourneyStage(
                    label = node.title.removePrefix("Master ").removePrefix("Learn ").removePrefix("Build Portfolio Project: "),
                    stateLabel = "DONE",
                    isDone = true,
                    isCurrent = false
                )
                !foundCurrent && node.isUnlocked -> {
                    foundCurrent = true
                    JourneyStage(
                        label = node.title.removePrefix("Master ").removePrefix("Learn ").removePrefix("Build Portfolio Project: "),
                        stateLabel = "IN PROGRESS",
                        isDone = false,
                        isCurrent = true
                    )
                }
                foundCurrent && idx <= 2 -> JourneyStage(
                    label = node.title.removePrefix("Master ").removePrefix("Learn ").removePrefix("Build Portfolio Project: "),
                    stateLabel = "NEXT",
                    isDone = false,
                    isCurrent = false
                )
                node.phase == RoadmapPhase.PROVE -> JourneyStage(
                    label = node.title,
                    stateLabel = "FUTURE",
                    isDone = false,
                    isCurrent = false
                )
                else -> JourneyStage(
                    label = node.title.removePrefix("Master ").removePrefix("Learn ").removePrefix("Build Portfolio Project: "),
                    stateLabel = "LOCKED",
                    isDone = false,
                    isCurrent = false
                )
            }
        }
    }

    fun buildCareerMilestones(
        ownedSkills: List<String>,
        targetCareer: String,
        completedProjects: List<PortfolioProject>,
        completedStepsCount: Int,
        readinessScore: Int
    ): List<CareerMilestone> {
        val hasFoundation = ownedSkills.size >= 3
        val hasProgress = completedStepsCount >= 2
        val hasProject = completedProjects.isNotEmpty()
        val isApplicationReady = readinessScore >= 70 && hasProject
        val isInterviewReady = readinessScore >= 82 && completedStepsCount >= 4 && hasProject

        return listOf(
            CareerMilestone(
                id = "m_foundation",
                title = "Core Technical Foundation",
                detail = "3+ verified technical skills in your Explorer Profile",
                status = if (hasFoundation) "COMPLETED" else "ACTIVE"
            ),
            CareerMilestone(
                id = "m_roadmap_momentum",
                title = "$targetCareer Skill Momentum",
                detail = "Complete at least 2 Roadmap steps toward your destination",
                status = when {
                    hasProgress -> "COMPLETED"
                    hasFoundation -> "ACTIVE"
                    else -> "UPCOMING"
                }
            ),
            CareerMilestone(
                id = "m_first_project",
                title = "First Portfolio Proof Project",
                detail = "Build & log a project demonstrating target role skills",
                status = when {
                    hasProject -> "COMPLETED"
                    hasProgress -> "ACTIVE"
                    else -> "UPCOMING"
                }
            ),
            CareerMilestone(
                id = "m_app_ready",
                title = "Application Readiness Milestone (70+)",
                detail = "Strong skill coverage + at least 1 portfolio project",
                status = when {
                    isApplicationReady -> "COMPLETED"
                    hasProject -> "ACTIVE"
                    else -> "UPCOMING"
                }
            ),
            CareerMilestone(
                id = "m_interview_ready",
                title = "Interview Preparation Ready",
                detail = "Completed core roadmap, proof project & interview prep",
                status = when {
                    isInterviewReady -> "COMPLETED"
                    isApplicationReady -> "ACTIVE"
                    else -> "UPCOMING"
                }
            )
        )
    }

    fun discoverMatchingCareers(
        currentSkills: List<String>,
        experienceLevel: String,
        goals: String,
        resumeText: String
    ): List<CareerDiscoveryMatch> {
        val resumeExtracted = extractSkillsFromFreeText(resumeText)
        val combinedSkills = (currentSkills + resumeExtracted)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { SkillMatcher.normalize(it) }
        val goalsLower = goals.lowercase()
        val expLower = experienceLevel.lowercase()

        data class UnifiedRole(
            val title: String,
            val skills: List<String>,
            val opportunity: String?
        )

        val seenTitles = mutableSetOf<String>()
        val unifiedCandidates = buildList {
            PresetRoles.ROLES.forEach { role ->
                if (seenTitles.add(role.name.lowercase())) {
                    val oasisMatch = HighVacancyRoles.ROLES.firstOrNull {
                        it.title.equals(role.name, ignoreCase = true) ||
                            it.title.contains(role.name.substringBefore(" "), ignoreCase = true)
                    }
                    add(UnifiedRole(role.name, role.skills, oasisMatch?.vacancySignal))
                }
            }
            HighVacancyRoles.ROLES.forEach { oasis ->
                if (seenTitles.add(oasis.title.lowercase())) {
                    add(UnifiedRole(oasis.title, oasis.requiredSkills, oasis.vacancySignal))
                }
            }
        }

        val scored = unifiedCandidates.map { candidate ->
            val req = candidate.skills
            val matched = req.filter { r -> SkillMatcher.matchesAny(r, combinedSkills) }
            val missing = req.filter { r -> !matched.contains(r) }
            val rawRatio = if (req.isNotEmpty()) (matched.size.toDouble() / req.size) else 0.0
            val goalBoost = if (candidate.title.split(Regex("[\\s/&()]+"))
                    .any { word -> word.length > 3 && goalsLower.contains(word.lowercase()) }
            ) 10 else 0
            val alignment = ((rawRatio * 88.0) + goalBoost + 8).roundToInt().coerceIn(18, 96)

            val difficulty = when {
                missing.size <= 3 -> "Low Friction"
                missing.size <= 6 -> "Moderate Transition"
                else -> "Deep Upskill Track"
            }
            val prepRange = when {
                expLower.contains("advanced") || expLower.contains("senior") -> when {
                    missing.size <= 3 -> "2–5 weeks"
                    missing.size <= 6 -> "1–2 months"
                    else -> "2–4 months"
                }
                expLower.contains("beginner") -> when {
                    missing.size <= 3 -> "6–10 weeks"
                    missing.size <= 6 -> "3–5 months"
                    else -> "5–8 months"
                }
                else -> when {
                    missing.size <= 3 -> "4–8 weeks"
                    missing.size <= 6 -> "2–4 months"
                    else -> "4–7 months"
                }
            }

            CareerDiscoveryMatch(
                roleTitle = candidate.title,
                alignmentScore = alignment,
                missingSkills = orderSkillsByPrerequisites(missing).take(6),
                matchedSkills = matched,
                transitionDifficulty = difficulty,
                prerequisites = orderSkillsByPrerequisites(req).take(3),
                estimatedPrepRange = prepRange,
                marketOpportunity = candidate.opportunity
                    ?: "Steady technical hiring for candidates with verified production projects",
                portfolioExpectations = "1–2 deployed projects showcasing ${req.take(3).joinToString(", ")}"
            )
        }

        return scored.sortedByDescending { it.alignmentScore }.take(5)
    }

    fun extractSkillsFromFreeText(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        val lower = text.lowercase()
        val knownVocab = (PresetRoles.ROLES.flatMap { it.skills } +
            HighVacancyRoles.ROLES.flatMap { it.requiredSkills } +
            listOf(
                "Python", "Java", "Kotlin", "Go", "Rust", "C++", "C#", "TypeScript", "JavaScript", "SQL",
                "PostgreSQL", "MySQL", "MongoDB", "Redis", "Docker", "Kubernetes", "Terraform",
                "AWS", "Azure", "Google Cloud", "GCP", "PyTorch", "TensorFlow", "Scikit-Learn",
                "Pandas", "FastAPI", "Spring Boot", "Node.js", "React", "Next.js", "Jetpack Compose",
                "Coroutines", "Git", "CI/CD", "GitHub Actions", "Linux", "Bash", "REST APIs",
                "GraphQL", "Kafka", "Spark", "Airflow", "Snowflake", "System Design",
                "Cloud Security", "Application Security", "Microservices", "Prometheus", "Grafana",
                "LLM Evaluation & Observability", "Machine Learning", "Deep Learning"
            )).distinct()

        val found = knownVocab.filter { token ->
            val tLower = token.lowercase()
            val escaped = Regex.escape(tLower)
            val pattern = if (tLower == "r" || tLower == "c") {
                Regex("(?<![a-z0-9+#./&-])($escaped)(?![a-z0-9+#./&-])")
            } else {
                Regex("(?<![a-z0-9+#.])($escaped)(?![a-z0-9+#])")
            }
            pattern.containsMatchIn(lower)
        }.toMutableList()

        // Detect common shorthand aliases in free text and normalize to canonical skill names
        val aliasDetectors = listOf(
            Regex("(?<![a-z0-9])k8s(?![a-z0-9])") to "Kubernetes",
            Regex("(?<![a-z0-9])golang(?![a-z0-9])") to "Go",
            Regex("(?<![a-z0-9])postgres(?![a-z0-9])") to "PostgreSQL",
            Regex("(?<![a-z0-9])tf(?![a-z0-9])") to "Terraform",
            Regex("(?<![a-z0-9])gcp(?![a-z0-9])") to "Google Cloud"
        )
        aliasDetectors.forEach { (regex, canonical) ->
            if (regex.containsMatchIn(lower) && !SkillMatcher.matchesAny(canonical, found)) {
                found.add(canonical)
            }
        }

        return found.distinctBy { SkillMatcher.normalize(it) }
    }

    fun analyzeJobDescriptionLocally(
        jobTitleInput: String,
        companyInput: String,
        jobDescriptionText: String,
        ownedSkills: List<String>
    ): JobAnalysisReport {
        val extracted = extractSkillsFromFreeText(jobDescriptionText).ifEmpty {
            listOf("Python", "SQL", "Git", "Docker", "Cloud Computing")
        }
        val cleanOwned = ownedSkills.map { it.trim() }.filter { it.isNotEmpty() }

        val preferredHeaderPattern = Regex("\\b(preferred|nice to have|nice-to-have|bonus|plus|desired|good to have|optional|advantageous)\\b", RegexOption.IGNORE_CASE)
        val requiredHeaderPattern = Regex("\\b(required|requirements|must have|must-have|qualifications|minimum qualifications|core skills|what you bring)\\b", RegexOption.IGNORE_CASE)

        val requiredClauses = mutableListOf<String>()
        val preferredClauses = mutableListOf<String>()
        var inPreferredSection = false

        jobDescriptionText.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            // Handle inline "Required: ... Preferred: ..." on the same line
            val prefMatch = preferredHeaderPattern.find(line)
            val reqMatch = requiredHeaderPattern.find(line)

            when {
                reqMatch != null && prefMatch != null && prefMatch.range.first > reqMatch.range.first -> {
                    requiredClauses.add(line.substring(0, prefMatch.range.first))
                    preferredClauses.add(line.substring(prefMatch.range.first))
                    inPreferredSection = true
                }
                prefMatch != null && (line.contains(":") || line.length <= 60) -> {
                    inPreferredSection = true
                    preferredClauses.add(line)
                }
                reqMatch != null && (line.contains(":") || line.length <= 60) -> {
                    inPreferredSection = false
                    requiredClauses.add(line)
                }
                inPreferredSection -> preferredClauses.add(line)
                else -> requiredClauses.add(line)
            }
        }

        val reqText = requiredClauses.joinToString("\n")
        val prefText = preferredClauses.joinToString("\n")
        val skillsInRequired = extractSkillsFromFreeText(reqText)
        val skillsInPreferred = extractSkillsFromFreeText(prefText)

        val preferred = mutableListOf<String>()
        val required = mutableListOf<String>()
        extracted.forEach { skill ->
            val inReq = SkillMatcher.matchesAny(skill, skillsInRequired)
            val inPref = SkillMatcher.matchesAny(skill, skillsInPreferred)
            if (inPref && !inReq) {
                preferred.add(skill)
            } else {
                required.add(skill)
            }
        }

        val finalRequired = if (required.isEmpty()) extracted else required
        val matched = finalRequired.filter { SkillMatcher.matchesAny(it, cleanOwned) }
        val missing = finalRequired.filter { !matched.contains(it) }
        val alignment = if (finalRequired.isNotEmpty()) {
            (matched.size.toDouble() / finalRequired.size.toDouble()) * 100.0
        } else 0.0

        val expMatch = Regex("(?:at\\s+least\\s+|minimum\\s+)?(\\d+\\+?\\s*(?:-|–|to)?\\s*\\d*\\s*(?:years?|yrs?))", RegexOption.IGNORE_CASE)
            .find(jobDescriptionText)?.value?.trim() ?: "Experience level not explicitly quantified"

        val orderedMissing = orderSkillsByPrerequisites(missing)
        val prepPlan = mutableListOf<String>()
        orderedMissing.take(4).forEach { m ->
            prepPlan.add("Learn $m fundamentals and build a small hands-on exercise.")
        }
        if (orderedMissing.isNotEmpty()) {
            prepPlan.add("Build one project combining ${(matched.take(1) + orderedMissing.take(2)).distinct().joinToString(" + ")}.")
        }
        prepPlan.add("Practice architecture & behavioral interview questions tailored to ${jobTitleInput.ifBlank { "this role" }}.")

        val resolvedTitle = jobTitleInput.trim().ifBlank {
            jobDescriptionText.lineSequence().firstOrNull { it.trim().length in 4..70 }?.trim() ?: "Target Technical Role"
        }

        return JobAnalysisReport(
            jobTitle = resolvedTitle,
            companyName = companyInput.trim(),
            alignmentScore = Math.round(alignment * 10.0) / 10.0,
            matchedSkills = matched,
            missingSkills = orderedMissing,
            preferredSkills = preferred,
            experienceExpectation = expMatch,
            prepPlan = prepPlan,
            analysisKind = "job_description",
            summary = "Matched ${matched.size} of ${finalRequired.size} extracted required skills (${Math.round(alignment)}% alignment)."
        )
    }

    fun getSkillPriorityDetails(missingSkills: List<String>, targetCareer: String): List<SkillGapDetail> {
        val ordered = orderSkillsByPrerequisites(missingSkills)
        return ordered.mapIndexed { index, skill ->
            val priority = when {
                index < (ordered.size / 3 + 1) -> "High"
                index < (2 * ordered.size / 3 + 1) -> "Medium"
                else -> "Low"
            }
            val difficulty = when {
                skill.contains("Kubernetes", true) || skill.contains("System Design", true) ||
                    skill.contains("Deep Learning", true) || skill.contains("Terraform", true) -> "Intermediate–Advanced"
                skill.contains("SQL", true) || skill.contains("Git", true) || skill.contains("Docker", true) -> "Beginner–Intermediate"
                else -> "Intermediate"
            }
            val prereqs = when {
                skill.contains("Kubernetes", true) -> listOf("Docker", "Linux Networking")
                skill.contains("PyTorch", true) || skill.contains("Machine Learning", true) -> listOf("Python", "Linear Algebra / Stats")
                skill.contains("Terraform", true) -> listOf("Cloud Fundamentals", "IAM")
                skill.contains("System Design", true) -> listOf("SQL", "REST APIs")
                skill.contains("Compose", true) || skill.contains("Coroutines", true) -> listOf("Kotlin", "OOP & State")
                else -> listOf("Core Programming Fluency")
            }
            SkillGapDetail(
                skill = skill,
                priority = priority,
                whyItMatters = "Core competency expected in modern $targetCareer workflows and technical evaluations.",
                prerequisites = prereqs,
                difficulty = difficulty
            )
        }
    }

    fun compareCareers(
        roleTitleA: String,
        roleTitleB: String,
        ownedSkills: List<String>,
        experienceLevel: String,
        goals: String
    ): CareerComparisonReport {
        val cleanOwned = ownedSkills.map { it.trim() }.filter { it.isNotEmpty() }
        val goalsLower = goals.lowercase()

        fun summarizeRole(title: String): CareerComparisonRoleSummary {
            val req = getRequiredSkillsForCareer(title)
            val matched = req.filter { SkillMatcher.matchesAny(it, cleanOwned) }
            val missing = orderSkillsByPrerequisites(req.filter { !matched.contains(it) })
            val ratio = if (req.isNotEmpty()) matched.size.toDouble() / req.size else 0.0
            val goalBoost = if (title.split(" ").any { w -> w.length > 3 && goalsLower.contains(w.lowercase()) }) 8 else 0
            val alignment = ((ratio * 85.0) + goalBoost + 10).roundToInt().coerceIn(15, 97)
            val difficulty = when {
                missing.size <= 3 -> "Low Friction"
                missing.size <= 5 -> "Moderate Transition"
                else -> "Deep Upskill Track"
            }
            val prepRange = when {
                missing.size <= 3 -> "4–8 weeks"
                missing.size <= 5 -> "2–4 months"
                else -> "4–7 months"
            }
            val oasisRole = HighVacancyRoles.findByTitle(title)
                ?: HighVacancyRoles.ROLES.firstOrNull {
                    it.title.contains(title.substringBefore(" "), ignoreCase = true)
                }
            val marketSignal = oasisRole?.vacancySignal
                ?: "Consistent engineering demand when paired with verified production projects."

            return CareerComparisonRoleSummary(
                roleTitle = title,
                alignmentScore = alignment,
                matchedSkills = matched,
                missingSkills = missing,
                transitionDifficulty = difficulty,
                estimatedPrepRange = prepRange,
                marketOpportunity = marketSignal,
                portfolioExpectations = "1–2 deployed projects demonstrating ${req.take(3).joinToString(", ")}"
            )
        }

        val summaryA = summarizeRole(roleTitleA.ifBlank { "Machine Learning Engineer" })
        val summaryB = summarizeRole(roleTitleB.ifBlank { "AI Infrastructure & MLOps Engineer" })
        val reqA = getRequiredSkillsForCareer(summaryA.roleTitle)
        val reqB = getRequiredSkillsForCareer(summaryB.roleTitle)
        val shared = reqA.filter { a -> SkillMatcher.matchesAny(a, reqB) }

        val recommendation = when {
            summaryA.alignmentScore >= summaryB.alignmentScore + 8 ->
                "${summaryA.roleTitle} aligns ${summaryA.alignmentScore - summaryB.alignmentScore}% closer to your current $experienceLevel stack with fewer gaps (${summaryA.missingSkills.size} vs ${summaryB.missingSkills.size})."
            summaryB.alignmentScore >= summaryA.alignmentScore + 8 ->
                "${summaryB.roleTitle} is ${summaryB.alignmentScore - summaryA.alignmentScore}% closer to your current profile and offers a faster initial transition."
            else ->
                "Both tracks share ${shared.size} core skills (${shared.take(3).joinToString(", ").ifBlank { "foundational engineering" }}). Closing shared gaps keeps both paths open."
        }

        return CareerComparisonReport(
            roleA = summaryA,
            roleB = summaryB,
            recommendationSummary = recommendation,
            sharedFoundationSkills = shared,
            usedAi = false
        )
    }

    fun evaluateApplicationReadiness(
        targetCareer: String,
        experienceLevel: String,
        ownedSkills: List<String>,
        verifiedSkills: Set<String>,
        completedProjects: List<PortfolioProject>,
        activeJobAnalysis: JobAnalysisReport?,
        roadmapNodes: List<PersistentRoadmapNode>,
        readiness: CareerReadinessReport
    ): ApplicationReadinessCheck {
        val required = activeJobAnalysis?.let { it.matchedSkills + it.missingSkills }?.takeIf { it.isNotEmpty() }
            ?: getRequiredSkillsForCareer(targetCareer)
        val cleanOwned = ownedSkills.map { it.trim() }.filter { it.isNotEmpty() }
        val matched = required.filter { SkillMatcher.matchesAny(it, cleanOwned) }
        val missing = required.filter { !matched.contains(it) }
        val completedSteps = roadmapNodes.count { it.isCompleted }

        val skillCoverageRatio = if (required.isNotEmpty()) matched.size.toDouble() / required.size else 0.0
        val readyToApply = (readiness.overallScore >= 68 && completedProjects.isNotEmpty() && skillCoverageRatio >= 0.55) ||
            (activeJobAnalysis != null && activeJobAnalysis.alignmentScore >= 72.0 && completedProjects.isNotEmpty())

        val verdict = if (readyToApply) {
            ApplicationReadinessVerdict.READY_TO_APPLY
        } else {
            ApplicationReadinessVerdict.PREPARATION_RECOMMENDED
        }

        val strongestDim = readiness.dimensions.maxByOrNull { it.score }
        val weakestDim = readiness.dimensions.minByOrNull { it.score }

        val strongestArea = if (strongestDim != null) {
            "${strongestDim.label} (${strongestDim.score}% — ${strongestDim.detail})"
        } else {
            "Core technical stack (${matched.size} matching skills)"
        }

        val biggestGap = when {
            completedProjects.isEmpty() -> "No deployed Portfolio Proof Project logged yet (Portfolio score: ${readiness.portfolioPct}%)."
            missing.isNotEmpty() -> "Missing core requirement: ${missing.take(2).joinToString(", ")}."
            weakestDim != null -> "${weakestDim.label} (${weakestDim.score}%)"
            else -> "Interview rehearsal and metric quantification on resume bullets."
        }

        val nextAction = when {
            completedProjects.isEmpty() -> "Build and log 1 end-to-end project in Roadmap → Portfolio Proof before submitting applications."
            missing.isNotEmpty() -> "Close primary gap (${missing.first()}) and verify a core skill in Profile before broad outreach."
            else -> "Tailor 2–3 quantified resume bullets and run a Mock Technical Interview in Ask Horizon."
        }

        val targetLabel = activeJobAnalysis?.let {
            if (it.companyName.isNotBlank()) "${it.jobTitle} @ ${it.companyName}" else it.jobTitle
        } ?: targetCareer

        val summary = if (readyToApply) {
            "Your internal profile alignment (${matched.size}/${required.size} required skills, ${completedProjects.size} project(s), $completedSteps roadmap steps) supports starting selective applications while continuing interview practice. This is a preparation indicator, not a hiring guarantee."
        } else {
            "Strengthen 1–2 targeted proof points before mass applying so your resume and interviews demonstrate concrete $targetCareer readiness. This is a preparation indicator, not a hiring guarantee."
        }

        return ApplicationReadinessCheck(
            targetLabel = targetLabel,
            verdict = verdict,
            readinessScore = readiness.overallScore,
            matchingSkillsCount = matched.size,
            totalRequiredSkillsCount = required.size,
            verifiedSkillsCount = verifiedSkills.size,
            completedProjectsCount = completedProjects.size,
            strongestArea = strongestArea,
            biggestGap = biggestGap,
            nextRecommendedAction = nextAction,
            summary = summary,
            usedAi = false
        )
    }

    fun simulateCareerGoalImpact(
        targetCareer: String,
        experienceLevel: String,
        currentSkills: List<String>,
        verifiedSkills: Set<String>,
        simulatedNewSkills: List<String>,
        neededSkills: List<String>,
        goals: String,
        completedCourses: List<String>,
        completedProjects: List<PortfolioProject>,
        completedStepKeys: Set<String>
    ): GoalSimulationResult {
        val cleanedSim = simulatedNewSkills.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
        val baseRoadmap = buildPersistentRoadmap(
            targetCareer = targetCareer,
            ownedSkills = currentSkills,
            neededSkills = neededSkills,
            experienceLevel = experienceLevel,
            completedStepKeys = completedStepKeys,
            completedProjects = completedProjects
        )
        val currentReadiness = evaluateReadiness(
            targetCareer = targetCareer,
            experienceLevel = experienceLevel,
            ownedSkills = currentSkills,
            neededSkills = neededSkills,
            goals = goals,
            completedCourses = completedCourses,
            completedProjects = completedProjects,
            completedStepCount = baseRoadmap.count { it.isCompleted },
            totalRoadmapSteps = baseRoadmap.size.coerceAtLeast(1),
            verifiedSkills = verifiedSkills
        )

        val mergedSkills = (currentSkills + cleanedSim).distinctBy { it.lowercase() }
        val projectedNeeded = neededSkills.filter { need ->
            cleanedSim.none { sim -> sim.equals(need, ignoreCase = true) }
        }
        val projectedRoadmap = buildPersistentRoadmap(
            targetCareer = targetCareer,
            ownedSkills = mergedSkills,
            neededSkills = projectedNeeded,
            experienceLevel = experienceLevel,
            completedStepKeys = completedStepKeys,
            completedProjects = completedProjects
        )
        val projectedReadiness = evaluateReadiness(
            targetCareer = targetCareer,
            experienceLevel = experienceLevel,
            ownedSkills = mergedSkills,
            neededSkills = projectedNeeded,
            goals = goals,
            completedCourses = completedCourses,
            completedProjects = completedProjects,
            completedStepCount = projectedRoadmap.count { it.isCompleted },
            totalRoadmapSteps = projectedRoadmap.size.coerceAtLeast(1),
            verifiedSkills = verifiedSkills
        )

        val newlyCompletedSteps = projectedRoadmap
            .filter { p -> p.isCompleted && baseRoadmap.none { b -> b.id == p.id && b.isCompleted } }
            .map { it.title }

        val recommendedProject = PortfolioProjectCatalog.getPrimaryRecommendation(
            targetCareer = targetCareer,
            ownedSkills = mergedSkills,
            completedProjectTitles = completedProjects.map { it.title.lowercase() }.toSet()
        )
        val projectedNext = pickNextBestStep(
            targetCareer = targetCareer,
            roadmapNodes = projectedRoadmap,
            readiness = projectedReadiness,
            recommendedProject = recommendedProject,
            completedProjectsCount = completedProjects.size
        )

        fun countOasisMatches(skills: List<String>): Int {
            val clean = skills.map { it.trim() }.filter { it.isNotEmpty() }
            return HighVacancyRoles.ROLES.count { role ->
                val hits = role.requiredSkills.count { req -> SkillMatcher.matchesAny(req, clean) }
                (hits.toDouble() / role.requiredSkills.size.coerceAtLeast(1)) >= 0.45
            }
        }

        return GoalSimulationResult(
            targetCareer = targetCareer,
            simulatedSkills = cleanedSim,
            currentReadinessScore = currentReadiness.overallScore,
            projectedReadinessScore = projectedReadiness.overallScore,
            readinessDelta = (projectedReadiness.overallScore - currentReadiness.overallScore).coerceAtLeast(0),
            currentTechnicalSkillsPct = currentReadiness.technicalSkillsPct,
            projectedTechnicalSkillsPct = projectedReadiness.technicalSkillsPct,
            unlockedNextMilestone = projectedNext.title,
            unlockedRoadmapSteps = newlyCompletedSteps,
            matchingOasisRolesCountBefore = countOasisMatches(currentSkills),
            matchingOasisRolesCountAfter = countOasisMatches(mergedSkills)
        )
    }

    fun buildWeeklyHorizonUpdate(
        currentReadinessScore: Int,
        currentSkillsCount: Int,
        completedStepsCount: Int,
        completedProjectsCount: Int,
        nextBestStep: NextBestStep,
        history: List<ProgressSnapshot>
    ): WeeklyHorizonUpdate {
        val nowMs = System.currentTimeMillis()
        val weekAgoMs = nowMs - 7L * 24L * 60L * 60L * 1000L
        // Find the oldest snapshot from the last 7 days, or the immediately previous snapshot before the latest
        val baseline = history
            .filter { it.recordedAtMillis in 1..nowMs }
            .sortedBy { it.recordedAtMillis }
            .let { sorted ->
                sorted.firstOrNull { it.recordedAtMillis >= weekAgoMs }
                    ?: sorted.dropLast(1).lastOrNull()
                    ?: sorted.firstOrNull()
            }

        val readinessDelta = if (baseline != null) currentReadinessScore - baseline.readinessScore else 0
        val skillsDelta = if (baseline != null) (currentSkillsCount - baseline.skillsCount).coerceAtLeast(0) else 0
        val stepsDelta = if (baseline != null) (completedStepsCount - baseline.completedStepsCount).coerceAtLeast(0) else 0
        val projectsDelta = if (baseline != null) (completedProjectsCount - baseline.completedProjectsCount).coerceAtLeast(0) else 0

        val highlight = when {
            history.isEmpty() -> "Progress timeline initialized. Complete a step, quiz, or project to record real readiness velocity."
            projectsDelta > 0 -> "Logged $projectsDelta new portfolio project(s) with applied technical proof."
            stepsDelta > 0 -> "Completed $stepsDelta roadmap milestone(s) toward your destination."
            skillsDelta > 0 -> "Expanded your technical stack by $skillsDelta skill(s)."
            readinessDelta > 0 -> "Career Readiness moved up +$readinessDelta pts since your prior check-in."
            else -> "Steady baseline maintained (${history.size} recorded milestone snapshot${if (history.size == 1) "" else "s"})."
        }

        return WeeklyHorizonUpdate(
            periodLabel = if (history.isEmpty()) "ACTIVE SNAPSHOT" else "LAST 7 DAYS",
            readinessScore = currentReadinessScore,
            readinessDelta = readinessDelta,
            skillsDelta = skillsDelta,
            completedStepsDelta = stepsDelta,
            projectsDelta = projectsDelta,
            milestoneHighlight = highlight,
            nextPriority = nextBestStep.title
        )
    }
}

