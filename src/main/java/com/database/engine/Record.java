
package com.database.engine;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Record implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<String, Object> data;
    private int id;
    
    public Record(int id) {
        this.id = id;
        this.data = new HashMap<>();
    }
    
    public void setField(String fieldName, Object value) {
        data.put(fieldName, value);
    }
    
    public Object getField(String fieldName) {
        return data.get(fieldName);
    }
    
    public int getId() {
        return id;
    }
    
    public Map<String, Object> getAllFields() {
        return new HashMap<>(data);
    }
    
    @Override
    public String toString() {
        return "Record{id=" + id + ", data=" + data + "}";
    }
}