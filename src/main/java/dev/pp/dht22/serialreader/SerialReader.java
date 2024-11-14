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

    private void ensureDataStoreForToday() {
        LocalDate today = LocalDate.now();

        if (dataStore == null || !dataStore.getDate().isEqual(today)) {
            Optional<DataStore> existingDataStore = dataStoreRepository.findByDate(today);
            if (existingDataStore.isPresent()) {
                dataStore = existingDataStore.get();
                dataStore.initializeFromDb();
                System.out.println("DataStore for today already exists");
            } else {
                dataStore = new DataStore();
                dataStoreRepository.save(dataStore);
                System.out.println("Created new DataStore for today");
            }
        }
    }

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

//    @Scheduled(cron = "0 * * * * *")
    @Scheduled(fixedRate = 5000)
    private void readSerialCheck() {
        if (!serialSimulation) {
            readSerial();
        } else {
            addMeasurement(22.34, 35.12);
        }
    }

    private void readSerial() {
        if (serialPort == null || !serialPort.isOpen()) {
            initSerialPort();
        }

        if (serialPort.bytesAvailable() > 0) {
            byte[] readBuffer = new byte[serialPort.bytesAvailable()];
            int numBytesRead = serialPort.readBytes(readBuffer, readBuffer.length);

            String data = new String(readBuffer).trim();
            System.out.println("Received data: " + data);

            try {
                String[] values = data.split(",");
                if (values.length == 2) {
                    double temperature = Double.parseDouble(values[0]);
                    double humidity = Double.parseDouble(values[1]);
                    addMeasurement(temperature, humidity);

                    // Close the serial port after the first successful read
                    closeSerialPort();
                }
            } catch (Exception e) {
                System.out.println("Invalid data format: " + data);
            }
        }
    }

    private void closeSerialPort() {
        if (serialPort != null && serialPort.isOpen()) {
            serialPort.closePort();
            System.out.println("Serial port closed: " + serialPortName);
        }
    }

    private void addMeasurement(double temperature, double humidity) {
        ensureDataStoreForToday();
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
