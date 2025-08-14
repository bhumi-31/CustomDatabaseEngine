package com.database.engine;

import java.util.*;

public class DatabaseEngineApp {
    private Database database;
    private Scanner scanner;
    
    public DatabaseEngineApp() {
        this.database = new Database("MyDB");
        this.scanner = new Scanner(System.in);
    }
    
    public void start() {
        System.out.println("=== Custom Database Engine ===");
        System.out.println("Type 'help' for commands or 'exit' to quit");
        
        while (true) {
            System.out.print("db> ");
            String input = scanner.nextLine().trim();
            
            if (input.equalsIgnoreCase("exit")) {
                break;
            }
            
            processCommand(input);
        }
        
        scanner.close();
        System.out.println("Database engine stopped.");
    }
    
    private void processCommand(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length == 0) return;
        
        String command = parts[0].toUpperCase();
        
        try {
            switch (command) {
                case "HELP":
                    showHelp();
                    break;
                case "CREATE":
                    handleCreate(parts);
                    break;
                case "INSERT":
                    handleInsert(parts);
                    break;
                case "SELECT":
                    handleSelect(parts);
                    break;
                case "SHOW":
                    handleShow(parts);
                    break;
                default:
                    System.out.println("Unknown command: " + command);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void showHelp() {
        System.out.println("\nAvailable Commands:");
        System.out.println("CREATE TABLE tablename");
        System.out.println("INSERT INTO tablename field1=value1 field2=value2");
        System.out.println("SELECT * FROM tablename");
        System.out.println("SELECT * FROM tablename WHERE field=value");
        System.out.println("SHOW TABLES");
        System.out.println("EXIT\n");
    }
    
    private void handleCreate(String[] parts) {
        if (parts.length >= 3 && parts[1].equalsIgnoreCase("TABLE")) {
            String tableName = parts[2];
            database.createTable(tableName);
            System.out.println("Table '" + tableName + "' created successfully.");
        } else {
            System.out.println("Usage: CREATE TABLE tablename");
        }
    }
    
    private void handleInsert(String[] parts) {
    if (parts.length >= 4 && parts[1].equalsIgnoreCase("INTO")) {
        String tableName = parts[2];
        Table table = database.getTable(tableName);
        
        Map<String, Object> data = new HashMap<>();
        
        // Join all parts after table name and then split by spaces
        String fieldsString = String.join(" ", Arrays.copyOfRange(parts, 3, parts.length));
        
        // Split by spaces but handle quoted values
        String[] fieldPairs = fieldsString.split("\\s+(?=\\w+=)");
        
        for (String pair : fieldPairs) {
            if (pair.contains("=")) {
                String[] fieldValue = pair.split("=", 2);
                if (fieldValue.length == 2) {
                    String field = fieldValue[0].trim();
                    String value = fieldValue[1].trim().replaceAll("\"", "");
                    
                    // Try to parse as number, otherwise keep as string
                    try {
                        data.put(field, Integer.parseInt(value));
                    } catch (NumberFormatException e) {
                        data.put(field, value);
                    }
                }
            }
        }
        
        int id = table.insert(data);
        System.out.println("Record inserted with ID: " + id);
        System.out.println("Data inserted: " + data); // Debug line
    } else {
        System.out.println("Usage: INSERT INTO tablename field1=value1 field2=value2");
    }
}
    
    private void handleSelect(String[] parts) {
        if (parts.length >= 4 && parts[1].equals("*") && parts[2].equalsIgnoreCase("FROM")) {
            String tableName = parts[3];
            Table table = database.getTable(tableName);
            
            List<Record> records;
            
            // Check if WHERE clause exists
            if (parts.length >= 6 && parts[4].equalsIgnoreCase("WHERE")) {
                String[] condition = parts[5].split("=");
                if (condition.length == 2) {
                    String field = condition[0];
                    String value = condition[1];
                    
                    // Try to parse as number
                    try {
                        records = table.select(field, Integer.parseInt(value));
                    } catch (NumberFormatException e) {
                        records = table.select(field, value);
                    }
                } else {
                    records = table.selectAll();
                }
            } else {
                records = table.selectAll();
            }
            
            displayRecords(records);
        } else {
            System.out.println("Usage: SELECT * FROM tablename [WHERE field=value]");
        }
    }
    
    private void handleShow(String[] parts) {
        if (parts.length >= 2 && parts[1].equalsIgnoreCase("TABLES")) {
            String[] tables = database.listTables();
            System.out.println("Tables in database:");
            for (String table : tables) {
                System.out.println("- " + table);
            }
        }
    }
    
    private void displayRecords(List<Record> records) {
        if (records.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        
        System.out.println("\nResults:");
        for (Record record : records) {
            System.out.println(record);
        }
        System.out.println("Total records: " + records.size() + "\n");
    }
    
    public static void main(String[] args) {
        DatabaseEngineApp app = new DatabaseEngineApp();
        app.start();
    }
}
