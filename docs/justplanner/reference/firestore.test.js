const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_1406";
const BOB_UID = "bob_9999";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("topic_progress").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("daily_tasks").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quiz_results")
      .doc("q1")
      .set({
        subjectId: "arabic_zero",
        subjectTitle: "عربی",
        mode: "konkoor",
        correctCount: 5,
        wrongCount: 1,
        unansweredCount: 0,
        totalQuestions: 6,
        percentage: 77.8,
        createdAt: now,
      })
  );
});

test("UserProfile: owner can create and update preferences or stats; shadow fields and cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "داوطلب فرهنگیان",
      targetMajor: "دانشگاه فرهنگیان ۱۴۰۶ - علوم انسانی",
      eveningStartHour: 17,
      dailyGoalMinutes: 240,
      totalStudyMinutes: 0,
      streakDays: 1,
      lastStudyDate: "2026-12-01",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Action: update study preferences
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      eveningStartHour: 16,
      dailyGoalMinutes: 300,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: update study minutes and streak
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalStudyMinutes: 45,
      streakDays: 2,
      lastStudyDate: "2026-12-02",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (shadow update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 180,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user read & write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 60,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("TopicProgress: 3-round tracking create, toggle rounds, list, and reject ID field or cross-user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topic_progress")
      .doc("arabic_14_sigha")
      .set({
        topicId: "arabic_14_sigha",
        subjectId: "arabic",
        round1Done: true,
        round2Done: false,
        round3Done: false,
        masteryLevel: 1,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Partial update toggling round 2
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topic_progress")
      .doc("arabic_14_sigha")
      .update({
        round2Done: true,
        masteryLevel: 2,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // List subcollection succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topic_progress").get()
  );

  // Reject extra `id` field (conflicts with @DocumentId)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topic_progress")
      .doc("math_fractions")
      .set({
        id: "math_fractions",
        topicId: "math_fractions",
        subjectId: "math",
        round1Done: true,
        round2Done: false,
        round3Done: false,
        masteryLevel: 1,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topic_progress")
      .doc("arabic_14_sigha")
      .update({
        createdAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject cross-user list
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("topic_progress").get()
  );
});

test("DailyStudyTask: create, toggle completion, edit, and reject invalid category", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("daily_tasks")
      .doc("task_walk_1")
      .set({
        title: "ریاضی و آمار دهم — فصل ۱: معادله درجه دوم",
        timeSlot: "۱۷:۰۰ تا ۱۷:۴۵",
        subjectId: "math_zero",
        category: "zero_bootcamp",
        durationMinutes: 45,
        dateKey: "2026-12-01",
        completed: false,
        studyStatus: "not_read",
        testsTarget: 10,
        testsDone: 0,
        analysisMinutes: 15,
        breakMinutes: 15,
        notifyEnabled: true,
        detailPlan: "مطالعه + تست آموزشی + تحلیل",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("daily_tasks")
      .doc("task_walk_1")
      .update({
        timeSlot: "۱۷:۳۰ تا ۱۸:۳۰",
        durationMinutes: 60,
        studyStatus: "partial",
        completed: false,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("daily_tasks")
      .doc("task_walk_1")
      .update({
        completed: true,
        studyStatus: "done",
        testsDone: 10,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("daily_tasks")
      .where("dateKey", "==", "2026-12-01")
      .get()
  );

  // Invalid category rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("daily_tasks")
      .doc("task_bad")
      .set({
        title: "نامعتبر",
        timeSlot: "۱۷:۰۰",
        subjectId: "math",
        category: "invalid_cat",
        durationMinutes: 30,
        dateKey: "2026-12-01",
        completed: false,
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("QuizResult & StudySession: append-only create & list succeed; update denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quiz_results")
      .doc("quiz_1")
      .set({
        subjectId: "farhangian_hoosh",
        subjectTitle: "هوش و استعداد معلمی",
        mode: "konkoor",
        correctCount: 4,
        wrongCount: 1,
        unansweredCount: 0,
        totalQuestions: 5,
        percentage: 73.3,
        createdAt: created,
      })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quiz_results")
      .doc("quiz_1")
      .update({ percentage: 100.0 })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_sessions")
      .doc("sess_1")
      .set({
        subjectId: "math",
        subjectTitle: "ریاضی و آمار از صفر",
        durationMinutes: 45,
        dateKey: "2026-12-01",
        createdAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_sessions").get()
  );
});
