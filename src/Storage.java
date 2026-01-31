/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ROG STRIX
 */
import java.util.HashMap;
import java.util.Map;

public class Storage {
    // The map still stores counts of item types (identified by String keys)
    private Map<String, Integer> harvests = new HashMap<>();

    // Method now accepts any Storable item
    public void addItem(Storable item) {
        if (item == null) return; // Guard clause
        String key = item.getStorageKey();
        harvests.put(key, harvests.getOrDefault(key, 0) + 1);
    }

    public String getSummary() {
        if (harvests.isEmpty()) {
            return "Storage is empty.";
        }
        StringBuilder sb = new StringBuilder("Storage Contents:\n");
        for (Map.Entry<String, Integer> entry : harvests.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }
}
