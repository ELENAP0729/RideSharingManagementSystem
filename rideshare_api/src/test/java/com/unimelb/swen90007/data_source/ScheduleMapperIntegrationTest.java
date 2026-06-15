package com.unimelb.swen90007.data_source;
import com.unimelb.swen90007.domain.schedules.Schedule;
import com.unimelb.swen90007.domain.schedules.TimeBlock;
import org.junit.jupiter.api.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;


import static org.junit.jupiter.api.Assertions.*;

public class ScheduleMapperIntegrationTest {

    private static ConnectionProvider connectionProvider;
    private ScheduleMapper scheduleMapper;

    @BeforeAll
    static void setupDatabase() {

        // Adjust these system props or set in Maven Surefire plugin config
        String url = System.getProperty("jdbc.url", "jdbc:postgresql://localhost:5432/rideshare");
        String username = System.getProperty("jdbc.username", "rideshare_owner");
        String password = System.getProperty("jdbc.password", "123sql");
        ScheduleMapper.SetTargetSchema("test_app");
        connectionProvider = new ConnectionProvider(url, username, password);
        connectionProvider.init();
    }

    @BeforeEach
    void setUp() throws SQLException {
        scheduleMapper = new ScheduleMapper(connectionProvider);

        try (Connection conn = connectionProvider.nextConnection()) {
            try (PreparedStatement truncate = conn.prepareStatement("TRUNCATE test_app.users CASCADE")) {
                truncate.execute();
            }

            String sql = "INSERT INTO test_app.users (id, first_name, last_name, email, password, role_type) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, 101);
                statement.setString(2, "John");
                statement.setString(3, "Doe");
                statement.setString(4, "jd@hotmail.com");
                statement.setString(5, "123password");
                statement.setString(6, "driver");
                statement.execute();
            }
        }
    }

    @Test
    void testInsertAndFind() {
        int userId  = 101;
        ArrayList<TimeBlock> blocks = new ArrayList<>();
        blocks.add(new TimeBlock(LocalTime.of(9, 0), LocalTime.of(12, 0), DayOfWeek.MONDAY));
        blocks.add(new TimeBlock(LocalTime.of(14, 0), LocalTime.of(17, 0), DayOfWeek.TUESDAY));

        Schedule schedule = new Schedule(userId);
        schedule.setSchedule(blocks);

        scheduleMapper.insert(schedule);

        Schedule loaded = scheduleMapper.findById(userId);

        assertNotNull(loaded);
        assertEquals(2, loaded.getTimeBlocks().size());
        assertEquals(LocalTime.of(9, 0), loaded.getTimeBlocks().get(0).getStartTime());
        assertEquals(DayOfWeek.MONDAY, loaded.getTimeBlocks().get(0).getDay());
    }

    @Test
    void testUpdate() {
        int userId = 101;
        ArrayList<TimeBlock> blocks = new ArrayList<>();
        blocks.add(new TimeBlock(LocalTime.of(8, 0), LocalTime.of(10, 0), DayOfWeek.WEDNESDAY));

        Schedule schedule = new Schedule(userId);
        schedule.setSchedule(blocks);
        scheduleMapper.insert(schedule);

        // Now update
        ArrayList<TimeBlock> newBlocks = new ArrayList<>();
        newBlocks.add(new TimeBlock(LocalTime.of(15, 0), LocalTime.of(18, 0), DayOfWeek.FRIDAY));
        schedule.setSchedule(newBlocks);

        scheduleMapper.update(schedule);

        Schedule loaded = scheduleMapper.findById(userId);

        assertEquals(1, loaded.getTimeBlocks().size());
        assertEquals(DayOfWeek.FRIDAY, loaded.getTimeBlocks().get(0).getDay());
    }

    @Test
    void testDelete() {
        int userId = 101;
        ArrayList<TimeBlock> blocks = new ArrayList<>();
        blocks.add(new TimeBlock(LocalTime.of(7, 0), LocalTime.of(9, 0), DayOfWeek.THURSDAY));

        Schedule schedule = new Schedule(userId);
        schedule.setSchedule(blocks);
        scheduleMapper.insert(schedule);

        scheduleMapper.delete(schedule);

        Schedule loaded = scheduleMapper.findById(userId);
        assertTrue(loaded.getTimeBlocks().isEmpty());
    }
}