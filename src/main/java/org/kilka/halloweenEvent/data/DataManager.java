package org.kilka.halloweenEvent.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.kilka.halloweenEvent.HalloweenEvent;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;

public class DataManager {

    private final HalloweenEvent plugin;
    private final File dataFile;
    private final Gson gson;
    private Map<String, Integer> playerData;

    public DataManager(HalloweenEvent plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "halloween_data.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.playerData = new HashMap<>();
    }

    public void loadData() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
                saveData();
            } catch (IOException e) {
                plugin.getLogger().severe("Не удалось создать файл данных: " + e.getMessage());
            }
            return;
        }

        try (FileReader reader = new FileReader(dataFile)) {
            Type type = new TypeToken<Map<String, Integer>>(){}.getType();
            Map<String, Integer> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                playerData = loaded;
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Ошибка при загрузке данных: " + e.getMessage());
        }
    }

    public void saveData() {
        try (FileWriter writer = new FileWriter(dataFile)) {
            gson.toJson(playerData, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Ошибка при сохранении данных: " + e.getMessage());
        }
    }

    public int getPumpkins(String playerName) {
        return playerData.getOrDefault(playerName, 0);
    }

    public void addPumpkins(String playerName, int amount) {
        int current = getPumpkins(playerName);
        playerData.put(playerName, current + amount);
        saveData();
    }

    public List<Map.Entry<String, Integer>> getTopPlayers(int limit) {
        List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(playerData.entrySet());
        sortedList.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        return sortedList.size() > limit ? sortedList.subList(0, limit) : sortedList;
    }

    public Map<String, Integer> getAllData() {
        return new HashMap<>(playerData);
    }
}
