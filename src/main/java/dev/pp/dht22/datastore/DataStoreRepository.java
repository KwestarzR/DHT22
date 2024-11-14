package dev.pp.dht22.datastore;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DataStoreRepository extends JpaRepository<DataStore, Long> {
    Optional<DataStore> findByDate(LocalDate date);
}
