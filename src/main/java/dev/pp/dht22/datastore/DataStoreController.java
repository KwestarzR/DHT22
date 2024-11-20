package dev.pp.dht22.datastore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/data")
public class DataStoreController {

    private final DataStoreService dataStoreService;

    // Autowire the repository to fetch the data store from the database
    @Autowired
    public DataStoreController(DataStoreService dataStoreService) {
        this.dataStoreService = dataStoreService;
    }

    private DataStore fetchDataStoreForToday() {
        return dataStoreService.getDataStore();
    }

    @GetMapping("/summary")
    public Map<String, Double> getDataSummary() {
        DataStore dataStore = fetchDataStoreForToday();
        Map<String, Double> summary = new HashMap<>();
        summary.put("maxTemp", dataStore.getMaxTemperature());
        summary.put("maxHum", dataStore.getMaxHumidity());
        summary.put("minTemp", dataStore.getMinTemperature());
        summary.put("minHum", dataStore.getMinHumidity());
        summary.put("avgTemp", dataStore.getAvgTemperature());
        summary.put("avgHum", dataStore.getAvgHumidity());
        return summary;
    }

    @GetMapping("/latest")
    public Map<String, Double> getDataLatest() {
        Map<String, Double> response = new HashMap<>();
        DataStore dataStore = fetchDataStoreForToday();
        response.put("temperature", dataStore.getLatestTemperature());
        response.put("humidity", dataStore.getLatestHumidity());
        return response;
    }

    @GetMapping("/temperature")
    public String getLatestDataTemperature() {
        DataStore dataStore = fetchDataStoreForToday();
        return dataStore.getTemperature().toString();
    }

    @GetMapping("/humidity")
    public String getLatestDataHumidity() {
        DataStore dataStore = fetchDataStoreForToday();
        return dataStore.getHumidity().toString();
    }
}
