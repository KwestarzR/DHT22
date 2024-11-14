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

    private double maxTemperature;
    private double maxHumidity;
    private double minTemperature;
    private double minHumidity;
    private double avgTemperature;
    private double avgHumidity;
    private String temperature;
    private String humidity;

    @Transient
    private static final int listSize = 1440;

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

    public DataStore() {
        date = LocalDate.now();
        maxTemperature = 0;
        maxHumidity = 0;
        minTemperature = 0;
        minHumidity = 0;
        avgTemperature = 0;
        avgHumidity = 0;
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
            temperatureMapper.set(index, varTemp);
            humidityMapper.set(index, varHum);
            countMeasurements++;

            maxTemperature = (varTemp > maxTemperature) ? varTemp : maxTemperature;
            minTemperature = (varTemp < minTemperature) ? varTemp : minTemperature;
            maxHumidity = (varHum > maxHumidity) ? varHum : maxHumidity;
            minHumidity = (varHum < minHumidity) ? varHum : minHumidity;

            sumTemp += varTemp;
            sumHum += varHum;

            avgTemperature = sumTemp / countMeasurements;
            avgHumidity = sumHum / countMeasurements;

            temperature = toJson(temperatureMapper);
            humidity = toJson(humidityMapper);

        }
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
