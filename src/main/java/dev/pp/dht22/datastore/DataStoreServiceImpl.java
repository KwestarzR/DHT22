package dev.pp.dht22.datastore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class DataStoreServiceImpl implements DataStoreService {
    DataStoreRepository dataStoreRepository;
    DataStore dataStore;

    @Autowired
    public DataStoreServiceImpl(DataStoreRepository dataStoreRepository) {
        this.dataStoreRepository = dataStoreRepository;
        this.dataStore = initDateStoreByDate(LocalDate.now());
    }


    private DataStore initDateStoreByDate(LocalDate date) {
        Optional<DataStore> existingDataStore = dataStoreRepository.findByDate(date);
        if (existingDataStore.isPresent()) {
            dataStore = existingDataStore.get();
            dataStore.initializeFromDb();
        } else {
            dataStore = new DataStore();
            dataStoreRepository.save(dataStore);
        }
        return dataStore;
    }



    @Override
    public void addMeasurement(double temperature, double humidity) {
        int index = getIndexForCurrentMinute();
        dataStore.addMeasurement(index, temperature, humidity);
        dataStoreRepository.save(dataStore);
        System.out.println("Added measurement for today: " + temperature + "°C, " + humidity + "%");
    }

    @Override
    public DataStore getDataStore() {
        return dataStore;
    }


    private int getIndexForCurrentMinute() {
        LocalDateTime now = LocalDateTime.now();
        int currentMinuteOfDay = now.getHour() * 60 + now.getMinute();
        return currentMinuteOfDay % 1440;
    }
}
