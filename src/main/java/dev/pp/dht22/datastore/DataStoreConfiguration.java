package dev.pp.dht22.datastore;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataStoreConfiguration {

    @Bean
    public DataStore dataStore() {
        return new DataStore();  // Return a new instance of DataStore
    }
}
