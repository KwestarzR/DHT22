package dev.pp.dht22.datastore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class DataStoreController {

    private final DataStoreRepository dataStoreRepository;

    // Autowire the repository to fetch the data store from the database
    @Autowired
    public DataStoreController(DataStoreRepository dataStoreRepository) {
        this.dataStoreRepository = dataStoreRepository;
    }

    @GetMapping("/summary")
    public Map<String, Double> getDataSummary() {
        Map<String, Double> summary = new HashMap<>();

        // Fetch the DataStore (for example, we fetch by ID, you may adjust this as needed)
        Optional<DataStore> dataStoreOptional = dataStoreRepository.findById(1L); // ID 1, adjust as needed

        if (dataStoreOptional.isPresent()) {
            DataStore dataStore = dataStoreOptional.get();
            summary.put("maxTemp", dataStore.getMaxTemperature());
            summary.put("maxHum", dataStore.getMaxHumidity());
            summary.put("minTemp", dataStore.getMinTemperature());
            summary.put("minHum", dataStore.getMinHumidity());
            summary.put("avgTemp", dataStore.getAvgTemperature());
            summary.put("avgHum", dataStore.getAvgHumidity());
        }

        return summary;
    }

    @GetMapping("/data/temperature")
    public String getLatestDataTemperature() {
        Optional<DataStore> dataStoreOptional = dataStoreRepository.findById(1L); // ID 1, adjust as needed
        return dataStoreOptional.map(DataStore::getTemperature).orElse("No Data");
    }

    @GetMapping("/data/humidity")
    public String getLatestDataHumidity() {
        Optional<DataStore> dataStoreOptional = dataStoreRepository.findById(1L); // ID 1, adjust as needed
        return dataStoreOptional.map(DataStore::getHumidity).orElse("No Data");
    }
}
