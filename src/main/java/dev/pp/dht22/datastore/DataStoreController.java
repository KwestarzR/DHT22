package dev.pp.dht22.datastore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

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

    private DataStore fetchDataStoreForDate(LocalDate localDate) {
        return dataStoreService.getDataStoreByDate(localDate);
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

    @GetMapping("/temperature/{date}")
    public String getDataTemperature(@PathVariable  String date) {
        DataStore dataStore = fetchDataStoreForDate(LocalDate.parse(date));
        return dataStore.getTemperature();
    }

    @GetMapping("/humidity/{date}")
    public String getDataHumidity(@PathVariable String date) {
        DataStore dataStore = fetchDataStoreForDate(LocalDate.parse(date));
        return dataStore.getHumidity();
    }

    @GetMapping("/temperature/today")
    public String getDataTemperatureToday() {
        DataStore dataStore = fetchDataStoreForToday();
        return dataStore.getTemperature();
    }

    @GetMapping("/humidity/today")
    public String getDataHumidityToday() {
        DataStore dataStore = fetchDataStoreForToday();
        return dataStore.getHumidity();
    }

    @GetMapping("/time")
    public String getCsvHeaders() {
        DataStore dataStore = fetchDataStoreForToday();
        return dataStore.generateTimeIntervalsString();
    }

    @GetMapping("/temperature/{startDate}/{endDate}")
    public Map<String, Object> getTemperatureRangeSimplified(
            @PathVariable String startDate,
            @PathVariable String endDate) {

        // Parse the start and end dates
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        String timeIntervals = fetchDataStoreForToday().generateTimeIntervalsString();
        Map<String, Object> response = new HashMap<>();
        response.put("time", timeIntervals);

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            DataStore dataStore = fetchDataStoreForDate(date);
            response.put(date.toString(), dataStore.getTemperature());
        }
        return response;
    }

    @GetMapping("/humidity/{startDate}/{endDate}")
    public Map<String, Object> getHumidityRangeSimplified(
            @PathVariable String startDate,
            @PathVariable String endDate) {

        // Parse the start and end dates
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        String timeIntervals = fetchDataStoreForToday().generateTimeIntervalsString();
        Map<String, Object> response = new HashMap<>();
        response.put("time", timeIntervals);

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            DataStore dataStore1 = fetchDataStoreForDate(date);
            response.put(date.toString(), dataStore1.getHumidity());
        }
        return response;
    }

}
