package com.example.data

data class HighVacancyRole(
    val id: String,
    val title: String,
    val sector: String,
    val vacancySignal: String,
    val shortageDriver: String,
    val medianPay: String,
    val keyCredential: String,
    val requiredSkills: List<String>,
    val entryPathway: String,
    val sourceLabel: String,
    val roleDescription: String = "",
    val coreTechnologies: List<String> = emptyList(),
    val careerProgression: List<String> = emptyList(),
    val verifiedMarketInfo: String = ""
)

object HighVacancyRoles {
    val SECTORS = listOf(
        "All",
        "AI & Machine Learning",
        "Cybersecurity & Defense",
        "Cloud & Platform Engineering",
        "Data & Quantitative Systems",
        "Silicon & Systems Engineering"
    )

    val ROLES = listOf(
        HighVacancyRole(
            id = "ai_security_redteam",
            title = "AI Security & Red-Teaming Engineer",
            sector = "Cybersecurity & Defense",
            vacancySignal = "Critical 2026 Bottleneck • Scarce LLM + AppSec Overlap",
            shortageDriver = "Enterprises deploying autonomous AI agents urgently need engineers who can defend against prompt injection, tool abuse, model extraction, and training-data poisoning—yet very few practitioners master both deep ML and offensive security.",
            medianPay = "$145,000 – $205,000 / yr",
            keyCredential = "AWS Security Specialty / GIAC / OWASP LLM Security Specialist",
            requiredSkills = listOf(
                "AI Red Teaming & Guardrails",
                "Cloud Security",
                "Application Security",
                "Python",
                "LLM Evaluation & Observability",
                "Identity & Access Management",
                "Threat Modeling",
                "Linux"
            ),
            entryPathway = "Pair Python and API AppSec fundamentals with systematic prompt-injection testing, sandbox isolation, and automated LLM guardrail eval suites.",
            sourceLabel = "ISC2 AI Security & Gartner 2025–2026 Threat Outlook",
            roleDescription = "Audits, stress-tests, and hardens production LLMs, agent tool calls, and AI pipelines against adversarial misuse before enterprise rollout.",
            coreTechnologies = listOf("Python", "OWASP LLM Top 10", "Docker Sandboxes", "IAM Policies", "Eval Harnesses", "Linux"),
            careerProgression = listOf("AppSec / Cloud Security Engineer", "AI Security & Red-Teaming Engineer", "Principal AI Trust & Security Architect"),
            verifiedMarketInfo = "ISC2 & Gartner highlight acute enterprise shortages where AppSec fundamentals intersect with AI agent defense."
        ),
        HighVacancyRole(
            id = "cyber_cloud_defense",
            title = "Cybersecurity & Cloud Defense Analyst",
            sector = "Cybersecurity & Defense",
            vacancySignal = "BLS +21%–29% Growth • 4M+ Global Cyber Talent Gap",
            shortageDriver = "Escalating AI-automated attacks and multi-cloud misconfigurations keep security operations seats unfilled for months across cloud-native tech teams.",
            medianPay = "$115,000 – $155,000 / yr",
            keyCredential = "CompTIA Security+ (SY0-701), ISC2 CC, or AWS Security Specialty",
            requiredSkills = listOf(
                "Cloud Security",
                "Network Security",
                "SIEM",
                "Incident Response",
                "Identity & Access Management",
                "Python",
                "Linux",
                "Threat Modeling"
            ),
            entryPathway = "Master Linux and cloud IAM, earn Security+ or ISC2 CC, then build a cloud SIEM detection lab automating log correlation and containment.",
            sourceLabel = "U.S. BLS & ISC2 Workforce Study 2025–2026",
            roleDescription = "Monitors cloud workloads, triages SIEM alerts, audits least-privilege IAM permissions, and leads containment across AWS/GCP/Azure infrastructure.",
            coreTechnologies = listOf("AWS/GCP IAM", "SIEM / KQL", "Linux", "Wireshark", "Python Automation", "Terraform Audits"),
            careerProgression = listOf("Junior SOC / Cloud Analyst", "Cloud Defense Analyst", "Senior Cloud Security Architect"),
            verifiedMarketInfo = "U.S. Bureau of Labor Statistics projects rapid multi-decade demand alongside ISC2's 4M+ global cybersecurity workforce shortfall."
        ),
        HighVacancyRole(
            id = "appsec_devsecops",
            title = "Application Security (AppSec) & DevSecOps Engineer",
            sector = "Cybersecurity & Defense",
            vacancySignal = "~1:100 AppSec-to-Dev Ratio • Chronic CI/CD Security Deficit",
            shortageDriver = "Software shipping velocity with AI code generation has outpaced code security reviews, creating severe demand for engineers who embed SAST, DAST, SBOMs, and secrets scanning directly into CI/CD.",
            medianPay = "$130,000 – $178,000 / yr",
            keyCredential = "CSSLP / Certified Kubernetes Security Specialist (CKS)",
            requiredSkills = listOf(
                "Application Security",
                "CI/CD",
                "Docker",
                "Kubernetes",
                "Terraform",
                "Threat Modeling",
                "Cloud Security",
                "Python"
            ),
            entryPathway = "Start from backend or DevOps engineering, automate SAST/dependency scanning in GitHub Actions, and earn CKS for container runtime hardening.",
            sourceLabel = "WEF Global Cybersecurity & DevSecOps Benchmark 2026",
            roleDescription = "Embeds automated security gates, container image signing, vulnerability triage, and threat modeling directly into developer workflows.",
            coreTechnologies = listOf("GitHub Actions", "Docker", "Kubernetes", "Terraform", "Semgrep / SAST", "Python"),
            careerProgression = listOf("Backend / DevOps Engineer", "AppSec & DevSecOps Engineer", "Head of Product Security"),
            verifiedMarketInfo = "Industry AppSec benchmarks consistently report ~1 dedicated AppSec specialist per ~100 software engineers."
        ),
        HighVacancyRole(
            id = "soc_threat_hunter",
            title = "SOC Threat Hunter & DFIR Engineer",
            sector = "Cybersecurity & Defense",
            vacancySignal = "24/7 Detection Deficit • High Senior Incident Responder Shortage",
            shortageDriver = "Organizations struggle to retain analysts capable of writing custom KQL/Sigma detections, reverse-engineering payloads, and conducting rapid cloud digital forensics.",
            medianPay = "$110,000 – $152,000 / yr",
            keyCredential = "Blue Team Level 1 (BTL1) / CompTIA CySA+ / GCFA",
            requiredSkills = listOf(
                "SIEM",
                "Incident Response",
                "Digital Forensics (DFIR)",
                "Network Security",
                "Linux",
                "Python",
                "Threat Modeling"
            ),
            entryPathway = "Build hands-on packet analysis, Windows/Linux artifact triage, and Sigma detection rules through open cyber defense labs.",
            sourceLabel = "U.S. BLS Information Security Analysts Outlook 2025–2035",
            roleDescription = "Proactively hunts stealth adversary persistence across endpoints and cloud logs, reconstructs attack timelines, and authors automated detections.",
            coreTechnologies = listOf("Sigma Rules", "Splunk / Elastic SIEM", "Linux Forensics", "PCAP Analysis", "Python"),
            careerProgression = listOf("Tier-1 SOC Analyst", "SOC Threat Hunter & DFIR Engineer", "Principal Incident Commander"),
            verifiedMarketInfo = "BLS & cyber incident benchmarks report persistent vacancies for 24/7 detection engineering and DFIR readiness."
        ),
        HighVacancyRole(
            id = "ai_inference_mlops",
            title = "AI Inference & MLOps Infrastructure Engineer",
            sector = "AI & Machine Learning",
            vacancySignal = "Surging 2026 Demand • Severe Systems + ML GPU Optimization Gap",
            shortageDriver = "Moving foundation models from notebooks into low-latency, cost-efficient production requires rare specialists fluent in vLLM/TensorRT-LLM, quantization, CUDA profiling, and Kubernetes GPU scheduling.",
            medianPay = "$150,000 – $220,000 / yr",
            keyCredential = "CKA (Kubernetes) + NVIDIA / AWS ML Specialty",
            requiredSkills = listOf(
                "MLOps & Model Serving",
                "PyTorch",
                "Kubernetes",
                "Docker",
                "Python",
                "GPU Cluster & CUDA Optimization",
                "Distributed Systems",
                "Linux"
            ),
            entryPathway = "Combine Kubernetes and container orchestration with PyTorch/ONNX benchmarking, KV-cache optimization, and automated model serving pipelines.",
            sourceLabel = "WEF Future of Jobs & Enterprise AI Infrastructure Index 2026",
            roleDescription = "Optimizes model serving throughput, quantization, autoscaling GPU nodes, and deployment reliability for production AI systems.",
            coreTechnologies = listOf("PyTorch", "vLLM / Triton", "Kubernetes", "Docker", "CUDA", "Prometheus"),
            careerProgression = listOf("ML / Backend Engineer", "AI Inference & MLOps Engineer", "Staff AI Infrastructure Architect"),
            verifiedMarketInfo = "WEF Future of Jobs & enterprise AI infra surveys list AI systems optimization among the fastest-growing talent bottlenecks."
        ),
        HighVacancyRole(
            id = "agentic_rag_architect",
            title = "Agentic AI & RAG Systems Architect",
            sector = "AI & Machine Learning",
            vacancySignal = "Top Unfilled AI Software Role • Production Reliability Shortage",
            shortageDriver = "Most prototypes fail in production due to hallucinations, poor retrieval quality, and brittle tool execution; companies fiercely compete for engineers who build deterministic eval harnesses and hybrid RAG.",
            medianPay = "$145,000 – $210,000 / yr",
            keyCredential = "DeepLearning.AI Agentic / Google Cloud ML Engineer",
            requiredSkills = listOf(
                "RAG & Vector Databases",
                "LLM Evaluation & Observability",
                "Python",
                "System Design",
                "REST APIs",
                "Prompt & Tool Orchestration",
                "SQL"
            ),
            entryPathway = "Build end-to-end hybrid (BM25 + vector) retrieval systems backed by automated golden evaluation datasets, tracing, and strict schema validation.",
            sourceLabel = "Gartner & Stanford AI Index Workforce Report 2026",
            roleDescription = "Designs grounded retrieval architectures, structured tool-use workflows, and continuous accuracy/latency evaluation pipelines.",
            coreTechnologies = listOf("Python", "Vector Search / PostgreSQL pgvector", "FastAPI", "Eval Suites", "Structured JSON"),
            careerProgression = listOf("Backend / Applied ML Developer", "Agentic AI & RAG Architect", "Principal Applied AI Architect"),
            verifiedMarketInfo = "Stanford AI Index & Gartner report high enterprise demand for engineers moving LLMs from demo to evaluated production."
        ),
        HighVacancyRole(
            id = "applied_ml_vision",
            title = "Applied ML & Multimodal Research Engineer",
            sector = "AI & Machine Learning",
            vacancySignal = "BLS +26% Growth • Persistent Computer & AI Research Deficit",
            shortageDriver = "Autonomous systems, robotics software, and medical imaging teams face persistent shortages of applied researchers who can curate synthetic data and fine-tune compact multimodal networks.",
            medianPay = "$140,000 – $205,000 / yr",
            keyCredential = "M.S. / Applied Portfolio in PyTorch & Multimodal Architectures",
            requiredSkills = listOf(
                "PyTorch",
                "Deep Learning",
                "Computer Vision",
                "Python",
                "Statistics",
                "MLOps & Model Serving",
                "Linux"
            ),
            entryPathway = "Reproduce modern vision-language papers in PyTorch, optimize inference latency with ONNX, and publish reproducible benchmark evaluations.",
            sourceLabel = "U.S. BLS Computer & Information Research Scientists 2025–2035",
            roleDescription = "Trains, fine-tunes, and distills vision, audio, and multimodal neural networks for domain-specific accuracy and edge constraints.",
            coreTechnologies = listOf("PyTorch", "ONNX / TensorRT", "OpenCV", "Python", "Weights & Biases", "Linux"),
            careerProgression = listOf("ML Engineer / Data Scientist", "Applied Multimodal Engineer", "Senior Research Scientist"),
            verifiedMarketInfo = "U.S. BLS projects +26% decade growth for computer & information research scientists—well above average."
        ),
        HighVacancyRole(
            id = "platform_kubernetes_sre",
            title = "Platform & Kubernetes SRE Engineer",
            sector = "Cloud & Platform Engineering",
            vacancySignal = "CNCF & WEF Top Bottleneck • High Multi-Cloud SRE Vacancies",
            shortageDriver = "Complex microservice topologies and strict uptime SLAs outstrip the supply of engineers skilled in declarative GitOps, Kubernetes operators, OpenTelemetry tracing, and cloud FinOps.",
            medianPay = "$135,000 – $185,000 / yr",
            keyCredential = "CNCF Certified Kubernetes Administrator (CKA) / AWS DevOps Pro",
            requiredSkills = listOf(
                "Kubernetes",
                "Terraform",
                "Docker",
                "CI/CD",
                "Observability & OpenTelemetry",
                "Linux",
                "Go",
                "System Design"
            ),
            entryPathway = "Provision reproducible multi-environment infrastructure with Terraform, manage Kubernetes workloads with GitOps, and instrument distributed tracing.",
            sourceLabel = "Linux Foundation / CNCF Cloud-Native Talent Report 2025–2026",
            roleDescription = "Builds internal developer platforms, automates resilient cluster deployments, enforces SLO error budgets, and accelerates engineering delivery.",
            coreTechnologies = listOf("Kubernetes", "Terraform", "Docker", "Go", "OpenTelemetry", "ArgoCD / GitOps"),
            careerProgression = listOf("DevOps / Systems Engineer", "Platform & Kubernetes SRE", "Principal Platform Architect"),
            verifiedMarketInfo = "Linux Foundation / CNCF surveys rank Kubernetes & platform reliability among the top cloud hiring bottlenecks."
        ),
        HighVacancyRole(
            id = "distributed_backend_eng",
            title = "Distributed Systems & High-Throughput Backend Engineer",
            sector = "Cloud & Platform Engineering",
            vacancySignal = "Persistent Senior Deficit • High Concurrency & Streaming Demand",
            shortageDriver = "AI-assisted coding floods junior markets while leaving severe vacancies for systems engineers who design fault-tolerant queues, consensus protocols, and low-latency Go/Rust services.",
            medianPay = "$140,000 – $195,000 / yr",
            keyCredential = "Verified Distributed Architecture & Production Reliability Track",
            requiredSkills = listOf(
                "Distributed Systems",
                "System Design",
                "Go",
                "Rust",
                "Event Streaming (Kafka)",
                "PostgreSQL",
                "Kubernetes",
                "REST APIs"
            ),
            entryPathway = "Master concurrency, idempotent message processing with Kafka, database query profiling, and failure-injection testing in Go or Rust.",
            sourceLabel = "Stack Overflow & Pragmatic Engineer Talent Survey 2026",
            roleDescription = "Architects fault-tolerant event pipelines, strongly consistent storage services, and low-latency APIs operating cleanly under high load.",
            coreTechnologies = listOf("Go", "Rust", "Kafka", "PostgreSQL", "gRPC / REST", "Kubernetes"),
            careerProgression = listOf("Backend Developer", "Distributed Systems Engineer", "Staff Systems Architect"),
            verifiedMarketInfo = "Engineering market surveys show persistent unfilled demand for engineers experienced with concurrency, storage engines, and reliability."
        ),
        HighVacancyRole(
            id = "gpu_cluster_infra_architect",
            title = "AI Cluster & Compute Infrastructure Architect",
            sector = "Cloud & Platform Engineering",
            vacancySignal = "Hyperscale Compute Expansion • Extreme Kernel & Fabric Scarcity",
            shortageDriver = "Scaling multi-node AI clusters hits networking and orchestration limits; organizations desperately seek software infrastructure architects skilled in Slurm, Ray, RDMA fabric tuning, and Linux kernel optimization.",
            medianPay = "$155,000 – $225,000 / yr",
            keyCredential = "LFCS / CKA / NVIDIA Accelerated Computing Certification",
            requiredSkills = listOf(
                "Linux",
                "Networking",
                "Kubernetes",
                "GPU Cluster & CUDA Optimization",
                "Distributed Systems",
                "Terraform",
                "Observability & OpenTelemetry",
                "Python"
            ),
            entryPathway = "Deepen Linux kernel networking and Ray/Slurm cluster scheduling skills, pairing automated Terraform provisioning with GPU telemetry profiling.",
            sourceLabel = "WEF Future of Jobs & Hyperscale Software Infra Outlook 2026",
            roleDescription = "Designs multi-node GPU training/inference fabrics, high-speed networking topology, and cluster schedulers maximizing hardware utilization.",
            coreTechnologies = listOf("Linux Kernel / eBPF", "Kubernetes / Slurm", "Ray", "RDMA / Networking", "Terraform", "CUDA Telemetry"),
            careerProgression = listOf("SRE / Cloud Infrastructure Engineer", "AI Cluster Infra Architect", "VP / Distinguished Compute Architect"),
            verifiedMarketInfo = "Hyperscale data-center expansion creates steep demand for scarce Linux networking + distributed GPU orchestration talent."
        ),
        HighVacancyRole(
            id = "data_lakehouse_architect",
            title = "Real-Time Data Lakehouse & Streaming Architect",
            sector = "Data & Quantitative Systems",
            vacancySignal = "#1 Enterprise AI Blocker • Severe Streaming ETL Architect Gap",
            shortageDriver = "AI initiatives stall without governed, real-time data foundations; demand for engineers fluent in Apache Iceberg, Spark, dbt, and change-data-capture streaming far exceeds qualified supply.",
            medianPay = "$135,000 – $188,000 / yr",
            keyCredential = "Databricks Data Engineer Pro / Snowflake SnowPro Architect",
            requiredSkills = listOf(
                "Apache Spark & Iceberg",
                "Event Streaming (Kafka)",
                "SQL",
                "Python",
                "Data Modeling & dbt",
                "Cloud Security",
                "System Design"
            ),
            entryPathway = "Build a streaming lakehouse pipeline ingesting Kafka events into Apache Iceberg tables transformed cleanly via dbt and automated data-quality tests.",
            sourceLabel = "WEF Future of Jobs & Enterprise Data Engineering Study 2026",
            roleDescription = "Builds open table-format lakehouses, streaming CDC ingestion, lineage governance, and analytics-ready transformations powering AI and BI.",
            coreTechnologies = listOf("Apache Iceberg", "Apache Spark", "Kafka", "dbt", "SQL", "Python"),
            careerProgression = listOf("Data Engineer", "Real-Time Data Lakehouse Architect", "Principal Data Platform Architect"),
            verifiedMarketInfo = "Enterprise AI surveys cite governed, real-time data infrastructure as the #1 prerequisite blocker across analytics teams."
        ),
        HighVacancyRole(
            id = "quant_systems_cpp_eng",
            title = "Quantitative Systems & Low-Latency C++ Engineer",
            sector = "Data & Quantitative Systems",
            vacancySignal = "High Compute Performance • Scarce Low-Latency C++ & Rust Talent",
            shortageDriver = "Real-time simulation, high-throughput risk engines, and algorithmic data pipelines demand deterministic memory control, kernel bypass networking, and lock-free concurrency.",
            medianPay = "$145,000 – $215,000 / yr",
            keyCredential = "Verified Systems Concurrency & Low-Latency C++/Rust Benchmark Track",
            requiredSkills = listOf(
                "C++",
                "Rust",
                "Python",
                "SQL",
                "Distributed Systems",
                "Linux",
                "Networking",
                "System Design"
            ),
            entryPathway = "Profile memory-aligned C++ or Rust data structures, optimize Linux socket I/O latency, and benchmark lock-free queues paired with SQL time-series stores.",
            sourceLabel = "Systems & Quantitative Software Engineering Market Benchmark 2026",
            roleDescription = "Engineers ultra-low-latency C++/Rust compute kernels, deterministic event pipelines, and statistical verification tooling.",
            coreTechnologies = listOf("Modern C++20", "Rust", "Linux Kernel Tuning", "Python", "PostgreSQL / TimescaleDB"),
            careerProgression = listOf("Systems Software Engineer", "Low-Latency C++ Engineer", "Principal Quantitative Systems Architect"),
            verifiedMarketInfo = "Technical hiring surveys highlight sustained demand for C++/Rust systems engineers combining numerical computing with Linux internals."
        ),
        HighVacancyRole(
            id = "health_fhir_systems_eng",
            title = "Healthcare Interoperability & FHIR Systems Engineer",
            sector = "Data & Quantitative Systems",
            vacancySignal = "Regulatory API Mandates • Acute Health-Tech Software Deficit",
            shortageDriver = "Global digital health mandates require strict HL7/FHIR API pipelines, OAuth2 SMART authorization, and encrypted health data lakes—yet few software engineers know clinical data schemas.",
            medianPay = "$120,000 – $165,000 / yr",
            keyCredential = "HL7 FHIR Proficiency Certification / AWS Healthcare Specialty",
            requiredSkills = listOf(
                "HL7 / FHIR APIs",
                "REST APIs",
                "Cloud Security",
                "SQL",
                "Python",
                "Identity & Access Management",
                "System Design"
            ),
            entryPathway = "Learn FHIR JSON resource specifications, build a SMART-on-FHIR OAuth2 API sandbox, and master healthcare data anonymization pipelines.",
            sourceLabel = "U.S. BLS Health Informatics & ONC API Workforce Report 2026",
            roleDescription = "Architects compliant HL7/FHIR clinical APIs, de-identified health data pipelines, and secure SMART-on-FHIR authorization workflows.",
            coreTechnologies = listOf("HL7 FHIR R4", "SMART on FHIR / OAuth2", "Python", "PostgreSQL", "REST APIs", "Cloud IAM"),
            careerProgression = listOf("Backend / Data Integration Engineer", "Healthcare FHIR Systems Engineer", "Director of Clinical Interoperability"),
            verifiedMarketInfo = "Regulatory API mandates and health-data digitization drive sustained unfilled openings for domain-fluent software engineers."
        ),
        HighVacancyRole(
            id = "asic_vlsi_verification",
            title = "ASIC / VLSI Chip Verification & RTL Engineer",
            sector = "Silicon & Systems Engineering",
            vacancySignal = "SIA Projected 67K+ Chip Talent Shortfall • High Unfilled Roles",
            shortageDriver = "Custom AI accelerators, automotive SoCs, and edge silicon require digital design and UVM verification engineers—one of the lowest candidate-to-opening ratios in all of technology.",
            medianPay = "$135,000 – $195,000 / yr",
            keyCredential = "B.S./M.S. Digital Logic + SystemVerilog UVM Verification Track",
            requiredSkills = listOf(
                "SystemVerilog & UVM",
                "RTL Digital Design",
                "Computer Architecture",
                "Python",
                "C++",
                "Linux",
                "Timing & Formal Verification"
            ),
            entryPathway = "Build open-source RISC-V RTL modules in SystemVerilog, write constrained-random UVM testbenches, and automate verification regressions in Python.",
            sourceLabel = "Semiconductor Industry Association (SIA) Talent Outlook 2025–2030",
            roleDescription = "Writes and formally verifies custom SoC/AI-accelerator RTL blocks using constrained-random UVM testbenches before tape-out.",
            coreTechnologies = listOf("SystemVerilog", "UVM", "Verilator / RISC-V", "C++", "Python", "Linux"),
            careerProgression = listOf("Junior RTL / Verification Engineer", "Senior ASIC Verification Engineer", "Principal Silicon Architect"),
            verifiedMarketInfo = "Semiconductor Industry Association projects ~67,000+ unfilled semiconductor and chip verification roles across the decade."
        ),
        HighVacancyRole(
            id = "embedded_rust_firmware",
            title = "Embedded Rust & Safety-Critical RTOS Firmware Engineer",
            sector = "Silicon & Systems Engineering",
            vacancySignal = "Memory-Safety Mandates • Scarce Rust + RTOS Systems Engineers",
            shortageDriver = "Robotics, aerospace software, EVs, and connected devices are transitioning toward memory-safe Rust and deterministic RTOS firmware, far outpacing engineers trained in bare-metal systems software.",
            medianPay = "$125,000 – $175,000 / yr",
            keyCredential = "Embedded Rust / Zephyr RTOS Production Firmware Portfolio",
            requiredSkills = listOf(
                "Rust",
                "Embedded C & RTOS",
                "Computer Architecture",
                "Linux",
                "Hardware-in-Loop Testing",
                "Network Security",
                "C++"
            ),
            entryPathway = "Port a real-time sensor & CAN/BLE telemetry stack onto an ARM Cortex-M board using Embedded Rust or Zephyr RTOS with automated QEMU CI tests.",
            sourceLabel = "Embedded Software & U.S. Cybersecurity Memory-Safety Report 2026",
            roleDescription = "Develops deterministic, zero-allocation bare-metal and RTOS firmware with hardware-in-loop test automation and secure boot guarantees.",
            coreTechnologies = listOf("Embedded Rust", "Zephyr / FreeRTOS", "C / C++", "ARM Cortex-M", "QEMU CI", "Linux"),
            careerProgression = listOf("Embedded Firmware Engineer", "Embedded Rust & RTOS Lead", "Principal Systems Firmware Architect"),
            verifiedMarketInfo = "Federal & automotive memory-safety guidance accelerates demand for Rust + deterministic RTOS systems engineers."
        )
    )

