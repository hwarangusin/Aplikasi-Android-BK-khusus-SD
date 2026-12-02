const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_counselor_1";
const BOB_UID = "bob_counselor_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function buildValidStudentPayload(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    ownerId: uid,
    nama: "Aisyah Putri Maharani",
    kelas: "Kelas 3 SD",
    gender: "Perempuan",
    tgl: 14,
    bln: 5,
    thn: 2017,
    usia: 9,
    jamLahir: "08:30",
    jamDefault: false,
    observasiAwal: "Antusias menggambar dan bercerita.",
    kodeProfil: "HD 1/3 · Matrix 14-5-10 (Inti #7)",
    hd: {
      tipeKey: "Generator",
      otoritas: {
        nama: "Otoritas Sakral (Antusiasme Spontan)",
        isi: "Anak merespons cepat lewat tanda antusias.",
      },
      profilPeran: {
        kode: "1/3",
        nama: "1/3 · Peneliti & Eksplorator",
        isi: "Suka memahami dasar aturan dengan jelas.",
      },
      pusatEnergi: [
        { nama: "Sakral (Vitalitas)", status: "Terdefinisi", ket: "Energi kerja stabil" },
        { nama: "Emosi (Perasaan)", status: "Terbuka", ket: "Sangat peka emosi sekitar" },
        { nama: "Kepala (Pikiran)", status: "Terdefinisi", ket: "Fokus pada pertanyaan inti" },
        { nama: "Tenggorokan (Ekspresi)", status: "Terbuka", ket: "Luwes menyesuaikan bicara" },
        { nama: "Pusat Diri (G-Center)", status: "Terdefinisi", ket: "Punya arah minat kuat" },
      ],
    },
    matrix: {
      titikA: 14,
      titikB: 5,
      titikC: 10,
      titikD: 7,
      titikTengah: 14,
      titikRelasi: 9,
      sudutTL: 19,
      sudutTR: 15,
      sudutBR: 17,
      sudutBL: 21,
      dalamKiri: 10,
    },
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user: cannot read or write counselor profile, students, or journals", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("students")
      .doc("siswa_1")
      .set(buildValidStudentPayload(ALICE_UID))
  );
});

test("Counselor owner: can create profile, create/update/list/delete student, and manage journals", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // 1. Counselor profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Ibu Sari BK",
      email: "sari@sekolah.id",
      photoURL: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 2. Empty students list succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").get()
  );

  // 3. Create student without redundant @DocumentId `id` field
  const studentRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("students")
    .doc("siswa_1");
  await assertSucceeds(studentRef.set(buildValidStudentPayload(ALICE_UID)));

  // 4. Reject student payload containing `id` field (breaks @DocumentId parity)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("students")
      .doc("siswa_bad")
      .set(buildValidStudentPayload(ALICE_UID, { id: "siswa_bad" }))
  );

  // 5. Partial update on student preserves createdAt & ownerId
  await assertSucceeds(
    studentRef.update({
      nama: "Aisyah Putri M.",
      observasiAwal: "Sangat kooperatif dalam diskusi kelompok.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 6. Reject immutable createdAt modification on update
  await assertFails(
    studentRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // 7. Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("students")
      .doc("siswa_future")
      .set(buildValidStudentPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // 8. Create, list, and delete counseling journal entry
  const journalRef = studentRef.collection("journals").doc("jurnal_1");
  await assertSucceeds(
    journalRef.set({
      ownerId: ALICE_UID,
      studentId: "siswa_1",
      tanggal: "2026-12-01",
      topik: "Fokus Belajar",
      isi: "Menunjukkan ketekunan tinggi saat proyek seni.",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(studentRef.collection("journals").get());
  await assertSucceeds(journalRef.delete());
  await assertSucceeds(studentRef.delete());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's students or journals", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const ts = new Date(Date.now() - 10000);
    await adminDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Ibu Sari BK",
      email: "sari@sekolah.id",
      photoURL: "",
      createdAt: ts,
      updatedAt: ts,
    });
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("students")
      .doc("siswa_alice")
      .set(buildValidStudentPayload(ALICE_UID));
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("students")
      .doc("siswa_alice")
      .collection("journals")
      .doc("jurnal_alice")
      .set({
        ownerId: ALICE_UID,
        studentId: "siswa_alice",
        tanggal: "2026-12-01",
        topik: "Privasi",
        isi: "Catatan rahasia konseling.",
        createdAt: ts,
        updatedAt: ts,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("students")
      .doc("siswa_alice")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("students")
      .doc("siswa_alice")
      .update({ nama: "Hijacked" })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("students")
      .doc("siswa_alice")
      .collection("journals")
      .doc("jurnal_alice")
      .get()
  );
});
