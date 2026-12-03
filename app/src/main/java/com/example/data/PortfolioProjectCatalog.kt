package com.example.data

object PortfolioProjectCatalog {

    val PROJECTS: List<PortfolioProjectSpec> = listOf(
        PortfolioProjectSpec(
            id = "proj_ml_pipeline_eval",
            title = "Production ML Inference & Drift Monitor Service",
            difficulty = "Intermediate",
            summary = "Train a tabular/NLP model in PyTorch or Scikit-Learn, containerize a FastAPI scoring endpoint, and expose latency and prediction-drift telemetry.",
            whyThisProject = "Proves you can bridge notebook modeling with containerized production serving and observability.",
            skillsDemonstrated = listOf("Python", "PyTorch", "Machine Learning", "Docker", "Model Deployment"),
            technologies = listOf("Python", "PyTorch", "FastAPI", "Docker", "Prometheus"),
            objectives = listOf(
                "Train and version a baseline + tuned classifier with reproducible seeds.",
                "Serve low-latency predictions via FastAPI with Pydantic input validation.",
                "Package with Docker and log p95 latency and input distribution drift."
            ),
            deliverables = listOf(
                "GitHub repository with Dockerfile & reproducible training script",
                "Automated pytest API & schema validation suite",
                "Architecture README with latency benchmark table"
            ),
            targetCareers = listOf("Machine Learning Engineer", "AI Research Scientist", "Data Scientist", "AI Inference & MLOps Engineer"),
            readinessBoostPoints = 18
        ),
        PortfolioProjectSpec(
            id = "proj_ecommerce_sales_intel",
            title = "E-Commerce Sales Intelligence & Cohort Warehouse",
            difficulty = "Intermediate",
            summary = "Build an automated ETL pipeline ingesting raw transactional logs into SQL star schemas, generating retention cohorts and executive KPIs.",
            whyThisProject = "Demonstrates real SQL modeling, ETL reliability, and business-facing analytical visualization.",
            skillsDemonstrated = listOf("Python", "SQL", "ETL", "Data Visualization", "Data Warehousing"),
            technologies = listOf("Python", "PostgreSQL", "dbt / SQL CTEs", "Pandas", "Streamlit"),
            objectives = listOf(
                "Design normalized staging and dimensional warehouse tables in SQL.",
                "Implement idempotent Python ETL ingestion with data-quality assertions.",
                "Publish cohort retention, funnel drop-off, and revenue anomaly charts."
            ),
            deliverables = listOf(
                "SQL schema & window-function KPI query pack",
                "Automated data quality test checks",
                "Interactive dashboard screenshots & insight writeup"
            ),
            targetCareers = listOf("Data Engineer", "Data Analyst", "Data Scientist"),
            readinessBoostPoints = 16
        ),
        PortfolioProjectSpec(
            id = "proj_rag_eval_assistant",
            title = "Evaluated Domain RAG Copilot with Guardrails",
            difficulty = "Intermediate",
            summary = "Build a retrieval-augmented QA engine with hybrid vector+BM25 search, citation grounding, and automated hallucination evaluation.",
            whyThisProject = "Directly targets high-demand 2026 AI engineering skills: retrieval quality and measurable evals.",
            skillsDemonstrated = listOf("Python", "LLM Evaluation & Observability", "Prompt Injection Defense", "REST APIs", "Docker"),
            technologies = listOf("Python", "Vector DB", "FastAPI", "JSON Schema Evals", "Docker"),
            objectives = listOf(
                "Implement document chunking, metadata filtering, and source citations.",
                "Create a 30-question golden evaluation benchmark measuring groundedness.",
                "Add prompt-injection filtering and fallback refusal behavior."
            ),
            deliverables = listOf(
                "Evaluation harness report comparing baseline vs hybrid retrieval",
                "Citation-backed API endpoint & test suite",
                "Threat-model note documenting guardrail behavior"
            ),
            targetCareers = listOf("Agentic AI & RAG Systems Architect", "Machine Learning Engineer", "AI Security & Red-Teaming Engineer"),
            readinessBoostPoints = 18
        ),
        PortfolioProjectSpec(
            id = "proj_cloud_k8s_microservice",
            title = "Zero-Downtime Containerized API on Kubernetes",
            difficulty = "Intermediate",
            summary = "Deploy a stateless REST API with PostgreSQL, Redis caching, Terraform infrastructure-as-code, and CI/CD rolling updates.",
            whyThisProject = "Demonstrates production infrastructure competence beyond local localhost development.",
            skillsDemonstrated = listOf("Docker", "Kubernetes", "Terraform", "AWS", "CI/CD", "REST APIs", "System Design"),
            technologies = listOf("Go or Node.js", "Docker", "Kubernetes", "Terraform", "GitHub Actions"),
            objectives = listOf(
                "Write multi-stage minimal Dockerfiles with non-root container security.",
                "Configure Kubernetes Deployments, readiness probes, HPA autoscaling, and Ingress.",
                "Automate lint, unit tests, and container scans on every pull request."
            ),
            deliverables = listOf(
                "Terraform & Kubernetes manifest repository",
                "Load-test benchmark report (k6 / wrk) showing autoscaling",
                "Runbook documenting rollback and incident triage"
            ),
            targetCareers = listOf("Backend Developer", "DevOps Engineer", "Site Reliability Engineer (SRE)", "Cloud Architect", "Kubernetes Platform & SRE Engineer"),
            readinessBoostPoints = 18
        ),
        PortfolioProjectSpec(
            id = "proj_sec_threat_scanner",
            title = "Cloud IAM & Container Vulnerability Posture Auditor",
            difficulty = "Intermediate",
            summary = "Create an automated scanner that inspects cloud IAM policies, Dockerfiles, and API endpoints against OWASP & CIS benchmarks.",
            whyThisProject = "Shows practical offensive/defensive security thinking plus automation engineering.",
            skillsDemonstrated = listOf("Cloud Security", "Application Security", "Network Security", "Python", "Linux"),
            technologies = listOf("Python", "IAM Policy Parser", "OWASP Checks", "GitHub Actions"),
            objectives = listOf(
                "Detect overly permissive wildcard IAM roles and exposed secrets.",
                "Output SARIF / JSON security findings with remediation severity ratings.",
                "Integrate directly as a CI gate blocking critical misconfigurations."
            ),
            deliverables = listOf(
                "CLI auditor & sample vulnerable vs remediated IaC fixtures",
                "OWASP remediation guide",
                "CI pipeline demo failing on critical policy violations"
            ),
            targetCareers = listOf("Cybersecurity Analyst", "Security Engineer", "Penetration Tester", "Cloud Security Defense Analyst", "Application Security & DevSecOps Engineer"),
            readinessBoostPoints = 18
        ),
        PortfolioProjectSpec(
            id = "proj_android_offline_sync",
            title = "Offline-First Jetpack Compose Sync Application",
            difficulty = "Intermediate",
            summary = "Architect an Android Jetpack Compose app using MVVM, Coroutines/Flow, Room/Firestore sync, and automated Robolectric tests.",
            whyThisProject = "Demonstrates modern Android architecture, state management, and production testing discipline.",
            skillsDemonstrated = listOf("Kotlin", "Jetpack Compose", "Coroutines", "Firebase", "Git"),
            technologies = listOf("Kotlin", "Jetpack Compose", "StateFlow", "Firebase / Room", "Robolectric"),
            objectives = listOf(
                "Implement unidirectional data flow with ViewModel + StateFlow.",
                "Handle offline, loading, error, and retry states gracefully.",
                "Write unit and UI state tests covering core user journeys."
            ),
            deliverables = listOf(
                "Clean multi-package Android repository",
                "Unit test suite passing in CI",
                "Architecture diagram & demo walkthrough"
            ),
            targetCareers = listOf("Mobile Developer (Android)", "Full Stack Developer"),
            readinessBoostPoints = 16
        ),
        PortfolioProjectSpec(
            id = "proj_fullstack_saas_portal",
            title = "Multi-Tenant SaaS Analytics Portal",
            difficulty = "Intermediate",
            summary = "Build a full-stack TypeScript/React + Node/SQL web app with role-based auth, interactive charts, and automated API tests.",
            whyThisProject = "Proves end-to-end product execution from accessible UI to database transactions.",
            skillsDemonstrated = listOf("TypeScript", "React", "Node.js", "SQL", "REST APIs", "Git"),
            technologies = listOf("TypeScript", "React", "Node.js", "PostgreSQL", "Docker"),
            objectives = listOf(
                "Implement responsive UI components with clean loading and error boundaries.",
                "Build parameterized SQL queries and authenticated REST endpoints.",
                "Containerize frontend + backend with Docker Compose."
            ),
            deliverables = listOf(
                "Live deployed demo or Docker Compose setup",
                "Integration tests covering auth and CRUD endpoints",
                "Schema & API contract documentation"
            ),
            targetCareers = listOf("Frontend Developer", "Full Stack Developer", "Backend Developer"),
            readinessBoostPoints = 16
        ),
        PortfolioProjectSpec(
            id = "proj_embedded_rust_telemetry",
            title = "Deterministic Embedded Telemetry & Edge Buffer",
            difficulty = "Advanced",
            summary = "Implement a memory-safe Rust or C++ sensor ingestion daemon with ring-buffer batching, CRC checks, and latency profiling.",
            whyThisProject = "Highlights systems reliability, low-level resource control, and real-time correctness.",
            skillsDemonstrated = listOf("C++", "Linux", "RTOS", "Embedded Rust", "Git"),
            technologies = listOf("Rust / C++", "Linux", "MQTT / Binary Protocol", "Unit Test Harness"),
            objectives = listOf(
                "Eliminate heap allocations in the hot telemetry sampling path.",
                "Verify packet framing and checksum integrity under simulated packet loss.",
                "Benchmark jitter and memory footprint."
            ),
            deliverables = listOf(
                "Systems repository with deterministic test harness",
                "Memory & latency benchmark charts",
                "Protocol specification doc"
            ),
            targetCareers = listOf("Embedded Systems Engineer", "Hardware Engineer", "Embedded Rust Firmware Engineer", "Silicon ASIC / UVM Verification Engineer"),
            readinessBoostPoints = 18
        )
    )

