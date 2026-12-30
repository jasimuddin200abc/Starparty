const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_bd_123";
const BOB_UID = "bob_us_456";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowMinus(ms = 2000) {
  return new Date(Date.now() - ms);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write users or boards", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("boards").where("active", "==", true).get());
  await assertFails(
    db.collection("boards").doc("board_1").set({
      hostUid: ALICE_UID,
      hostName: "Alice",
      hostInitials: "AL",
      hostLevel: 1,
      hostColorHex: "#14C99E",
      roomCode: "100101",
      title: "Unauthorized Board",
      category: "Party",
      countryCode: "BD",
      countryName: "Bangladesh",
      active: true,
      pkActive: false,
      viewerCount: 1,
      createdAt: nowMinus(),
      updatedAt: nowMinus(),
    })
  );
});

test("User profile: owner can create/update own doc; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowMinus(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Jasim",
      countryCode: "BD",
      countryName: "Bangladesh",
      level: 1,
      coins: 285600,
      equippedFrame: "GOLDEN_CROWN",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      countryCode: "SG",
      countryName: "Singapore",
      updatedAt: nowMinus(1000),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hack", updatedAt: nowMinus(500) }));

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowMinus(500),
    })
  );
});

test("Boards: creator opens live board with country, filtered list succeeds, unfiltered fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowMinus(5000);

  await assertSucceeds(
    aliceDb.collection("boards").doc("bd_board_1").set({
      hostUid: ALICE_UID,
      hostName: "Jasim",
      hostInitials: "JA",
      hostLevel: 12,
      hostColorHex: "#14C99E",
      roomCode: "884422",
      title: "Dhaka Night Adda",
      category: "Party",
      countryCode: "BD",
      countryName: "Bangladesh",
      active: true,
      pkActive: false,
      viewerCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Matching Kotlin queries: active == true and active == true + countryCode == "BD"
  await assertSucceeds(bobDb.collection("boards").where("active", "==", true).get());
  await assertSucceeds(bobDb.collection("boards").where("active", "==", true).where("countryCode", "==", "BD").get());

  // Unfiltered query must fail
  await assertFails(bobDb.collection("boards").get());

  // Reject invalid country code
  await assertFails(
    aliceDb.collection("boards").doc("bad_country").set({
      hostUid: ALICE_UID,
      hostName: "Jasim",
      hostInitials: "JA",
      hostLevel: 12,
      hostColorHex: "#14C99E",
      roomCode: "884423",
      title: "Bad Country",
      category: "Party",
      countryCode: "bangladesh",
      countryName: "Bangladesh",
      active: true,
      pkActive: false,
      viewerCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Non-host can update viewerCount only; cannot close/hijack board
  await assertSucceeds(
    bobDb.collection("boards").doc("bd_board_1").update({
      viewerCount: 2,
      updatedAt: nowMinus(1000),
    })
  );
  await assertFails(
    bobDb.collection("boards").doc("bd_board_1").update({
      active: false,
      updatedAt: nowMinus(1000),
    })
  );
  await assertFails(bobDb.collection("boards").doc("bd_board_1").delete());

  // Host can close & delete own board
  await assertSucceeds(
    aliceDb.collection("boards").doc("bd_board_1").update({
      active: false,
      updatedAt: nowMinus(800),
    })
  );
  await assertSucceeds(aliceDb.collection("boards").doc("bd_board_1").delete());
});

test("Board messages: authenticated member can post & list with boardActive filter", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowMinus(5000);

  await assertSucceeds(
    aliceDb.collection("boards").doc("bd_board_msg").set({
      hostUid: ALICE_UID,
      hostName: "Jasim",
      hostInitials: "JA",
      hostLevel: 12,
      hostColorHex: "#14C99E",
      roomCode: "112233",
      title: "Global Voice Lounge",
      category: "Chill",
      countryCode: "US",
      countryName: "United States",
      active: true,
      pkActive: false,
      viewerCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bobDb.collection("boards").doc("bd_board_msg").collection("messages").doc("msg_1").set({
      boardId: "bd_board_msg",
      boardActive: true,
      senderUid: BOB_UID,
      senderName: "Bob",
      senderInitials: "BO",
      senderLevel: 5,
      countryCode: "US",
      text: "Hello from New York!",
      kind: "CHAT",
      createdAt: nowMinus(1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("boards").doc("bd_board_msg").collection("messages").where("boardActive", "==", true).get()
  );

  // Reject spoofing another senderUid
  await assertFails(
    bobDb.collection("boards").doc("bd_board_msg").collection("messages").doc("msg_spoof").set({
      boardId: "bd_board_msg",
      boardActive: true,
      senderUid: ALICE_UID,
      senderName: "Alice",
      senderInitials: "AL",
      senderLevel: 12,
      countryCode: "BD",
      text: "Spoofed!",
      kind: "CHAT",
      createdAt: nowMinus(1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("boards").doc("bd_board_msg").collection("messages").doc("msg_future").set({
      boardId: "bd_board_msg",
      boardActive: true,
      senderUid: BOB_UID,
      senderName: "Bob",
      senderInitials: "BO",
      senderLevel: 5,
      countryCode: "US",
      text: "From future!",
      kind: "CHAT",
      createdAt: new Date(Date.now() + 60000),
    })
  );
});
