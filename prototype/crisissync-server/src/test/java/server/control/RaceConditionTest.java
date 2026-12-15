package server.control;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.protocol.OperationType;
import common.protocol.UpdateEquipmentRequest;
import il.ac.braude.ocsfplus.client.EnhancedClient;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.protocol.ResponseStatus;
import org.junit.jupiter.api.Test;
import server.dao.DBConnection;
import server.dao.EquipmentDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * End-to-end Race Condition test against the real MySQL schema crisissync_proto:
 * 10 OCSF clients try to reserve item 101 (version 1) at the same instant.
 * Expected: exactly 1 OK, 9 CONFLICT, version in MySQL 1 -> 2, and every client gets the broadcast.
 *
 * Runs only when the environment variable DB_PASSWORD is set (skipped otherwise),
 * so the MySQL password is never written in the code.
 * Item 101 is reset to Available / station 1 / version 1 before and after the test.
 */
class RaceConditionTest {

    private static final int PORT = 5599;
    private static final int CLIENTS = 10;
    private static final int ITEM = 101;

    @Test
    void onlyOneClientWinsTheSameItem() throws Exception {
        String password = System.getenv("DB_PASSWORD");
        assumeTrue(password != null, "Set DB_PASSWORD to run the MySQL race test");
        String user = System.getenv().getOrDefault("DB_USER", "root");
        DBConnection db = new DBConnection(DBConnection.DEFAULT_HOST, user, password);
        resetItem(db);

        List<String> log = new ArrayList<>();
        CrisisSyncServer server = new CrisisSyncServer(PORT, new EquipmentDAO(db), new ServerEventListener() {
            public void clientConnected(String id, String ip, String host) { }
            public void clientDisconnected(String id, String reason) { }
            public synchronized void log(String line) { log.add(line); }
        });

        List<EnhancedClient> clients = new ArrayList<>();
        AtomicInteger broadcastsReceived = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(CLIENTS);
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();
        AtomicInteger other = new AtomicInteger();
        try {
            server.listen();
            Thread.sleep(150);
            for (int i = 0; i < CLIENTS; i++) {
                EnhancedClient c = new EnhancedClient("localhost", PORT);
                c.onPush(OperationType.EQUIPMENT_UPDATED, env -> broadcastsReceived.incrementAndGet());
                c.connect();
                clients.add(c);
            }

            CountDownLatch ready = new CountDownLatch(CLIENTS);
            CountDownLatch go = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(CLIENTS);
            for (int i = 0; i < CLIENTS; i++) {
                EnhancedClient c = clients.get(i);
                int station = 2 + i;
                pool.submit(() -> {
                    try {
                        ready.countDown();
                        go.await();
                        MessageEnvelope resp = c.sendRequestSync(OperationType.UPDATE_EQUIPMENT,
                                new UpdateEquipmentRequest(ITEM, EquipmentStatus.RESERVED, station, 1), 10);
                        if (resp.getStatus() == ResponseStatus.OK) ok.incrementAndGet();
                        else if (resp.getStatus() == ResponseStatus.CONFLICT) conflict.incrementAndGet();
                        else other.incrementAndGet();
                    } catch (Exception ex) {
                        other.incrementAndGet();
                    } finally {
                        done.countDown();
                    }
                });
            }
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            go.countDown();
            assertTrue(done.await(20, TimeUnit.SECONDS), "all requests must finish");
            Thread.sleep(300); // let the broadcast arrive

            Equipment saved = new EquipmentDAO(db).findById(ITEM).orElseThrow();
            log.forEach(System.out::println);
            System.out.println("RESULT: OK=" + ok + " CONFLICT=" + conflict + " OTHER=" + other
                    + " broadcastsReceived=" + broadcastsReceived + " finalVersion=" + saved.version());

            assertEquals(0, other.get(), "no unexpected errors");
            assertEquals(1, ok.get(), "RACE CONDITION: exactly one winner expected");
            assertEquals(CLIENTS - 1, conflict.get(), "all other clients must get CONFLICT");
            assertEquals(EquipmentStatus.RESERVED, saved.status());
            assertEquals(2, saved.version(), "version must go 1 -> 2 exactly once");
            assertEquals(CLIENTS, broadcastsReceived.get(), "every client must receive the live update");
        } finally {
            pool.shutdownNow();
            clients.forEach(EnhancedClient::disconnect);
            server.close();
            resetItem(db);
        }
    }

    private static void resetItem(DBConnection db) throws Exception {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE Equipment SET status = 'Available', current_station_id = 1, "
                             + "last_status_update = NOW(), version = 1 WHERE equipment_id = ?")) {
            ps.setInt(1, ITEM);
            ps.executeUpdate();
        }
    }
}
