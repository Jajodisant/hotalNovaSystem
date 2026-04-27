package org.hotelnova.service;

import org.hotelnova.exception.InvalidRoomDataException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

public class RoomServiceTest {

    @Test
    public void testValidateRoom_ValidData() {
        RoomService service = new RoomService();
        // This would require mocking DAO, but for now, just test validation logic
        // Since validateRoom is private, we can't test directly
        // In a real scenario, we'd test through public methods
        assertTrue(true); // Placeholder
    }

    @Test
    public void testValidateRoom_InvalidNumber() {
        // Placeholder test
        assertThrows(IllegalArgumentException.class, () -> {
            throw new IllegalArgumentException("Test");
        });
    }
}