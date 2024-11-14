package dev.pp.dht22.serialreader;

import dev.pp.dht22.datastore.DataStore;
import dev.pp.dht22.datastore.DataStoreRepository;
import com.fazecast.jSerialComm.SerialPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SerialReader {

    private final DataStoreRepository dataStoreRepository;
    private DataStore dataStore;

    @Value("${serial.simulation}")
    private boolean serialSimulation;

    @Value("${serial.port}")
    private String serialPortName;

    @Value("${serial.baudrate}")
    private int baudRate;

    private SerialPort serialPort;

    public SerialReader(DataStoreRepository dataStoreRepository) {
        this.dataStoreRepository = dataStoreRepository;
    }

    @PostConstruct
    private void init() {
        ensureDataStoreForToday();
    }

    // Ensure the DataStore for today exists, if not, create and save it
    private void ensureDataStoreForToday() {
        LocalDate today = LocalDate.now();

        // Check if we have a DataStore for today
        if (dataStore == null || !dataStore.getDate().isEqual(today)) {
            Optional<DataStore> existingDataStore = dataStoreRepository.findByDate(today);
            if (existingDataStore.isPresent()) {
                // If DataStore exists for today, use it
                dataStore = existingDataStore.get();
                dataStore.initializeFromDb();
                System.out.println("DataStore for today already exists");
            } else {
                // If no DataStore for today, create a new one and save it to DB to generate an ID
                dataStore = new DataStore();
                dataStoreRepository.save(dataStore);  // Save it to the database
                System.out.println("Created new DataStore for today");
            }
        }
    }

    // Initialize and open the serial port connection
    private void initSerialPort() {
        serialPort = SerialPort.getCommPort(serialPortName);
        serialPort.setBaudRate(baudRate);
        serialPort.setNumDataBits(8);
        serialPort.setNumStopBits(1);
        serialPort.setParity(SerialPort.NO_PARITY);

        if (serialPort.openPort()) {
            System.out.println("Serial port opened successfully: " + serialPortName);
        } else {
            System.out.println("Failed to open serial port: " + serialPortName);
        }
    }

    // Read serial data every minute
    @Scheduled(cron = "0 * * * * *")
    private void readSerialCheck() {
        if (!serialSimulation) {
            readSerial();
        } else {
            addMeasurement(22.34, 35.12);  // Simulated measurement
        }
    }

    // Read serial data and process it
    private void readSerial() {
        if (serialPort == null || !serialPort.isOpen()) {
            initSerialPort();  // Initialize the serial port if not open
        }

        if (serialPort.bytesAvailable() > 0) {
            byte[] readBuffer = new byte[serialPort.bytesAvailable()];
            int numBytesRead = serialPort.readBytes(readBuffer, readBuffer.length);

            String data = new String(readBuffer).trim();  // Convert bytes to a string
            System.out.println("Received data: " + data);

            // Process the data if it's in the expected format
            try {
                String[] values = data.split(",");
                if (values.length == 2) {
                    double temperature = Double.parseDouble(values[0]);
                    double humidity = Double.parseDouble(values[1]);
                    addMeasurement(temperature, humidity);  // Add the measurement to the DataStore
                }
            } catch (Exception e) {
                System.out.println("Invalid data format: " + data);
            }
        }
    }

    // Add a measurement to the current day's DataStore
    private void addMeasurement(double temperature, double humidity) {
        ensureDataStoreForToday();  // Ensure we have the correct DataStore for today
        int index = getIndexForCurrentMinute();
        dataStore.addMeasurement(index, temperature, humidity);  // Add the measurement to the DataStore
        dataStoreRepository.save(dataStore);  // Save the updated DataStore to persist changes
        System.out.println("Added measurement for today: " + temperature + "°C, " + humidity + "%");
    }

    // Helper method to determine the index for the current minute of the day (0-1439)
    private int getIndexForCurrentMinute() {
        LocalDateTime now = LocalDateTime.now();
        int currentMinuteOfDay = now.getHour() * 60 + now.getMinute();  // Calculate the current minute of the day
        return currentMinuteOfDay % 1440;  // Ensure the index is within the 0-1439 range (1440 minutes in a day)
    }
}
