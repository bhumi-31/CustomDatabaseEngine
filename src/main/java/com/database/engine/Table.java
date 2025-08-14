package com.database.engine;

import java.io.*;
import java.util.*;

public class Table {
    private String tableName;
    private List<Record> records;
    private int nextId;
    private String filePath;
    
    public Table(String tableName, String dataDir) {
        this.tableName = tableName;
        this.records = new ArrayList<>();
        this.nextId = 1;
        this.filePath = dataDir + "/" + tableName + ".db";
        loadFromFile();
    }
    
    // Insert new record
    public int insert(Map<String, Object> data) {
        Record record = new Record(nextId++);
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            record.setField(entry.getKey(), entry.getValue());
        }
        records.add(record);
        saveToFile();
        return record.getId();
    }
    
    // Select all records
    public List<Record> selectAll() {
        return new ArrayList<>(records);
    }
    
    // Select with condition (simple)
    public List<Record> select(String fieldName, Object value) {
        List<Record> result = new ArrayList<>();
        for (Record record : records) {
            if (Objects.equals(record.getField(fieldName), value)) {
                result.add(record);
            }
        }
        return result;
    }
    
    // Update record
    public boolean update(int id, Map<String, Object> newData) {
        for (Record record : records) {
            if (record.getId() == id) {
                for (Map.Entry<String, Object> entry : newData.entrySet()) {
                    record.setField(entry.getKey(), entry.getValue());
                }
                saveToFile();
                return true;
            }
        }
        return false;
    }
    
    // Delete record
    public boolean delete(int id) {
        records.removeIf(record -> record.getId() == id);
        saveToFile();
        return true;
    }
    
    // Save to file
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(records);
            oos.writeInt(nextId);
        } catch (IOException e) {
            System.err.println("Error saving table: " + e.getMessage());
        }
    }
    
    // Load from file
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(filePath);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
                records = (List<Record>) ois.readObject();
                nextId = ois.readInt();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading table: " + e.getMessage());
                records = new ArrayList<>();
                nextId = 1;
            }
        }
    }
    
    public String getTableName() {
        return tableName;
    }
    
    public int getRecordCount() {
        return records.size();
    }
}