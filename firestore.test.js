const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-horizonm-8c054da6-cb3e-418b-8b7f-1efeace3a233";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(userId) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId,
    name: "Alice Explorer",
    email: "alice@example.com",
    skills: ["Kotlin", "Compose"],
    neededSkills: ["System Design"],
    goals: "Become a Staff Android Engineer",
    completedCourses: ["Kotlin Fundamentals"],
    xp: 120,
    streak: 5,
    unlockedBadges: ["first_step"],
    completedStepKeys: ["Kotlin Fundamentals::1"],
    targetCareer: "Machine Learning Engineer",
    experienceLevel: "Intermediate",
    subscriptionTier: "FREE",
    lastReadinessScore: 64,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validExpedition(userId) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId,
    currentRole: "Android Developer",
    targetRole: "Backend Developer",
    experienceLevel: "Intermediate",
    matchPercentage: 45.5,
    readinessScore: 64.0,
    analysisType: "skill_gap",
    matchedSkills: ["Git", "REST"],
    missingSkills: ["Docker", "Kubernetes"],
    bonusSkills: ["Kotlin"],
    fieldNotes: "Strong foundation in mobile engineering.",
    roadmap: [
      {
        week: "1-2",
        skill: "Docker",
        priority: "High",
        description: "Containerize services.",
        milestones: ["Write Dockerfile", "Run compose stack"],
      },
    ],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validProject(userId) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId,
    title: "E-Commerce Sales Intelligence Dashboard",
    summary: "Built end-to-end analytics pipeline with Python and SQL.",
    difficulty: "Intermediate",
    skillsDemonstrated: ["Python", "SQL"],
    technologies: ["PostgreSQL", "FastAPI"],
    repoOrDemoUrl: "https://github.com/example/sales-intel",
    targetCareer: "Data Engineer",
    status: "Completed",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validSavedRole(userId) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId,
    roleId: "ai_security_redteam",
    roleTitle: "AI Security & Red-Teaming Engineer",
    sector: "Cybersecurity & Defense",
    notes: "High priority target role",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validJobAnalysis(userId) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId,
    jobTitle: "Senior Backend Engineer",
    companyName: "Horizon Tech",
    alignmentScore: 68.0,
    matchedSkills: ["Python", "SQL"],
    missingSkills: ["Docker", "Kubernetes"],
    preferredSkills: ["Terraform"],
    experienceExpectation: "3+ years backend engineering",
    prepPlan: ["Learn Docker fundamentals", "Deploy microservice"],
    analysisKind: "job_description",
    summary: "Strong Python & SQL alignment; prioritize container orchestration.",
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write user profile", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
});

test("Authenticated user can create, read, and update their own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetCareer: "Data Engineer",
      lastReadinessScore: 72,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated user cannot read, list, or modify another user's profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      name: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Shadow update with ghost field or invalid tier on user profile is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set({ ...validProfile(ALICE_UID), isAdmin: true }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set({ ...validProfile(ALICE_UID), subscriptionTier: "ADMIN" }));
});

test("Authenticated user can create, list, and delete their own expeditions, projects, saved_roles, and job_analyses", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);

  const expRef = aliceDb.collection("users").doc(ALICE_UID).collection("expeditions").doc("exp_1");
  await assertSucceeds(expRef.set(validExpedition(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("expeditions").get());
  await assertSucceeds(expRef.delete());

  const projRef = aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1");
  await assertSucceeds(projRef.set(validProject(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertSucceeds(projRef.delete());

  const roleRef = aliceDb.collection("users").doc(ALICE_UID).collection("saved_roles").doc("ai_security_redteam");
  await assertSucceeds(roleRef.set(validSavedRole(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved_roles").get());
  await assertSucceeds(roleRef.delete());

  const jobRef = aliceDb.collection("users").doc(ALICE_UID).collection("job_analyses").doc("job_1");
  await assertSucceeds(jobRef.set(validJobAnalysis(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("job_analyses").get());
  await assertSucceeds(jobRef.delete());
});

test("Cross-user access to projects, saved_roles, and job_analyses is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").set(validProject(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved_roles").doc("role_1").set(validSavedRole(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("job_analyses").doc("job_1").set(validJobAnalysis(ALICE_UID)));

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_roles").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("job_analyses").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").delete());
});

test("Spoofed userId inside subcollection payloads is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("expeditions").doc("exp_bad").set(validExpedition(BOB_UID)));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_bad").set(validProject(BOB_UID)));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("job_analyses").doc("job_bad").set(validJobAnalysis(BOB_UID)));
});

function validApplication(userId) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId,
    jobTitle: "Senior Backend Engineer",
    companyName: "Horizon Tech",
    stage: "Targeting",
    alignmentScore: 78.0,
    notes: "Tailored bullet points for Go and PostgreSQL.",
    nextAction: "Submit referral application",
    linkedJobAnalysisId: "job_1",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Authenticated user can update verifiedSkills and onboardingCompleted within bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID),
      verifiedSkills: ["Python", "SQL"],
      onboardingCompleted: false,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      verifiedSkills: ["Python", "SQL", "Docker"],
      onboardingCompleted: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: "yes",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated user can CRUD their own applications; invalid stage, ghost field, and cross-user access rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const appRef = aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("app_1");
  await assertSucceeds(appRef.set(validApplication(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("applications").get());
  await assertSucceeds(
    appRef.update({
      stage: "Interview",
      notes: "System design screen scheduled",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    appRef.update({
      stage: "HiredImmediately",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("app_ghost").set({
      ...validApplication(ALICE_UID),
      salaryOffer: 999999,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("applications").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("applications").doc("app_1").delete());

  await assertSucceeds(appRef.delete());
});

test("User profile supports valid monetization entitlement and monthly usage fields and rejects sensitive or invalid fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID),
      entitlementPlan: "PRO_ANNUAL",
      hasCareerReportAccess: true,
      billingStatus: "ACTIVE",
      entitlementSource: "GOOGLE_PLAY",
      usagePeriodKey: "2026-11",
      careerAnalysesUsed: 2,
      aiAdvisorUsed: 4,
      jobAnalysesUsed: 1,
      weeklyCheckInOptIn: true,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      careerAnalysesUsed: 3,
      weeklyCheckInOptIn: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost sensitive financial fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bankAccount: "1234567890",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      upiId: "user@bank",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject invalid entitlement plan enum or negative quota
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      entitlementPlan: "LIFETIME_HACK",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      careerAnalysesUsed: -1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated user can CRUD their own progress_history and cross-user access fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const ts = new Date(Date.now() - 1000);
  const snapRef = aliceDb.collection("users").doc(ALICE_UID).collection("progress_history").doc("snap_1");

  await assertSucceeds(
    snapRef.set({
      userId: ALICE_UID,
      readinessScore: 68,
      targetCareer: "Machine Learning Engineer",
      skillsCount: 5,
      verifiedSkillsCount: 2,
      projectsCount: 1,
      completedStepsCount: 3,
      triggerEvent: "Verified Skill: Python",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("progress_history").get());

  // Cross-user rejected
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("progress_history").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("progress_history").doc("snap_1").delete());

  // Score out of bounds rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress_history").doc("snap_bad").set({
      userId: ALICE_UID,
      readinessScore: 150,
      targetCareer: "Machine Learning Engineer",
      skillsCount: 5,
      verifiedSkillsCount: 2,
      projectsCount: 1,
      completedStepsCount: 3,
      triggerEvent: "Invalid score",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(snapRef.delete());
});


