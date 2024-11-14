package dev.pp.dht22.datastore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DataStoreController {

    private final DataStore dataStore;

    // Autowire DataStore
    @Autowired
    public DataStoreController(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    // Endpoint to get the latest data (temperature, humidity)
    @GetMapping("/data/temperature")
    public String getLatestDataTemperature() {
        return dataStore.getTemperature();
    }

    @GetMapping("/data/humidity")
    public String getLatestDataHumidity() {
        return dataStore.getHumidity();
    }


}
