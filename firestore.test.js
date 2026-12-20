const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validLessonDoc(uid, lessonId, now = new Date()) {
  return {
    userId: uid,
    lessonId,
    subjectId: "math",
    isCompleted: true,
    isBookmarked: false,
    userNote: "نکته کلیدی فصل",
    masteryPercent: 85,
    createdAt: now,
    updatedAt: now,
  };
}

function validFlashcardDoc(uid, cardId, now = new Date()) {
  return {
    userId: uid,
    cardId,
    subjectId: "math",
    leitnerBox: 2,
    reviewCount: 1,
    createdAt: now,
    updatedAt: now,
  };
}

function validTaskDoc(uid, now = new Date(), overrides = {}) {
  return {
    userId: uid,
    title: "مطالعه درس اول ریاضی از منفی صفر",
    subjectId: "math",
    stageTag: "گام ۱: شروع از منفی صفر",
    durationMinutes: 35,
    isCompleted: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validExamDoc(uid, now = new Date(), overrides = {}) {
  return {
    userId: uid,
    subjectId: "arooz",
    subjectTitle: "عروض و قافیه",
    correctCount: 8,
    totalCount: 10,
    scorePercent: 80,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Global deny & unauthenticated users: blocked across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const collections = ["lesson_progress", "flashcards", "study_tasks", "exam_results"];

  for (const col of collections) {
    await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection(col).get());
    await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection(col).doc("doc_1").get());
  }

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_1").set(validTaskDoc(ALICE_UID))
  );

  // Unspecified root paths are denied even for authenticated users
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("public_notes").doc("doc_1").get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set({ displayName: "Alice" }));
});

test("Owner CRUD across all 4 subcollections succeeds with valid data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const t0 = new Date(Date.now() - 5000);
  const t1 = new Date(Date.now() - 1000);

  // 1. study_tasks
  const taskRef = aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_1");
  await assertSucceeds(taskRef.set(validTaskDoc(ALICE_UID, t0)));
  await assertSucceeds(taskRef.get());
  await assertSucceeds(taskRef.update({ isCompleted: true, updatedAt: t1 }));
  await assertSucceeds(taskRef.delete());

  // 2. lesson_progress
  const lessonRef = aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("math_01");
  await assertSucceeds(lessonRef.set(validLessonDoc(ALICE_UID, "math_01", t0)));
  await assertSucceeds(lessonRef.get());
  await assertSucceeds(lessonRef.update({ isBookmarked: true, masteryPercent: 95, updatedAt: t1 }));
  await assertSucceeds(lessonRef.delete());

  // 3. flashcards
  const cardRef = aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_math_1");
  await assertSucceeds(cardRef.set(validFlashcardDoc(ALICE_UID, "fc_math_1", t0)));
  await assertSucceeds(cardRef.get());
  await assertSucceeds(cardRef.update({ leitnerBox: 3, reviewCount: 2, updatedAt: t1 }));
  await assertSucceeds(cardRef.delete());

  // 4. exam_results
  const examRef = aliceDb.collection("users").doc(ALICE_UID).collection("exam_results").doc("exam_1");
  await assertSucceeds(examRef.set(validExamDoc(ALICE_UID, t0)));
  await assertSucceeds(examRef.get());
  await assertSucceeds(examRef.update({ correctCount: 9, scorePercent: 90, updatedAt: t1 }));
  await assertSucceeds(examRef.delete());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's data in any subcollection", async () => {
  const t0 = new Date(Date.now() - 5000);
  const t1 = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_1").set(validTaskDoc(ALICE_UID, t0));
    await db.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("math_01").set(validLessonDoc(ALICE_UID, "math_01", t0));
    await db.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_math_1").set(validFlashcardDoc(ALICE_UID, "fc_math_1", t0));
    await db.collection("users").doc(ALICE_UID).collection("exam_results").doc("exam_1").set(validExamDoc(ALICE_UID, t0));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const colToDoc = [
    ["study_tasks", "task_1", validTaskDoc(BOB_UID, t1)],
    ["lesson_progress", "math_01", validLessonDoc(BOB_UID, "math_01", t1)],
    ["flashcards", "fc_math_1", validFlashcardDoc(BOB_UID, "fc_math_1", t1)],
    ["exam_results", "exam_1", validExamDoc(BOB_UID, t1)],
  ];

  for (const [col, docId, payload] of colToDoc) {
    const colRef = bobDb.collection("users").doc(ALICE_UID).collection(col);
    await assertFails(colRef.doc(docId).get());
    await assertFails(colRef.get());
    await assertFails(colRef.doc("new_doc").set(payload));
    await assertFails(colRef.doc(docId).update({ updatedAt: t1 }));
    await assertFails(colRef.doc(docId).delete());
  }
});

