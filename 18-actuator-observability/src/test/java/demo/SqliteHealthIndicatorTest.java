package demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SqliteHealthIndicatorTest {

    private ResultSet intResult(int value) throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        ResultSetMetaData md = mock(ResultSetMetaData.class);
        when(md.getColumnCount()).thenReturn(1);
        when(rs.getMetaData()).thenReturn(md);
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt(1)).thenReturn(value);
        return rs;
    }

    @Test
    void upWhenQueriesSucceed() throws Exception {
        DataSource ds = mock(DataSource.class);
        Connection con = mock(Connection.class);
        Statement st = mock(Statement.class);
        when(ds.getConnection()).thenReturn(con);
        when(con.createStatement()).thenReturn(st);
        when(st.executeQuery("select 1")).thenReturn(intResult(1));
        when(st.executeQuery("select count(*) from note")).thenReturn(intResult(7));

        Health h = new SqliteHealthIndicator(ds).health();

        assertThat(h.getStatus()).isEqualTo(Status.UP);
        assertThat(h.getDetails()).containsEntry("select1", 1).containsEntry("notes", 7);
    }

    @Test
    void downWhenConnectionFails() throws Exception {
        DataSource ds = mock(DataSource.class);
        when(ds.getConnection()).thenThrow(new SQLException("boom"));

        Health h = new SqliteHealthIndicator(ds).health();

        assertThat(h.getStatus()).isEqualTo(Status.DOWN);
        assertThat(h.getDetails()).containsKey("error");
    }

    @Test
    void downWhenStatementFails() throws Exception {
        DataSource ds = mock(DataSource.class);
        Connection con = mock(Connection.class);
        Statement st = mock(Statement.class);
        when(ds.getConnection()).thenReturn(con);
        when(con.createStatement()).thenReturn(st);
        when(st.executeQuery(anyString())).thenThrow(new SQLException("no such table"));

        assertThat(new SqliteHealthIndicator(ds).health().getStatus()).isEqualTo(Status.DOWN);
    }
}
