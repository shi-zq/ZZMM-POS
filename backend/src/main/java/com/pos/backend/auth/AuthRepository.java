package com.pos.backend.auth;

import com.pos.backend.Records.AccountProfile;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Repository;

@Repository
public class AuthRepository {
    private final JdbcTemplate jdbc;

    public AuthRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<AccountProfile> findByUsername(String username) {
        String sql = """
                SELECT id, username, role
                FROM public.pos_account
                WHERE username = ?
                """;
        SqlRowSet rows = jdbc.queryForRowSet(sql, username);

        if (rows.next()) {
            AccountProfile account = readAccount(rows);
            return Optional.of(account);
        }
        return Optional.empty();
    }

    private AccountProfile readAccount(SqlRowSet row) {
        long id = row.getLong("id");
        String username = row.getString("username");
        String role = row.getString("role");
        return new AccountProfile(id, username, role);
    }

    public boolean insertEmployee(String username) {
        String sql = """
                INSERT INTO public.pos_account (username, role)
                VALUES (?, 'EMPLOYEE')
                ON CONFLICT (username) DO NOTHING
                """;
        return jdbc.update(sql, username) == 1;
    }

}
