package com.hcl.training.assignment10.repository;

import com.hcl.training.assignment10.model.Registration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public final class JdbcRegistrationRepository implements RegistrationRepository {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS registrations (
                email VARCHAR(320) PRIMARY KEY,
                name VARCHAR(200) NOT NULL
            )
            """;
    private static final String INSERT_REGISTRATION =
            "INSERT INTO registrations (email, name) VALUES (?, ?)";

    private final DataSource dataSource;

    public JdbcRegistrationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Registration registration) {
        try (Connection connection = dataSource.getConnection();
             Statement createTable = connection.createStatement()) {
            createTable.execute(CREATE_TABLE);
            try (PreparedStatement insert = connection.prepareStatement(INSERT_REGISTRATION)) {
                insert.setString(1, registration.getEmail());
                insert.setString(2, registration.getName());
                insert.executeUpdate();
            }
        } catch (SQLException exception) {
            throw new RegistrationPersistenceException("Could not save registration", exception);
        }
    }
}
