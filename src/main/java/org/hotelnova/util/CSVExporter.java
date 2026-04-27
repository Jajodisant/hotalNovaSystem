package org.hotelnova.util;

import org.hotelnova.model.Room;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CSVExporter {

    private static final Logger LOGGER = Logger.getLogger(CSVExporter.class.getName());

    public static void exportRooms(List<Room> rooms, String fileName) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            // Header
            writer.append("ID,Number,Type,Price,Status,Capacity,Active,CreatedAt\n");

            // Data
            for (Room room : rooms) {
                writer.append(String.valueOf(room.getRoomId())).append(",")
                      .append(String.valueOf(room.getNumberRoom())).append(",")
                      .append(escapeCSV(room.getTypeRoom())).append(",")
                      .append(room.getPricePerNight().toString()).append(",")
                      .append(room.getStatus()).append(",")
                      .append(String.valueOf(room.getCapacity())).append(",")
                      .append(String.valueOf(room.isActive())).append(",")
                      .append(room.getCreatedAT().toString()).append("\n");
            }

            LOGGER.log(Level.INFO, "Rooms exported to CSV: {0}", fileName);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error exporting rooms to CSV: {0}", e.getMessage());
            throw e;
        }
    }

    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}