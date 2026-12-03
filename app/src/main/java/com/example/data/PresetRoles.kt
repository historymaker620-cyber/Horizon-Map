package com.example.data

data class RoleProfile(
    val name: String,
    val skills: List<String>
)

data class Course(
    val title: String,
    val platform: String,
    val rating: Double,
    val url: String,
    val resourceType: String = "Course"
)

object PresetRoles {
    val ROLES = listOf(
        RoleProfile("Backend Developer", listOf("Node.js", "SQL", "REST APIs", "Git", "MongoDB", "System Design", "Docker", "Python", "Java", "Go", "AWS", "Kubernetes", "Redis", "GraphQL", "PostgreSQL", "CI/CD")),
        RoleProfile("Frontend Developer", listOf("HTML", "CSS", "JavaScript", "React", "TypeScript", "Tailwind CSS", "Redux", "Webpack", "Vue.js", "Angular", "Next.js", "SASS", "Web Accessibility", "Testing", "Figma")),
        RoleProfile("Full Stack Developer", listOf("JavaScript", "TypeScript", "React", "Node.js", "SQL", "MongoDB", "Docker", "AWS", "Git", "CSS", "HTML", "REST APIs", "GraphQL", "CI/CD")),
        RoleProfile("Mobile Developer (Android)", listOf("Kotlin", "Java", "Android Studio", "Jetpack Compose", "Coroutines", "Room", "Retrofit", "Git", "Firebase", "Material Design")),
        RoleProfile("Mobile Developer (iOS)", listOf("Swift", "Objective-C", "Xcode", "SwiftUI", "CoreData", "Git", "Firebase", "Combine", "XCTest", "CocoaPods")),
        RoleProfile("Data Scientist", listOf("Python", "Statistics", "Machine Learning", "SQL", "Data Visualization", "R", "Deep Learning", "TensorFlow", "Pandas", "Scikit-Learn", "Jupyter", "Big Data")),
        RoleProfile("Machine Learning Engineer", listOf("Python", "TensorFlow", "PyTorch", "SQL", "Docker", "Kubernetes", "AWS SageMaker", "Spark", "C++", "Model Deployment", "Data Engineering")),
        RoleProfile("AI Research Scientist", listOf("Python", "Deep Learning", "Mathematics", "PyTorch", "Research", "NLP", "Computer Vision", "Statistics", "Linear Algebra", "Reinforcement Learning")),
        RoleProfile("Data Analyst", listOf("SQL", "Excel", "Tableau", "Power BI", "Python", "Statistics", "Data Cleaning", "Data Visualization", "Google Analytics", "A/B Testing")),
        RoleProfile("Data Engineer", listOf("Python", "SQL", "Spark", "Hadoop", "AWS", "ETL", "Kafka", "Airflow", "Snowflake", "Data Warehousing", "NoSQL")),
        RoleProfile("DevOps Engineer", listOf("Linux", "Bash", "Python", "Docker", "Kubernetes", "Terraform", "Ansible", "Jenkins", "AWS", "GitLab CI", "Prometheus", "Grafana")),
        RoleProfile("Site Reliability Engineer (SRE)", listOf("Linux", "Python", "Go", "Docker", "Kubernetes", "Terraform", "Monitoring", "Incident Management", "Cloud Architecture", "System Design")),
        RoleProfile("Cloud Architect", listOf("AWS", "Azure", "Google Cloud", "Kubernetes", "Terraform", "Networking", "Security", "System Architecture", "Linux", "Python")),
        RoleProfile("Cybersecurity Analyst", listOf("Network Security", "Cryptography", "Penetration Testing", "Linux", "SIEM", "Incident Response", "Vulnerability Assessment", "Python", "WireShark", "Firewalls")),
        RoleProfile("Security Engineer", listOf("Information Security", "Python", "Linux", "Cloud Security", "Cryptography", "Network Security", "Identity & Access Management", "Threat Modeling")),
        RoleProfile("Penetration Tester", listOf("Ethical Hacking", "Kali Linux", "Burp Suite", "Metasploit", "Python", "Networking", "Web Application Security", "Reverse Engineering")),
        RoleProfile("Game Developer", listOf("C#", "C++", "Unity", "Unreal Engine", "3D Math", "Physics", "Graphics Programming", "Shaders", "Git")),
        RoleProfile("QA Engineer", listOf("Manual Testing", "Automated Testing", "Selenium", "Cypress", "Java", "Python", "Jira", "Postman", "CI/CD", "SQL")),
        RoleProfile("Systems Administrator", listOf("Linux", "Windows Server", "Active Directory", "Bash", "PowerShell", "Networking", "Virtualization", "Cloud Computing", "Troubleshooting")),
        RoleProfile("Database Administrator", listOf("SQL", "Oracle", "PostgreSQL", "MySQL", "Database Design", "Performance Tuning", "Backup & Recovery", "Linux")),
        RoleProfile("Blockchain Developer", listOf("Solidity", "Rust", "Web3.js", "Ethereum", "Cryptography", "Smart Contracts", "Distributed Systems", "Go")),
        RoleProfile("Embedded Systems Engineer", listOf("C", "C++", "Microcontrollers", "RTOS", "Hardware Design", "PCB Design", "Python", "Internet of Things", "Linux")),
        RoleProfile("Hardware Engineer", listOf("PCB Design", "Digital Logic", "VHDL/Verilog", "Microprocessors", "Circuit Design", "Oscilloscopes", "Computer Architecture", "C"))
    )

