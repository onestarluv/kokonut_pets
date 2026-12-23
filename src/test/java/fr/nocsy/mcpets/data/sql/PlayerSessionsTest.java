package fr.nocsy.mcpets.data.sql;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerSessionsTest {

    private final UUID player = UUID.randomUUID();
    private final PlayerSessions a = new PlayerSessions("sessions", "server-a");
    private final PlayerSessions b = new PlayerSessions("sessions", "server-b");
    private Connection db;

    @BeforeEach
    void open() throws SQLException {
        db = DriverManager.getConnection("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        a.createTable(db);
    }

    @AfterEach
    void close() throws SQLException {
        db.close();
    }

    @Test
    void theNextServerWaitsUntilTheFirstReleases() throws SQLException {
        assertTrue(a.acquire(db, player, 0));
        assertFalse(b.acquire(db, player, 0));
        assertTrue(a.holds(db, player), "기다리는 동안에도 이전 서버는 저장할 수 있어야 한다");
        a.release(db, player);
        assertTrue(b.acquire(db, player, 250));
        assertFalse(a.holds(db, player));
    }

    @Test
    void aCrashedServerIsTakenOverAndItsLateSaveIsRefused() throws SQLException {
        assertTrue(a.acquire(db, player, 0));
        assertFalse(b.acquire(db, player, PlayerSessions.TAKE_OVER_MS - 1));
        assertTrue(b.acquire(db, player, PlayerSessions.TAKE_OVER_MS));
        assertFalse(a.holds(db, player));
        a.release(db, player);
        assertTrue(b.holds(db, player), "늦은 놓기가 새 서버의 것을 풀면 안 된다");
    }

    @Test
    void theSameServerCanReacquire() throws SQLException {
        assertTrue(a.acquire(db, player, 0));
        assertTrue(a.acquire(db, player, 0));
    }

    @Test
    void aPlayerNeverSeenHereIsNotHeld() throws SQLException {
        assertFalse(a.holds(db, player));
    }

    @Test
    void shutdownReleasesOnlyItsOwnPlayers() throws SQLException {
        UUID other = UUID.randomUUID();
        a.acquire(db, player, 0);
        b.acquire(db, other, 0);
        a.releaseAll(db);
        assertFalse(a.holds(db, player));
        assertTrue(b.holds(db, other));
    }
}