test("Identity & schema guards: rejects spoofing, shadow fields, bad IDs, future timestamps, and invalid ranges", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const future = new Date(Date.now() + 60 * 60 * 1000);

  // Spoofed userId inside body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_spoof").set(validTaskDoc(BOB_UID, now))
  );

  // Path lessonId mismatch with payload lessonId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("math_01").set(validLessonDoc(ALICE_UID, "math_02", now))
  );

  // Path cardId mismatch with payload cardId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").set(validFlashcardDoc(ALICE_UID, "fc_2", now))
  );

  // Invalid document ID characters
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task$bad").set(validTaskDoc(ALICE_UID, now))
  );

  // Future timestamp (> request.time)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_future").set(validTaskDoc(ALICE_UID, future))
  );

  // Shadow field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_shadow").set({
      ...validTaskDoc(ALICE_UID, now),
      isAdmin: true,
    })
  );

  // Out-of-range flashcard leitnerBox (99 > 5)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_bad").set({
      ...validFlashcardDoc(ALICE_UID, "fc_bad", now),
      leitnerBox: 99,
    })
  );

  // Exam correctCount > totalCount
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_results").doc("exam_bad").set(
      validExamDoc(ALICE_UID, now, { correctCount: 12, totalCount: 10 })
    )
  );
});

test("Immutability & monotonic update guards prevent regression or tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const t0 = new Date(Date.now() - 10000);
  const tOlder = new Date(Date.now() - 20000);
  const tNewer = new Date(Date.now() - 1000);

  const taskRef = aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks").doc("task_1");
  await assertSucceeds(taskRef.set(validTaskDoc(ALICE_UID, t0)));

  // Immutable createdAt
  await assertFails(taskRef.update({ createdAt: tNewer, updatedAt: tNewer }));
  // Backward updatedAt
  await assertFails(taskRef.update({ isCompleted: true, updatedAt: tOlder }));

  // Flashcard reviewCount cannot decrease
  const cardRef = aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1");
  await assertSucceeds(cardRef.set(validFlashcardDoc(ALICE_UID, "fc_1", t0)));
  await assertFails(cardRef.update({ reviewCount: 0, updatedAt: tNewer }));

  // Exam result subjectId & totalCount are immutable on update
  const examRef = aliceDb.collection("users").doc(ALICE_UID).collection("exam_results").doc("exam_1");
  await assertSucceeds(examRef.set(validExamDoc(ALICE_UID, t0)));
  await assertFails(examRef.update({ subjectId: "farsi", updatedAt: tNewer }));
  await assertFails(examRef.update({ totalCount: 20, updatedAt: tNewer }));
});

