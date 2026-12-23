package fr.nocsy.mcpets.data.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * 에고버스: 플레이어 펫 데이터(가방 포함)를 지금 어느 서버가 쓰고 있는지 DB 한 줄로 기록한다.
 *
 * <p>서버를 옮기면 새 서버의 접속이 이전 서버의 퇴장 저장보다 먼저 일어난다. 새 서버는 이전 서버가 마지막 저장을 끝내고
 * 놓아줄 때까지({@link #release}) 읽지 않고 기다린다. 이전 서버가 꺼져 놓아주지 못했으면 {@link #TAKE_OVER_MS} 뒤에
 * 넘겨받고, 그 뒤 이전 서버의 늦은 저장은 {@link #holds} 검사에서 버려진다.
 *
 * <p>모든 메서드는 자동 커밋을 끈 연결에서 부르고, 커밋은 부른 쪽이 한다.
 */
final class PlayerSessions {

    /** 다른 서버가 놓아주기를 기다리는 최대 시간. */
    static final long TAKE_OVER_MS = 10_000L;

    private final String table;
    /** 이 서버가 켜질 때마다 새로 만드는 값. 서버 이름과 달리 설정이 겹쳐도 구분된다. */
    private final String token;

    PlayerSessions(final String table, final String token) {
        this.table = table;
        this.token = token;
    }

    /** 비어 있거나 이미 내 것이면 가져가고, 다른 서버 것이면 충분히 기다린 뒤에만 넘겨받는다. */
    static boolean mayTake(final String current, final String mine, final long waitedMs) {
        return current == null || current.isEmpty() || current.equals(mine) || waitedMs >= TAKE_OVER_MS;
    }

    void createTable(final Connection connection) throws SQLException {
        try (PreparedStatement s = connection.prepareStatement("CREATE TABLE IF NOT EXISTS " + table
                + " (uuid VARCHAR(36) NOT NULL, token VARCHAR(36) NOT NULL, PRIMARY KEY (uuid))")) {
            s.executeUpdate();
        }
    }

    /** 가져왔으면 true, 아직 다른 서버가 쓰는 중이면 false. */
    boolean acquire(final Connection connection, final UUID player, final long waitedMs) throws SQLException {
        try (PreparedStatement s = connection.prepareStatement("INSERT IGNORE INTO " + table + " (uuid, token) VALUES (?, '')")) {
            s.setString(1, player.toString());
            s.executeUpdate();
        }
        if (!mayTake(lock(connection, player), token, waitedMs)) return false;
        try (PreparedStatement s = connection.prepareStatement("UPDATE " + table + " SET token=? WHERE uuid=?")) {
            s.setString(1, token);
            s.setString(2, player.toString());
            s.executeUpdate();
        }
        return true;
    }

    /** 이 서버가 아직 쓰는 중인지. 커밋할 때까지 다른 서버가 가져가지 못하게 줄을 잠근다. */
    boolean holds(final Connection connection, final UUID player) throws SQLException {
        return token.equals(lock(connection, player));
    }

    void release(final Connection connection, final UUID player) throws SQLException {
        try (PreparedStatement s = connection.prepareStatement("UPDATE " + table + " SET token='' WHERE uuid=? AND token=?")) {
            s.setString(1, player.toString());
            s.setString(2, token);
            s.executeUpdate();
        }
    }

    /** 서버 종료: 이 서버가 쥔 것을 모두 놓는다. */
    void releaseAll(final Connection connection) throws SQLException {
        try (PreparedStatement s = connection.prepareStatement("UPDATE " + table + " SET token='' WHERE token=?")) {
            s.setString(1, token);
            s.executeUpdate();
        }
    }

    private String lock(final Connection connection, final UUID player) throws SQLException {
        try (PreparedStatement s = connection.prepareStatement("SELECT token FROM " + table + " WHERE uuid=? FOR UPDATE")) {
            s.setString(1, player.toString());
            try (ResultSet rs = s.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }
}
