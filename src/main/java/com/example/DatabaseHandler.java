package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

// https://docs.google.com/spreadsheets/d/1W4sCUfOliwvqCIDi4Ski1RnDLMzSUqRpKTuvpT0Tx-A/edit?usp=sharing

public class DatabaseHandler {
    private static final String URL = "jdbc:postgresql://127.0.0.1:5432/db";
    private static final String USER = "user";
    private static final String PASSWORD = "pass";

    public Connection connect() throws SQLException {
        Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
        c.setAutoCommit(false);
        return c;
    }

    public void testBatchSp() {
        String sql = "select restapi.test()";
    
        try (
             Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            long startTime = System.nanoTime();

            for (int k = 0; k < 1; k++) {
                for (int i = 0; i < 10000; i++) {
                    stmt.addBatch();
                }
                stmt.executeBatch();
                conn.commit();
            }

            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / 1000000;
            System.out.println("Время выполнения: " + duration  + " мс\n");

            stmt.close();
            conn.close();            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void testSingleSp() {
        String sql = "select restapi.test()";
    
        try (
             Connection conn = connect();
             Statement stmt = conn.createStatement())
        {
            long startTime = System.nanoTime();

            for (int k = 0; k < 1; k++) {
                for (int i = 0; i < 10000; i++) {
                    ResultSet rs = stmt.executeQuery(sql);
                    rs.next();
                    rs.close();
                }
                conn.commit();
            }

            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / 1000000;
            System.out.println("Время выполнения: " + duration  + " мс\n");

            stmt.close();
            conn.close();            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void testBatchInsert() {
        String sql = "INSERT INTO test(session_id, direction) VALUES('f0f55009-7af0-4f5c-b279-923672ed3b83'::uuid, 'OUTBOUND')";
    
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            long startTime = System.nanoTime();

            for (int k = 0; k < 10000; k++) {
                for (int i = 0; i < 1; i++) {
                    stmt.addBatch();
                }
                stmt.executeBatch();
                conn.commit();
            }

            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / 1000000;
            System.out.println("Batch вставки - время выполнения: " + duration + " мс");
                
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void testSingleInsert() {
        String sql = "INSERT INTO test(session_id, direction) VALUES('f0f55009-7af0-4f5c-b279-923672ed3b83'::uuid, 'OUTBOUND')";
    
        try (
             Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            long startTime = System.nanoTime();

            for (int k = 0; k < 10000; k++) {
                for (int i = 0; i < 1; i++) {
                    stmt.executeUpdate();
                }
                conn.commit();
            }

            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / 1000000;
            System.out.println("Время выполнения: " + duration  + " мс\n");

            stmt.close();
            conn.close();            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}    