    val OASIS_COURSE_REGISTRY: Map<String, List<Course>> = mapOf(
        "AI Red Teaming & Guardrails" to listOf(
            Course("OWASP Top 10 for LLM Applications", "owasp.org", 4.9, "https://genai.owasp.org/llm-top-10/", "Official Docs"),
            Course("Red Teaming LLM Applications & AI Guardrails", "DeepLearning.AI", 4.8, "https://www.deeplearning.ai/short-courses/red-teaming-llm-applications/", "Hands-On Lab"),
            Course("Securing Generative AI & Prompt Defense", "Coursera", 4.7, "https://www.coursera.org/search?query=generative%20ai%20security", "Course")
        ),
        "Application Security" to listOf(
            Course("Application Security & Secure SDLC", "Coursera", 4.7, "https://www.coursera.org/learn/secure-software-design"),
            Course("Complete AppSec, SAST, DAST & OWASP Masterclass", "Udemy", 4.7, "https://www.udemy.com/course/application-security-the-complete-guide/")
        ),
        "Cloud Security" to listOf(
            Course("Google Cloud Cybersecurity Certificate", "Coursera", 4.8, "https://www.coursera.org/professional-certificates/google-cloud-cybersecurity"),
            Course("AWS Certified Security - Specialty Prep", "Udemy", 4.7, "https://www.udemy.com/course/aws-certified-security-specialty/")
        ),
        "Network Security" to listOf(
            Course("Network Security & Defense Architecture", "Coursera", 4.7, "https://www.coursera.org/learn/network-security-database-vulnerabilities"),
            Course("Practical Network Security & Wireshark Analysis", "Udemy", 4.7, "https://www.udemy.com/course/complete-networking-fundamentals-course-for-ccna-students/")
        ),
        "SIEM" to listOf(
            Course("IBM Cybersecurity Analyst: SIEM & Threat Hunting", "Coursera", 4.7, "https://www.coursera.org/professional-certificates/ibm-cybersecurity-analyst"),
            Course("Splunk & SIEM Security Operations Lab", "Udemy", 4.6, "https://www.udemy.com/course/splunk-zero-to-hero/")
        ),
        "Incident Response" to listOf(
            Course("Detection and Response (Google Cybersecurity)", "Coursera", 4.8, "https://www.coursera.org/learn/detection-and-response"),
            Course("SOC Analyst & Incident Response Masterclass", "Udemy", 4.7, "https://www.udemy.com/course/soc-analyst-training/")
        ),
        "Digital Forensics (DFIR)" to listOf(
            Course("Digital Forensics Concepts & Incident Triage", "Coursera", 4.7, "https://www.coursera.org/learn/digital-forensics-concepts"),
            Course("Windows & Linux DFIR Practical Labs", "Udemy", 4.7, "https://www.udemy.com/course/computer-hacking-forensic-investigator/")
        ),
        "Identity & Access Management" to listOf(
            Course("Zero Trust & IAM Security Architecture", "Coursera", 4.6, "https://www.coursera.org/learn/identity-and-access-management"),
            Course("ISC2 Certified in Cybersecurity (CC)", "ISC2", 4.8, "https://www.isc2.org/certifications/cc")
        ),
        "Threat Modeling" to listOf(
            Course("Threat Modeling & Application Security", "Coursera", 4.6, "https://www.coursera.org/learn/software-security"),
            Course("Practical Threat Modeling for Engineers", "Udemy", 4.6, "https://www.udemy.com/course/threat-modeling/")
        ),
        "MLOps & Model Serving" to listOf(
            Course("Machine Learning Engineering for Production (MLOps)", "Coursera", 4.8, "https://www.coursera.org/specializations/machine-learning-engineering-for-production-mlops"),
            Course("Efficient LLM Inference & vLLM Production Serving", "DeepLearning.AI", 4.8, "https://www.deeplearning.ai/short-courses/efficiently-serving-llms/")
        ),
        "GPU Cluster & CUDA Optimization" to listOf(
            Course("Fundamentals of Accelerated Computing with CUDA", "NVIDIA DLI", 4.8, "https://learn.nvidia.com/courses/course-detail?course_id=course-v1:DLI+C-AC-01+V1"),
            Course("GPU Programming & High-Performance Computing", "Coursera", 4.7, "https://www.coursera.org/learn/gpu-programming")
        ),
        "RAG & Vector Databases" to listOf(
            Course("Building & Evaluating Advanced RAG Applications", "DeepLearning.AI", 4.9, "https://www.deeplearning.ai/short-courses/building-evaluating-advanced-rag/"),
            Course("Vector Databases: From Embeddings to Applications", "DeepLearning.AI", 4.8, "https://www.deeplearning.ai/short-courses/vector-databases-embeddings-applications/")
        ),
        "LLM Evaluation & Observability" to listOf(
            Course("Evaluating & Debugging Generative AI", "DeepLearning.AI", 4.8, "https://www.deeplearning.ai/short-courses/evaluating-debugging-generative-ai/"),
            Course("Generative AI with Large Language Models", "Coursera", 4.8, "https://www.coursera.org/learn/generative-ai-with-llms")
        ),
        "Prompt & Tool Orchestration" to listOf(
            Course("AI Agents in LangGraph & Tool Calling", "DeepLearning.AI", 4.8, "https://www.deeplearning.ai/short-courses/ai-agents-in-langgraph/"),
            Course("Multi AI Agent Systems", "DeepLearning.AI", 4.8, "https://www.deeplearning.ai/short-courses/multi-ai-agent-systems-with-crewai/")
        ),
        "Observability & OpenTelemetry" to listOf(
            Course("OpenTelemetry Official Documentation", "opentelemetry.io", 4.9, "https://opentelemetry.io/docs/", "Official Docs"),
            Course("OpenTelemetry, Prometheus & Grafana Observability", "Udemy", 4.7, "https://www.udemy.com/course/grafana-tutorial/", "Course"),
            Course("Site Reliability Engineering: Measuring & Managing Reliability", "Coursera", 4.7, "https://www.coursera.org/learn/site-reliability-engineering-slos", "Course")
        ),
        "Terraform" to listOf(
            Course("HashiCorp Terraform Official Tutorials", "developer.hashicorp.com", 4.9, "https://developer.hashicorp.com/terraform/tutorials", "Official Docs"),
            Course("HashiCorp Certified: Terraform Associate Complete Guide", "Udemy", 4.8, "https://www.udemy.com/course/terraform-beginner-to-advanced/", "Course"),
            Course("Infrastructure as Code on Cloud Platforms", "Coursera", 4.6, "https://www.coursera.org/search?query=terraform", "Course")
        ),
        "Go" to listOf(
            Course("A Tour of Go Interactive Playground", "go.dev", 4.9, "https://go.dev/tour/welcome/1", "Hands-On Lab"),
            Course("Programming with Google Go Specialization", "Coursera", 4.7, "https://www.coursera.org/specializations/google-golang", "Course"),
            Course("Go: The Complete Developer's Guide (Golang)", "Udemy", 4.7, "https://www.udemy.com/course/go-the-complete-developers-guide/", "Course")
        ),
        "Rust" to listOf(
            Course("The Rust Programming Language Official Book", "doc.rust-lang.org", 4.9, "https://doc.rust-lang.org/book/", "Official Docs"),
            Course("Rustlings Interactive Compiler Exercises", "GitHub / rust-lang", 4.9, "https://github.com/rust-lang/rustlings", "Hands-On Lab"),
            Course("Rust Programming Specialization", "Coursera", 4.7, "https://www.coursera.org/specializations/rust-programming", "Course")
        ),
        "Event Streaming (Kafka)" to listOf(
            Course("Apache Kafka Official Quickstart Docs", "kafka.apache.org", 4.8, "https://kafka.apache.org/quickstart", "Official Docs"),
            Course("Apache Kafka Series - Learn Apache Kafka for Beginners", "Udemy", 4.8, "https://www.udemy.com/course/apache-kafka/", "Course"),
            Course("Building Real-Time Streaming Pipelines with Kafka", "Coursera", 4.7, "https://www.coursera.org/learn/apache-kafka-streaming", "Course")
        ),
        "Apache Spark & Iceberg" to listOf(
            Course("Apache Iceberg Official Docs & Quickstart", "iceberg.apache.org", 4.8, "https://iceberg.apache.org/docs/latest/", "Official Docs"),
            Course("Data Engineering with Apache Spark & Delta/Iceberg", "Coursera", 4.7, "https://www.coursera.org/specializations/data-engineering-with-databricks", "Course")
        ),
        "Data Modeling & dbt" to listOf(
            Course("dbt Official Developer Documentation", "docs.getdbt.com", 4.9, "https://docs.getdbt.com/docs/introduction", "Official Docs"),
            Course("dbt Fundamentals & Modern Analytics Engineering", "dbt Learn", 4.8, "https://learn.getdbt.com/courses/dbt-fundamentals", "Hands-On Lab")
        ),
        "Networking" to listOf(
            Course("The Bits and Bytes of Computer Networking", "Coursera", 4.7, "https://www.coursera.org/learn/computer-networking"),
            Course("Cisco CCNA 200-301 Complete Course", "Udemy", 4.8, "https://www.udemy.com/course/ccna-complete/")
        ),
        "Linux" to listOf(
            Course("Linux Journey Interactive Labs", "linuxjourney.com", 4.9, "https://linuxjourney.com/", "Hands-On Lab"),
            Course("Linux Fundamentals & Shell Administration", "Coursera", 4.7, "https://www.coursera.org/learn/hands-on-introduction-to-linux-commands-and-shell-scripting", "Course"),
            Course("Linux Mastery: Master the Linux Command Line", "Udemy", 4.8, "https://www.udemy.com/course/linux-mastery/", "Course")
        ),
        "C++" to listOf(
            Course("cppreference Official C++ Language Docs", "en.cppreference.com", 4.9, "https://en.cppreference.com/", "Official Docs"),
            Course("Beginning C++ Programming - From Beginner to Beyond", "Udemy", 4.7, "https://www.udemy.com/course/beginning-c-plus-plus-programming/", "Course")
        ),
        "Distributed Systems" to listOf(
            Course("MIT 6.824 / Distributed Systems Lectures", "pdos.csail.mit.edu", 4.9, "https://pdos.csail.mit.edu/6.824/", "Official Docs"),
            Course("Distributed Systems & Microservices Design", "Udemy", 4.7, "https://www.udemy.com/course/system-design-microservices/", "Course")
        ),
        "System Design" to listOf(
            Course("System Design Primer (GitHub)", "github.com", 4.9, "https://github.com/donnemartin/system-design-primer", "Hands-On Lab"),
            Course("Google Cloud Architecture Center", "cloud.google.com", 4.8, "https://cloud.google.com/architecture", "Official Docs")
        ),
        "HL7 / FHIR APIs" to listOf(
            Course("Health Informatics & HL7 FHIR Interoperability", "Coursera", 4.7, "https://www.coursera.org/specializations/health-informatics"),
            Course("HL7 & FHIR Healthcare API Integration Guide", "Udemy", 4.6, "https://www.udemy.com/course/hl7-fundamentals/")
        ),
        "SystemVerilog & UVM" to listOf(
            Course("SystemVerilog for Verification & ASIC UVM", "Udemy", 4.7, "https://www.udemy.com/course/systemverilog-for-verification/"),
            Course("HDL & Hardware Verification Foundations", "Coursera", 4.7, "https://www.coursera.org/learn/build-a-computer")
        ),
        "RTL Digital Design" to listOf(
            Course("VLSI Design Flow: RTL to GDS", "Coursera", 4.7, "https://www.coursera.org/search?query=VLSI%20RTL"),
            Course("Verilog HDL & FPGA/ASIC RTL Engineering", "Udemy", 4.7, "https://www.udemy.com/course/verilog-hdl-fundamentals-for-digital-design-and-functional-verification/")
        ),
        "Computer Architecture" to listOf(
            Course("Computer Architecture (Princeton)", "Coursera", 4.8, "https://www.coursera.org/learn/comparch"),
            Course("From Nand to Tetris: Hardware Architecture", "Coursera", 4.9, "https://www.coursera.org/learn/build-a-computer")
        ),
        "Timing & Formal Verification" to listOf(
            Course("Static Timing Analysis & ASIC Signoff", "Udemy", 4.6, "https://www.udemy.com/course/vlsi-static-timing-analysis/")
        ),
        "Embedded C & RTOS" to listOf(
            Course("Embedded Systems & FreeRTOS Firmware Engineering", "Udemy", 4.8, "https://www.udemy.com/course/mastering-rtos-hands-on-with-freertos-arduino-and-stm32fx/"),
            Course("Real-Time Embedded Systems Architecture", "Coursera", 4.7, "https://www.coursera.org/specializations/real-time-embedded-systems")
        ),
        "Hardware-in-Loop Testing" to listOf(
            Course("Embedded Firmware Testing & QEMU CI Automation", "Udemy", 4.6, "https://www.udemy.com/course/embedded-system-design/")
        )
    )

    fun findByTitle(title: String): HighVacancyRole? {
        val trimmed = title.trim()
        return ROLES.firstOrNull { it.title.equals(trimmed, ignoreCase = true) }
    }

    fun getCoursesForSkill(skill: String): List<Course> {
        val curatedMatch = OASIS_COURSE_REGISTRY.entries.firstOrNull {
            it.key.equals(skill.trim(), ignoreCase = true)
        }?.value

        val presetCourses = PresetRoles.getCoursesForSkill(skill)
        return if (!curatedMatch.isNullOrEmpty()) {
            (curatedMatch + presetCourses).distinctBy { it.title }
        } else {
            presetCourses
        }
    }
}
