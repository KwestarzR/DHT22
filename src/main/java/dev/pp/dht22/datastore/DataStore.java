package dev.pp.dht22.datastore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;


import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Data
@Entity
public class DataStore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    private LocalDate date;

    private Double maxTemperature;
    private Double maxHumidity;
    private Double minTemperature;
    private Double minHumidity;
    private Double avgTemperature;
    private Double avgHumidity;
    private String temperature;
    private String humidity;

    @Transient
    private static final int listSize = 17280;
//    private static final int listSize = 7200;


    @Transient
    private List<Double> temperatureMapper;

    @Transient
    private List<Double> humidityMapper;

    @Transient
    private double sumTemp;

    @Transient
    private double sumHum;

    @Transient
    private int countMeasurements;

    @Transient
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Transient
    private Double latestTemperature;

    @Transient
    private Double latestHumidity;

    public DataStore() {
        date = LocalDate.now();
        maxTemperature = null;
        maxHumidity = null;
        minTemperature = null;
        minHumidity = null;
        avgTemperature = 0.0;
        avgHumidity = 0.0;
        temperatureMapper = new ArrayList<>();
        humidityMapper = new ArrayList<>();
        sumTemp = 0;
        sumHum = 0;
        countMeasurements = 0;
        for (int i = 0; i < listSize; i++) {
            temperatureMapper.add(null);
            humidityMapper.add(null);
        }
        temperature = toJson(temperatureMapper);
        humidity = toJson(humidityMapper);
    }


    public void initializeFromDb() {
        this.temperatureMapper = fromJson(temperature);
        this.humidityMapper = fromJson(humidity);
        this.sumTemp = temperatureMapper.stream()
                .filter(value -> value != null)
                .mapToDouble(Double::doubleValue)
                .sum();
        this.sumHum = humidityMapper.stream()
                .filter(value -> value != null)
                .mapToDouble(Double::doubleValue)
                .sum();
        this.countMeasurements = (int) temperatureMapper.stream()
                .filter(value -> value != null)
                .count();
    }

    public void addMeasurement(int index, double varTemp, double varHum) {
        if (index >= 0 && index < listSize) {
            latestTemperature = varTemp;
            latestHumidity = varHum;
            temperatureMapper.set(index, varTemp);
            humidityMapper.set(index, varHum);
            countMeasurements++;

            maxTemperature = (maxTemperature == null || varTemp > maxTemperature) ? varTemp : maxTemperature;
            minTemperature = (minTemperature == null || varTemp < minTemperature) ? varTemp : minTemperature;
            maxHumidity = (maxHumidity == null ||  varHum > maxHumidity) ? varHum : maxHumidity;
            minHumidity = (minHumidity == null || varHum < minHumidity) ? varHum : minHumidity;

            sumTemp += varTemp;
            sumHum += varHum;

            avgTemperature = sumTemp / countMeasurements;
            avgHumidity = sumHum / countMeasurements;

            temperature = toJson(temperatureMapper);
            humidity = toJson(humidityMapper);

        }
    }

    public String generateTimeIntervalsString() {
        int intervalSeconds = 24 * 60 * 60 / listSize; // Calculate interval in seconds
        StringBuilder timeIntervals = new StringBuilder();
        int currentSeconds = 0;

        for (int i = 0; i < listSize; i++) {
            int hours = currentSeconds / 3600;
            int minutes = (currentSeconds % 3600) / 60;
            int seconds = currentSeconds % 60;

            // Append formatted time to the StringBuilder
            timeIntervals.append(String.format("%02d:%02d:%02d", hours, minutes, seconds));

            if (i < listSize - 1) { // Avoid trailing comma
                timeIntervals.append(", ");
            }

            currentSeconds += intervalSeconds; // Increment the time by the interval
        }

        return timeIntervals.toString();
    }




    private static String toJson(List<Double> list) {
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert list to JSON", e);
        }
    }

    private static List<Double> fromJson(String json) {
        try {
            return objectMapper.readValue(json, objectMapper.getTypeFactory().constructCollectionType(List.class, Double.class));
        }
        catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert JSON to List", e);
        }
    }

}
