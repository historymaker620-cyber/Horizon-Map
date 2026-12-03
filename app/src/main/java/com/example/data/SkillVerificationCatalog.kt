package com.example.data

object SkillVerificationCatalog {

    private val BANK: Map<String, List<SkillQuizQuestion>> = mapOf(
        "python" to listOf(
            SkillQuizQuestion(
                prompt = "You process a 4 GB log file line-by-line for error aggregation without exhausting RAM. Which Python construct is most appropriate?",
                options = listOf(
                    "Load all lines with readlines() into a list",
                    "Stream lines lazily with a generator expression",
                    "Deep-copy the file object per line",
                    "Store each line in a global dictionary by index"
                ),
                correctIndex = 1,
                explanation = "Generators yield one item at a time in O(1) memory instead of materializing all lines in RAM."
            ),
            SkillQuizQuestion(
                prompt = "Why should mutable defaults like def append_item(x, items=[]): be avoided in Python?",
                options = listOf(
                    "Lists cannot be used as parameters in Python 3",
                    "The default list is created once at function definition and shared across calls",
                    "It raises a TypeError at runtime",
                    "It disables garbage collection for the module"
                ),
                correctIndex = 1,
                explanation = "Default argument values bind once when def runs; use items=None and initialize inside the function."
            ),
            SkillQuizQuestion(
                prompt = "When writing a context manager with __enter__ and __exit__, what happens if an exception is raised inside the with block?",
                options = listOf(
                    "__exit__ is skipped completely",
                    "__exit__ still receives the exception info for cleanup",
                    "Python restarts the with block once",
                    "__enter__ is called again to rollback"
                ),
                correctIndex = 1,
                explanation = "__exit__(exc_type, exc_val, exc_tb) always runs on block exit so files, locks, and connections close deterministically."
            )
        ),
        "sql" to listOf(
            SkillQuizQuestion(
                prompt = "Which SQL clause filters groups after aggregation (e.g., users with more than 5 orders)?",
                options = listOf("WHERE", "HAVING", "ORDER BY", "DISTINCT"),
                correctIndex = 1,
                explanation = "WHERE filters rows before GROUP BY; HAVING filters grouped aggregate results."
            ),
            SkillQuizQuestion(
                prompt = "You need the top 3 highest-paid engineers per department while retaining every row. Which feature solves this cleanest?",
                options = listOf(
                    "CROSS JOIN with LIMIT 3",
                    "Window function ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary DESC)",
                    "GROUP BY salary HAVING COUNT(*) <= 3",
                    "UNION ALL of three single-row queries"
                ),
                correctIndex = 1,
                explanation = "Window functions rank within partitions without collapsing rows."
            ),
            SkillQuizQuestion(
                prompt = "A composite B-tree index exists on (user_id, created_at). Which predicate benefits best from that index without a full table scan?",
                options = listOf(
                    "WHERE created_at >= '2026-01-01' AND user_id = 42",
                    "WHERE MONTH(created_at) = 1",
                    "WHERE status LIKE '%active%'",
                    "WHERE created_at IS NOT NULL"
                ),
                correctIndex = 0,
                explanation = "Leading column user_id equality plus range on created_at allows direct B-tree index range scan."
            )
        ),
        "docker" to listOf(
            SkillQuizQuestion(
                prompt = "How does a multi-stage Dockerfile reduce production container image size and attack surface?",
                options = listOf(
                    "It mounts the host /usr directory read-only at runtime",
                    "It compiles artifacts in a builder stage and copies only the minimal binary/runtime into a slim final image",
                    "It compresses container logs automatically on startup",
                    "It merges every layer into root filesystem swap"
                ),
                correctIndex = 1,
                explanation = "Multi-stage builds discard compilers, SDK headers, and build caches before producing the final runtime image."
            ),
            SkillQuizQuestion(
                prompt = "In a Dockerfile, why place COPY requirements.txt / pip install before COPY . .?",
                options = listOf(
                    "Docker refuses to copy requirements after source code",
                    "Source edits won't invalidate the cached dependency installation layer",
                    "It bypasses TLS verification on package downloads",
                    "It merges all layers into a single layer automatically"
                ),
                correctIndex = 1,
                explanation = "Docker caches each instruction layer; ordering stable dependency files first keeps rebuilds fast."
            ),
            SkillQuizQuestion(
                prompt = "Which practice hardens a production container at runtime?",
                options = listOf(
                    "Running the ENTRYPOINT process as UID 0 (root)",
                    "Specifying a non-root USER in the Dockerfile and dropping unneeded capabilities",
                    "Embedding database passwords via ENV inside the public Dockerfile",
                    "Using the --privileged flag by default"
                ),
                correctIndex = 1,
                explanation = "Least-privilege non-root execution limits blast radius if the application process is compromised."
            )
        ),
        "kubernetes" to listOf(
            SkillQuizQuestion(
                prompt = "What is the key difference between a Liveness Probe and a Readiness Probe in Kubernetes?",
                options = listOf(
                    "Readiness restarts the container; Liveness drains Service traffic",
                    "Readiness removes a Pod from Service endpoints until ready; Liveness restarts a stuck container",
                    "Both trigger immediate node autoscaling",
                    "Liveness only runs during Deployment rollbacks"
                ),
                correctIndex = 1,
                explanation = "Readiness controls Service traffic routing during warm-up or overload; Liveness detects deadlocked processes needing restart."
            ),
            SkillQuizQuestion(
                prompt = "Why set CPU/memory requests AND memory limits on production Pods?",
                options = listOf(
                    "To disable kube-scheduler affinity rules",
                    "Requests guide bin-packing scheduling; limits prevent noisy-neighbor OOM crashes across the node",
                    "To bypass PodDisruptionBudgets",
                    "To encrypt Pod-to-Pod network traffic"
                ),
                correctIndex = 1,
                explanation = "The scheduler reserves capacity using requests, while cgroup limits bound memory runaway."
            ),
            SkillQuizQuestion(
                prompt = "During a zero-downtime RollingUpdate, which resource guarantees a minimum number of Pods remain available during voluntary node drains?",
                options = listOf("ConfigMap", "PodDisruptionBudget (PDB)", "DaemonSet", "InitContainer"),
                correctIndex = 1,
                explanation = "A PodDisruptionBudget blocks voluntary evictions that would drop healthy replicas below minAvailable."
            )
        ),
        "kotlin" to listOf(
            SkillQuizQuestion(
                prompt = "Why should CPU-bound or blocking I/O work inside a viewModelScope coroutine use withContext(Dispatchers.Default / IO) and rethrow CancellationException?",
                options = listOf(
                    "So structured concurrency propagates cancellation cleanly without blocking the Main thread",
                    "Because Compose forbids suspend functions completely",
                    "To force every coroutine onto a single static daemon thread",
                    "Because CancellationException crashes Room automatically"
                ),
                correctIndex = 0,
                explanation = "Swallowing CancellationException breaks structured cancellation when the ViewModel clears or a job cancels."
            ),
            SkillQuizQuestion(
                prompt = "Which Jetpack Compose state collector automatically stops collecting when the UI drops below STARTED?",
                options = listOf(
                    "collectAsState()",
                    "collectAsStateWithLifecycle()",
                    "remember { mutableStateOf() }",
                    "LaunchedEffect(Unit) infinite loop"
                ),
                correctIndex = 1,
                explanation = "collectAsStateWithLifecycle pauses upstream collection in background lifecycle states, conserving battery and listeners."
            ),
            SkillQuizQuestion(
                prompt = "What is the advantage of a sealed interface for UI state vs independent Boolean flags (isLoading, isError, data)?",
                options = listOf(
                    "It eliminates impossible states (e.g., Loading and Error both true) and enables exhaustive when branches",
                    "It serializes state into SharedPreferences automatically",
                    "It disables recomposition across lazy lists",
                    "It replaces all ViewModels"
                ),
                correctIndex = 0,
                explanation = "Sealed hierarchies model mutually exclusive states clearly at compile time."
            )
        ),
        "git" to listOf(
            SkillQuizQuestion(
                prompt = "You committed a small bug fix on main instead of your feature branch, and haven't pushed yet. Which sequence safely moves it without losing work?",
                options = listOf(
                    "git push --force origin main",
                    "git branch feature-fix && git reset --hard HEAD~1",
                    "git rm -rf .",
                    "git clean -fd"
                ),
                correctIndex = 1,
                explanation = "Creating a branch at the commit preserves it before resetting local main back one commit."
            ),
            SkillQuizQuestion(
                prompt = "When should git revert be preferred over git reset --hard on a shared remote branch?",
                options = listOf(
                    "Always on shared branches because revert appends a new inverse commit instead of rewriting shared history",
                    "Only when rebasing uncommitted files",
                    "Revert deletes remote tags automatically",
                    "Reset preserves every collaborator's local clone safely"
                ),
                correctIndex = 0,
                explanation = "Rewriting shared commits forces diverging histories; git revert safely undoes changes forward."
            ),
            SkillQuizQuestion(
                prompt = "What does git bisect automate during incident debugging?",
                options = listOf(
                    "Splitting a monorepo into submodules",
                    "Binary-searching commit history between a known good and bad commit to pinpoint the regression",
                    "Auto-merging two divergent pull requests",
                    "Compressing packfiles on disk"
                ),
                correctIndex = 1,
                explanation = "Binary search narrows down the exact offending commit in O(log N) steps."
            )
        ),
        "pytorch" to listOf(
            SkillQuizQuestion(
                prompt = "Why call optimizer.zero_grad() before loss.backward() in a standard PyTorch training loop?",
                options = listOf(
                    "To reset learning rate schedulers every batch",
                    "Because PyTorch accumulates gradients into .grad by default across backward passes",
                    "To move tensors from GPU to CPU",
                    "To switch Dropout layers into eval mode"
                ),
                correctIndex = 1,
                explanation = "Gradients sum into existing buffers unless zeroed before each step (except intentional gradient accumulation)."
            ),
            SkillQuizQuestion(
                prompt = "What is the difference between model.eval() and torch.no_grad()?",
                options = listOf(
                    "model.eval() sets Dropout/BatchNorm behavior; torch.no_grad() disables autograd graph tracking to save memory",
                    "They perform the exact same operation",
                    "torch.no_grad() freezes weights permanently on disk",
                    "model.eval() compiles the model into ONNX"
                ),
                correctIndex = 0,
                explanation = "Use both together during validation/inference for deterministic layers and minimal VRAM usage."
            ),
            SkillQuizQuestion(
                prompt = "Which loss function pairs raw logits directly with integer class labels while maintaining numerical stability?",
                options = listOf(
                    "nn.CrossEntropyLoss()",
                    "nn.MSELoss()",
                    "nn.L1Loss()",
                    "nn.CosineSimilarity()"
                ),
                correctIndex = 0,
                explanation = "CrossEntropyLoss internally combines LogSoftmax and NLLLoss safely on unnormalized logits."
            )
        ),
        "system design" to listOf(
            SkillQuizQuestion(
                prompt = "A payment webhook endpoint may receive duplicate retries from a third-party provider. How do you make processing safe?",
                options = listOf(
                    "Store and enforce a unique idempotency key per event before mutating state",
                    "Increase the HTTP server thread pool",
                    "Switch from HTTPS to UDP",
                    "Cache every GET response in CDN for 24 hours"
                ),
                correctIndex = 0,
                explanation = "Idempotency keys ensure duplicate retries return the recorded outcome without double-charging."
            ),
            SkillQuizQuestion(
                prompt = "What problem does a Circuit Breaker pattern prevent in microservice architectures?",
                options = listOf(
                    "SQL syntax errors at build time",
                    "Cascading thread/connection exhaustion when a downstream dependency slows down or fails",
                    "TLS certificate expiration",
                    "Database schema drift"
                ),
                correctIndex = 1,
                explanation = "Failing fast when a downstream error threshold trips keeps upstream workers responsive."
            ),
            SkillQuizQuestion(
                prompt = "Why prefer cursor/keyset pagination over large OFFSET N pagination on high-write tables?",
                options = listOf(
                    "OFFSET N scans and discards N rows, degrading latency and shifting items during inserts",
                    "Cursors automatically encrypt table rows",
                    "SQL databases do not support LIMIT without OFFSET",
                    "Keyset pagination removes the need for indexes"
                ),
                correctIndex = 0,
                explanation = "Indexed keyset seeks (WHERE id < last_seen_id) run in consistent O(log N) time regardless of page depth."
            )
        ),
        "cloud security" to listOf(
            SkillQuizQuestion(
                prompt = "Which IAM design best limits blast radius for a microservice reading one S3/GCS bucket?",
                options = listOf(
                    "Attach AdministratorAccess with MFA bypass",
                    "Grant short-lived workload identity scoped strictly to read permissions on that specific bucket ARN",
                    "Embed long-lived static access keys inside container source code",
                    "Allow public read on the bucket behind security-by-obscurity naming"
                ),
                correctIndex = 1,
                explanation = "Short-lived federated workload credentials + least-privilege resource scoping eliminate static secret leaks."
            ),
            SkillQuizQuestion(
                prompt = "When defending an AI agent with tool-calling access against indirect prompt injection, what control provides strongest defense-in-depth?",
                options = listOf(
                    "Allowing untrusted web text to execute arbitrary shell commands",
                    "Strict tool-parameter validation, read/write separation, and user confirmation gates on privileged actions",
                    "Hiding the system prompt only in client UI",
                    "Increasing LLM temperature to 1.8"
                ),
                correctIndex = 1,
                explanation = "Treat model outputs as untrusted: enforce deterministic authorization and schema bounds outside the LLM."
            ),
            SkillQuizQuestion(
                prompt = "In Firestore security rules, why require request.auth != null && request.auth.uid == userId plus schema validation?",
                options = listOf(
                    "To speed up client-side Compose recomposition",
                    "Because client code can be bypassed; server rules must enforce authentication, tenant isolation, and field integrity",
                    "To bypass Google Play App Signing",
                    "To share private user tokens globally"
                ),
                correctIndex = 1,
                explanation = "Zero-trust server rules ensure only the authenticated owner can access or mutate valid schemas."
            )
        )
    )