    // "Student" is valid ONLY as a current role, never as a destination/target job role.
    val CURRENT_ROLES: List<RoleProfile> = listOf(
        RoleProfile("Student", listOf("Python", "Git", "SQL", "Linux", "Data Structures", "Algorithms", "HTML", "CSS", "JavaScript")),
        RoleProfile("Software Developer", listOf("Python", "Java", "Git", "SQL", "REST APIs", "Docker", "System Design", "Testing"))
    ) + ROLES

    fun findCurrentRoleProfile(roleName: String): RoleProfile? =
        CURRENT_ROLES.find { it.name.equals(roleName.trim(), ignoreCase = true) }

    fun allCareerDestinationTitles(): List<String> =
        (ROLES.map { it.name } + HighVacancyRoles.ROLES.map { it.title })
            .distinctBy { it.lowercase() }
            .filterNot { it.equals("Student", ignoreCase = true) }

    val COURSE_REGISTRY = mapOf(
        "Node.js" to listOf(
            Course("Node.js Official API Documentation", "nodejs.org", 4.9, "https://nodejs.org/docs/latest/api/", "Official Docs"),
            Course("Node.js, Express, MongoDB & More", "Udemy", 4.7, "https://www.udemy.com/course/nodejs-express-mongodb-and-more/", "Course"),
            Course("Introduction to Node.js & Back-End Develop", "Coursera", 4.6, "https://www.coursera.org/learn/nodejs-express/", "Course")
        ),
        "SQL" to listOf(
            Course("PostgreSQL Official Documentation & Tutorial", "postgresql.org", 4.9, "https://www.postgresql.org/docs/current/tutorial.html", "Official Docs"),
            Course("SQLBolt Interactive SQL Exercises", "SQLBolt Lab", 4.9, "https://sqlbolt.com/", "Hands-On Lab"),
            Course("The Complete SQL Bootcamp", "Udemy", 4.7, "https://www.udemy.com/course/the-complete-sql-bootcamp-for-beginners-and-intermediates/", "Course"),
            Course("SQL for Data Science", "Coursera", 4.6, "https://www.coursera.org/learn/sql-for-data-science", "Course")
        ),
        "REST APIs" to listOf(
            Course("FastAPI Official Tutorial & Docs", "fastapi.tiangolo.com", 4.9, "https://fastapi.tiangolo.com/tutorial/", "Official Docs"),
            Course("REST APIs with Flask and Python", "Udemy", 4.6, "https://www.udemy.com/course/rest-api-flask-and-python/", "Course"),
            Course("API Design on Google Cloud", "Coursera", 4.5, "https://www.coursera.org/learn/api-design-apigee", "Course")
        ),
        "Git" to listOf(
            Course("Learn Git Branching Interactive Sandbox", "learngitbranching.js.org", 4.9, "https://learngitbranching.js.org/", "Hands-On Lab"),
            Course("Pro Git Official Reference Book", "git-scm.com", 4.9, "https://git-scm.com/doc", "Official Docs"),
            Course("Git & GitHub Complete Practical Guide", "Udemy", 4.7, "https://www.udemy.com/course/git-and-github-complete-guide/", "Course")
        ),
        "MongoDB" to listOf(
            Course("MongoDB University Hands-On Labs", "learn.mongodb.com", 4.8, "https://learn.mongodb.com/", "Hands-On Lab"),
            Course("MongoDB - The Complete Developer's Guide 2026", "Udemy", 4.7, "https://www.udemy.com/course/mongodb-the-complete-developers-guide/", "Course")
        ),
        "System Design" to listOf(
            Course("Google Cloud Architecture Center", "cloud.google.com", 4.8, "https://cloud.google.com/architecture", "Official Docs"),
            Course("System Design Primer (GitHub)", "GitHub Architecture Repo", 4.9, "https://github.com/donnemartin/system-design-primer", "Hands-On Lab"),
            Course("Pragmatic System Design", "Udemy", 4.8, "https://www.udemy.com/course/system-design-microservices/", "Course")
        ),
        "Docker" to listOf(
            Course("Docker Official Get Started Guide", "docs.docker.com", 4.9, "https://docs.docker.com/get-started/", "Official Docs"),
            Course("Play with Docker Browser Sandbox", "labs.play-with-docker.com", 4.8, "https://labs.play-with-docker.com/", "Hands-On Lab"),
            Course("Docker and Kubernetes: The Complete Guide", "Udemy", 4.8, "https://www.udemy.com/course/docker-and-kubernetes-the-complete-guide/", "Course")
        ),
        "Kubernetes" to listOf(
            Course("Kubernetes Official Interactive Tutorials", "kubernetes.io", 4.9, "https://kubernetes.io/docs/tutorials/", "Official Docs"),
            Course("KillerCoda Kubernetes CKA Lab Scenarios", "killercoda.com", 4.9, "https://killercoda.com/", "Hands-On Lab"),
            Course("Docker and Kubernetes: The Complete Guide", "Udemy", 4.8, "https://www.udemy.com/course/docker-and-kubernetes-the-complete-guide/", "Course")
        ),
        "Kotlin" to listOf(
            Course("Kotlin & Jetpack Compose Official Docs", "developer.android.com", 4.9, "https://developer.android.com/develop/ui/compose/documentation", "Official Docs"),
            Course("Android Basics with Compose Codelabs", "Google Codelabs", 4.9, "https://developer.android.com/courses/android-basics-compose/course", "Hands-On Lab")
        ),
        "Python" to listOf(
            Course("Python Official Tutorial & Docs", "docs.python.org", 4.9, "https://docs.python.org/3/tutorial/", "Official Docs"),
            Course("Complete Python Bootcamp From Zero to Hero", "Udemy", 4.7, "https://www.udemy.com/course/complete-python-bootcamp/", "Course"),
            Course("Python for Everybody", "Coursera", 4.8, "https://www.coursera.org/specializations/python-3-programming", "Course")
        ),
        "Deep Learning" to listOf(
            Course("Practical Deep Learning for Coders", "fast.ai", 4.8, "https://course.fast.ai/", "Hands-On Lab"),
            Course("Deep Learning Specialization", "Coursera", 4.9, "https://www.coursera.org/specializations/deep-learning", "Course")
        ),
        "Mathematics" to listOf(
            Course("Mathematics for Machine Learning", "Coursera", 4.7, "https://www.coursera.org/specializations/mathematics-machine-learning"),
            Course("Data Science Math Skills", "Coursera", 4.5, "https://www.coursera.org/learn/datasciencemathskills")
        ),
        "PyTorch" to listOf(
            Course("PyTorch Official Tutorials & Quickstart", "pytorch.org", 4.9, "https://pytorch.org/tutorials/", "Official Docs"),
            Course("PyTorch for Deep Learning Bootcamp", "Udemy", 4.7, "https://www.udemy.com/course/pytorch-deep-learning/", "Course"),
            Course("Deep Learning with PyTorch", "Coursera", 4.6, "https://www.coursera.org/learn/deep-learning-pytorch", "Course")
        ),
        "NLP" to listOf(
            Course("Hugging Face LLM Course", "huggingface.co", 4.9, "https://huggingface.co/learn/llm-course", "Hands-On Lab"),
            Course("Natural Language Processing Specialization", "Coursera", 4.8, "https://www.coursera.org/specializations/natural-language-processing", "Course")
        ),
        "Computer Vision" to listOf(
            Course("Computer Vision Zone Complete Masterclass", "Udemy", 4.8, "https://www.udemy.com/course/computer-vision-zone/"),
            Course("Deep Learning for Computer Vision", "Coursera", 4.7, "https://www.coursera.org/learn/deep-learning-computer-vision")
        ),
        "Statistics" to listOf(
            Course("Statistics for Data Science Bootcamp", "Udemy", 4.6, "https://www.udemy.com/course/statistics-for-data-science-and-business-analysis/"),
            Course("Introduction to Statistics", "Coursera", 4.7, "https://www.coursera.org/learn/stanford-statistics")
        ),
        "Machine Learning" to listOf(
            Course("Scikit-Learn Official User Guide", "scikit-learn.org", 4.9, "https://scikit-learn.org/stable/user_guide.html", "Official Docs"),
            Course("Machine Learning Zoomcamp", "DataTalksClub", 4.9, "https://github.com/alexeygrigorev/mlbookcamp-code/", "Hands-On Lab"),
            Course("Machine Learning Specialization", "Coursera", 4.9, "https://www.coursera.org/specializations/machine-learning-introduction", "Course")
        ),
        "Data Visualization" to listOf(
            Course("Tableau 2026 A-Z: Hands-On Training", "Udemy", 4.6, "https://www.udemy.com/course/tableau10/"),
            Course("Data Visualization with Python", "Coursera", 4.5, "https://www.coursera.org/learn/python-for-data-visualization")
        ),
        "HTML" to listOf(
            Course("MDN Web Docs: HTML Guide", "developer.mozilla.org", 4.9, "https://developer.mozilla.org/en-US/docs/Learn/HTML", "Official Docs"),
            Course("HTML and CSS in Depth", "Coursera", 4.6, "https://www.coursera.org/learn/html-and-css-in-depth", "Course")
        ),
        "CSS" to listOf(
            Course("MDN Web Docs: CSS Layout & Flexbox", "developer.mozilla.org", 4.9, "https://developer.mozilla.org/en-US/docs/Learn/CSS", "Official Docs"),
            Course("CSS - The Complete Guide 2026", "Udemy", 4.8, "https://www.udemy.com/course/css-the-complete-guide-incl-flexbox-grid-sass/", "Course")
        ),
        "JavaScript" to listOf(
            Course("MDN JavaScript Reference & Guide", "developer.mozilla.org", 4.9, "https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide", "Official Docs"),
            Course("The Complete JavaScript Course 2026: From Zero to Expert", "Udemy", 4.7, "https://www.udemy.com/course/the-complete-javascript-course-for-beginners/", "Course")
        ),
        "React" to listOf(
            Course("React Official Learn & Reference Docs", "react.dev", 4.9, "https://react.dev/learn", "Official Docs"),
            Course("React 19 - The Complete Guide (incl. Next.js)", "Udemy", 4.7, "https://www.udemy.com/course/react-the-complete-guide-incl-redux/", "Course")
        ),
        "TypeScript" to listOf(
            Course("TypeScript Official Handbook", "typescriptlang.org", 4.9, "https://www.typescriptlang.org/docs/handbook/", "Official Docs"),
            Course("Understanding TypeScript - 2026 Edition", "Udemy", 4.7, "https://www.udemy.com/course/understanding-typescript/", "Course")
        ),
        "Network Security" to listOf(
            Course("CompTIA Security+ (SY0-701) Complete Course", "Udemy", 4.8, "https://www.udemy.com/course/security-plus-course/"),
            Course("Google Cybersecurity Professional Certificate", "Coursera", 4.8, "https://www.coursera.org/professional-certificates/google-cybersecurity")
        )
    )

