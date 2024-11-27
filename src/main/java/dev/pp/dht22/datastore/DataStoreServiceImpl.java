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
        this.dataStore = initDateStoreForToday();
    }


    private DataStore initDateStoreForToday() {
        Optional<DataStore> existingDataStore = dataStoreRepository.findByDate(LocalDate.now());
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
    public DataStore getDataStore() {
        return dataStore;
    }

    @Override
    public DataStore getDataStoreByDate(LocalDate date) {
        DataStore archiveDataStore;
        Optional<DataStore> existingDataStore = dataStoreRepository.findByDate(date);
        if (existingDataStore.isPresent()) {
            archiveDataStore = existingDataStore.get();
            archiveDataStore.initializeFromDb();
        }
        else {
            archiveDataStore = new DataStore();
            archiveDataStore.setDate(date);
            System.out.println("Date: " + date + " wasn't found in database");
        }
        return archiveDataStore;
    }



    @Override
    public void addMeasurement(double temperature, double humidity) {
        int index = getIndexForCurrentMinute();
        dataStore.addMeasurement(index, temperature, humidity);
        dataStoreRepository.save(dataStore);
        System.out.println("Added measurement for today: " + temperature + "°C, " + humidity + "%");
    }




    private int getIndexForCurrentMinute() {
        LocalDateTime now = LocalDateTime.now();
        int currentMinuteOfDay = now.getHour() * 60 + now.getMinute();
        return currentMinuteOfDay % 1440;
    }
}