    fun getBaselineQuiz(skill: String): SkillVerificationQuiz {
        val norm = skill.trim().lowercase()
        val direct = BANK.entries.firstOrNull { (k, _) ->
            norm == k || norm.contains(k) || k.contains(norm)
        }?.value

        val questions = direct ?: listOf(
            SkillQuizQuestion(
                prompt = "When bringing $skill into a production team workflow, what most reliably prevents silent regressions?",
                options = listOf(
                    "Relying solely on manual ad-hoc spot checks before release",
                    "Automated tests, reproducible environments, and observable failure metrics",
                    "Disabling error logs to improve throughput",
                    "Copying production credentials into local scripts"
                ),
                correctIndex = 1,
                explanation = "Production competence in $skill relies on repeatable verification, automated checks, and clear observability."
            ),
            SkillQuizQuestion(
                prompt = "What distinguishes strong applied $skill portfolio proof from a tutorial clone?",
                options = listOf(
                    "Measured benchmarks, documented architecture trade-offs, and realistic edge-case handling",
                    "Only changing the UI color theme of a starter repo",
                    "Skipping README documentation and tests",
                    "Hardcoding mock outputs instead of real inputs"
                ),
                correctIndex = 0,
                explanation = "Hiring engineers evaluate real problem framing, trade-off clarity, and verifiable execution."
            ),
            SkillQuizQuestion(
                prompt = "If a $skill component degrades under 5x traffic load, what should happen first?",
                options = listOf(
                    "Add latency/error telemetry and profile bottlenecks before rewriting architecture blindly",
                    "Immediately delete existing unit tests",
                    "Retry infinite loops synchronously on the UI thread",
                    "Ignore P95 latency spikes if average latency looks low"
                ),
                correctIndex = 0,
                explanation = "Measure tail latency (P95/P99) and resource bottlenecks first to target fixes accurately."
            )
        )

        return SkillVerificationQuiz(
            skillName = skill,
            questions = questions,
            usedAi = false
        )
    }
}