    // Fallback courses for dynamic skills not mapped above
    val FALLBACK_COURSES = listOf(
        Course("Complete Skill Masterclass", "Udemy", 4.6, "https://www.udemy.com/"),
        Course("Advanced Professional Specialization", "Coursera", 4.7, "https://www.coursera.org/")
    )

    val CAREER_RECOMMENDATIONS = mapOf(
        "Student" to listOf("Backend Developer", "Frontend Developer", "Full Stack Developer", "Mobile Developer (Android)", "Data Analyst"),
        "Software Developer" to listOf("Full Stack Developer", "Backend Developer", "Machine Learning Engineer", "Cloud Architect"),
        "Backend Developer" to listOf("Full Stack Developer", "Cloud Architect", "DevOps Engineer", "Site Reliability Engineer (SRE)"),
        "Frontend Developer" to listOf("Full Stack Developer", "Mobile Developer (Android)", "QA Engineer"),
        "Full Stack Developer" to listOf("Cloud Architect", "DevOps Engineer", "Backend Developer", "Machine Learning Engineer"),
        "Mobile Developer (Android)" to listOf("Full Stack Developer", "Mobile Developer (iOS)", "Backend Developer"),
        "Mobile Developer (iOS)" to listOf("Full Stack Developer", "Mobile Developer (Android)", "Backend Developer"),
        "Data Scientist" to listOf("Machine Learning Engineer", "AI Research Scientist", "Data Engineer"),
        "Machine Learning Engineer" to listOf("AI Research Scientist", "Data Scientist", "Cloud Architect", "Data Engineer"),
        "AI Research Scientist" to listOf("Machine Learning Engineer", "Data Scientist"),
        "Data Analyst" to listOf("Data Scientist", "Data Engineer", "Database Administrator"),
        "Data Engineer" to listOf("Data Scientist", "Database Administrator", "Cloud Architect", "DevOps Engineer"),
        "DevOps Engineer" to listOf("Site Reliability Engineer (SRE)", "Cloud Architect", "Systems Administrator"),
        "Site Reliability Engineer (SRE)" to listOf("Cloud Architect", "DevOps Engineer", "Security Engineer"),
        "Cloud Architect" to listOf("Site Reliability Engineer (SRE)", "Security Engineer", "DevOps Engineer"),
        "Cybersecurity Analyst" to listOf("Security Engineer", "Penetration Tester", "Systems Administrator"),
        "Security Engineer" to listOf("Cloud Architect", "Penetration Tester", "Site Reliability Engineer (SRE)"),
        "Penetration Tester" to listOf("Security Engineer", "Cybersecurity Analyst"),
        "Game Developer" to listOf("Embedded Systems Engineer", "Mobile Developer (Android)", "Backend Developer"),
        "QA Engineer" to listOf("Backend Developer", "Frontend Developer", "Full Stack Developer", "DevOps Engineer"),
        "Systems Administrator" to listOf("DevOps Engineer", "Site Reliability Engineer (SRE)", "Database Administrator"),
        "Database Administrator" to listOf("Data Engineer", "Data Analyst", "Systems Administrator"),
        "Blockchain Developer" to listOf("Backend Developer", "Security Engineer", "Cloud Architect"),
        "Embedded Systems Engineer" to listOf("Hardware Engineer", "Systems Administrator"),
        "Hardware Engineer" to listOf("Embedded Systems Engineer", "Systems Administrator")
    )

