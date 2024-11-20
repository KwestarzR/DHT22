package dev.pp.dht22.datastore;

import java.time.LocalDate;

public interface DataStoreService {

    DataStore getDataStore();
    void addMeasurement(double temperature, double humidity);
}
