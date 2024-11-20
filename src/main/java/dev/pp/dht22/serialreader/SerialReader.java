package dev.pp.dht22.serialreader;

import com.fazecast.jSerialComm.SerialPort;
import dev.pp.dht22.datastore.DataStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;


@Component
public class SerialReader {

    private final DataStoreService dataStoreService;

    @Value("${serial.simulation}")
    private boolean serialSimulation;

    @Value("${serial.port}")
    private String serialPortName;

    @Value("${serial.baudrate}")
    private int baudRate;

    private SerialPort serialPort;

    @Autowired
    public SerialReader(DataStoreService dataStoreService) {
        this.dataStoreService = dataStoreService;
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
            simulateSerial();
        }
    }

    private void readSerial() {
        if (serialPort == null || !serialPort.isOpen()) {
            initSerialPort();
        }

        if (serialPort.bytesAvailable() > 0) {
            byte[] readBuffer = new byte[serialPort.bytesAvailable()];
//            int numBytesRead = serialPort.readBytes(readBuffer, readBuffer.length);

            String data = new String(readBuffer).trim();
            System.out.println("Received data: " + data);

            try {
                String[] values = data.split(",");
                if (values.length == 2) {
                    double temperature = Double.parseDouble(values[0]);
                    double humidity = Double.parseDouble(values[1]);
                    dataStoreService.addMeasurement(temperature, humidity);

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

    private void simulateSerial() {
        double temperature = getRandomValue(18.00, 26.00);
        double humidity = getRandomValue(28.00, 38.00);
        dataStoreService.addMeasurement(temperature, humidity);
    }

    private static double getRandomValue(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }


}