    fun getRecommendations(currentRole: String): List<String> {
        val trimmed = currentRole.trim()
        val exactMatch = CAREER_RECOMMENDATIONS.keys.firstOrNull { it.equals(trimmed, ignoreCase = true) }
        if (exactMatch != null) {
            return CAREER_RECOMMENDATIONS[exactMatch] ?: emptyList()
        }
        
        // Keyword overlap match for custom inputs
        val words = trimmed.lowercase().split(Regex("\\s+")).filter { it.length > 3 }
        if (words.isNotEmpty()) {
            val bestMatch = CAREER_RECOMMENDATIONS.keys.maxByOrNull { key ->
                val keyWords = key.lowercase().split(Regex("\\s+"))
                words.count { it in keyWords }
            }
            if (bestMatch != null) {
                val keyWords = bestMatch.lowercase().split(Regex("\\s+"))
                val overlap = words.count { it in keyWords }
                if (overlap > 0) {
                    return CAREER_RECOMMENDATIONS[bestMatch] ?: emptyList()
                }
            }
        }
        return emptyList()
    }

    fun getCoursesForSkill(skill: String): List<Course> {
        val encodedSkill = try {
            java.net.URLEncoder.encode(skill, "UTF-8")
        } catch (e: Exception) {
            skill
        }
        
        val youtubeCourses = listOf(
            Course("$skill Full Tutorial (Free Course)", "YouTube", 4.9, "https://www.youtube.com/results?search_query=${encodedSkill}+full+course+tutorial"),
            Course("$skill Crash Course (Free)", "YouTube", 4.8, "https://www.youtube.com/results?search_query=${encodedSkill}+crash+course")
        )

        val matches = COURSE_REGISTRY.keys.filter { it.equals(skill, ignoreCase = true) }
        if (matches.isNotEmpty()) {
            val curated = COURSE_REGISTRY[matches.first()]
            if (curated != null && curated.isNotEmpty()) {
                return curated + youtubeCourses
            }
        }
        
        return youtubeCourses
    }
}