test("Batch writes, bounded queries, filtered indexed queries, and cursor pagination succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const baseMs = Date.now() - 30000;

  // Batched seed (like seedInitialCloudRoadmapIfNeeded & batchSaveLessonProgress)
  const batch = aliceDb.batch();
  const tasksCol = aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks");
  for (let i = 0; i < 6; i++) {
    const ts = new Date(baseMs + i * 1000);
    batch.set(
      tasksCol.doc(`task_${i}`),
      validTaskDoc(ALICE_UID, ts, {
        title: `تکلیف ${i}`,
        subjectId: i % 2 === 0 ? "math" : "arooz",
        isCompleted: i < 2,
      })
    );
  }
  await assertSucceeds(batch.commit());

  // Bounded & composite-ordered query + cursor pagination
  const page1 = await assertSucceeds(
    tasksCol.orderBy("isCompleted", "asc").orderBy("createdAt", "desc").limit(3).get()
  );
  assert.equal(page1.docs.length, 3);
  const lastCursor = page1.docs[page1.docs.length - 1];
  const page2 = await assertSucceeds(
    tasksCol.orderBy("isCompleted", "asc").orderBy("createdAt", "desc").startAfter(lastCursor).limit(3).get()
  );
  assert.equal(page2.docs.length, 3);

  // Filtered indexed query on study_tasks
  const filteredTasks = await assertSucceeds(
    tasksCol.where("isCompleted", "==", false).orderBy("createdAt", "desc").limit(10).get()
  );
  assert.equal(filteredTasks.docs.length, 4);

  // Lesson progress filtered query (bookmarked + subject)
  const lessonsCol = aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress");
  const lessonBatch = aliceDb.batch();
  lessonBatch.set(lessonsCol.doc("math_01"), {
    ...validLessonDoc(ALICE_UID, "math_01", new Date(baseMs + 1000)),
    isBookmarked: true,
  });
  lessonBatch.set(lessonsCol.doc("math_02"), {
    ...validLessonDoc(ALICE_UID, "math_02", new Date(baseMs + 2000)),
    isBookmarked: false,
  });
  await assertSucceeds(lessonBatch.commit());

  const bookmarked = await assertSucceeds(
    lessonsCol.where("isBookmarked", "==", true).orderBy("updatedAt", "desc").limit(20).get()
  );
  assert.equal(bookmarked.docs.length, 1);

  // Flashcards indexed query by subject + leitnerBox
  const cardsCol = aliceDb.collection("users").doc(ALICE_UID).collection("flashcards");
  await assertSucceeds(cardsCol.doc("fc_1").set(validFlashcardDoc(ALICE_UID, "fc_1", new Date(baseMs + 1000))));
  const subjectCards = await assertSucceeds(
    cardsCol.where("subjectId", "==", "math").orderBy("leitnerBox", "asc").limit(20).get()
  );
  assert.equal(subjectCards.docs.length, 1);

  // Exam results indexed query by subject + createdAt
  const examsCol = aliceDb.collection("users").doc(ALICE_UID).collection("exam_results");
  await assertSucceeds(examsCol.doc("exam_1").set(validExamDoc(ALICE_UID, new Date(baseMs + 1000))));
  const subjectExams = await assertSucceeds(
    examsCol.where("subjectId", "==", "arooz").orderBy("createdAt", "desc").limit(20).get()
  );
  assert.equal(subjectExams.docs.length, 1);

  // Completed lesson recency indexed query
  const completedLessons = await assertSucceeds(
    lessonsCol.where("isCompleted", "==", true).orderBy("updatedAt", "desc").limit(20).get()
  );
  assert.equal(completedLessons.docs.length, 2);

  // Subject-filtered study tasks ordered by completion then recency
  const mathTasks = await assertSucceeds(
    tasksCol.where("subjectId", "==", "math").orderBy("isCompleted", "asc").orderBy("createdAt", "desc").limit(10).get()
  );
  assert.equal(mathTasks.docs.length, 3);
});

test("Hardened guards: rejects whitespace strings, malformed subjectId, forged scorePercent, and oversized list limits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const tasksCol = aliceDb.collection("users").doc(ALICE_UID).collection("study_tasks");
  const examsCol = aliceDb.collection("users").doc(ALICE_UID).collection("exam_results");

  // Whitespace-only title & stageTag
  await assertFails(tasksCol.doc("t_ws1").set(validTaskDoc(ALICE_UID, now, { title: "   " })));
  await assertFails(tasksCol.doc("t_ws2").set(validTaskDoc(ALICE_UID, now, { stageTag: "   " })));

  // Malformed subjectId
  await assertFails(tasksCol.doc("t_bad_sub").set(validTaskDoc(ALICE_UID, now, { subjectId: "math bad!" })));

  // Forged scorePercent inconsistent with correctCount / totalCount
  await assertFails(
    examsCol.doc("exam_forged").set(validExamDoc(ALICE_UID, now, { correctCount: 2, totalCount: 10, scorePercent: 95 }))
  );
  // Valid integer-division scorePercent (7 * 100 / 12 = 58)
  await assertSucceeds(
    examsCol.doc("exam_valid_div").set(validExamDoc(ALICE_UID, now, { correctCount: 7, totalCount: 12, scorePercent: 58 }))
  );

  // Lookahead max limit (201) succeeds; oversized limit (500) is denied
  await assertSucceeds(tasksCol.limit(201).get());
  await assertFails(tasksCol.limit(500).get());
});

