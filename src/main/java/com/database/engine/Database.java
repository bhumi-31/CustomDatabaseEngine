package com.database.engine;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Database {
    private String databaseName;
    private String dataDirectory;
    private Map<String, Table> tables;
    
    public Database(String databaseName) {
        this.databaseName = databaseName;
        this.dataDirectory = "data/" + databaseName;
        this.tables = new HashMap<>();
        
        // Create data directory if it doesn't exist
        File dir = new File(dataDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    // Create new table
    public Table createTable(String tableName) {
        if (tables.containsKey(tableName)) {
            throw new RuntimeException("Table " + tableName + " already exists");
        }
        
        Table table = new Table(tableName, dataDirectory);
        tables.put(tableName, table);
        return table;
    }
    
    // Get existing table
    public Table getTable(String tableName) {
        if (!tables.containsKey(tableName)) {
            // Try to load existing table
            Table table = new Table(tableName, dataDirectory);
            tables.put(tableName, table);
        }
        return tables.get(tableName);
    }
    
    // List all tables
    public String[] listTables() {
        return tables.keySet().toArray(new String[0]);
    }
    
    // Drop table
    public boolean dropTable(String tableName) {
        if (tables.containsKey(tableName)) {
            tables.remove(tableName);
            // Delete file
            File file = new File(dataDirectory + "/" + tableName + ".db");
            return file.delete();
        }
        return false;
    }
    
    public String getDatabaseName() {
        return databaseName;
    }
}