    fun recommendForProfile(
        targetCareer: String,
        ownedSkills: List<String>,
        completedProjectTitles: Set<String> = emptySet()
    ): List<PortfolioProjectSpec> {
        val normOwned = ownedSkills.map { it.trim().lowercase() }.toSet()
        val normTarget = targetCareer.trim().lowercase()

        return PROJECTS
            .filter { !completedProjectTitles.contains(it.title.lowercase()) }
            .sortedByDescending { spec ->
                val careerMatch = if (spec.targetCareers.any {
                        it.equals(targetCareer, ignoreCase = true) ||
                            normTarget.contains(it.lowercase().substringBefore(" ")) ||
                            it.lowercase().contains(normTarget.substringBefore(" "))
                    }) 50 else 0
                val skillOverlap = spec.skillsDemonstrated.count { s ->
                    normOwned.any { owned -> owned == s.lowercase() || owned.contains(s.lowercase()) || s.lowercase().contains(owned) }
                } * 12
                careerMatch + skillOverlap
            }
            .take(4)
    }

    fun getPrimaryRecommendation(
        targetCareer: String,
        ownedSkills: List<String>,
        completedProjectTitles: Set<String> = emptySet()
    ): PortfolioProjectSpec {
        return recommendForProfile(targetCareer, ownedSkills, completedProjectTitles).firstOrNull()
            ?: PROJECTS.first()
    }
}
