const temperatureData = [];
const humidityData = [];
const labels = [];

// Konfiguracja wykresów Chart.js
const temperatureChartCtx = document.getElementById('temperatureChart').getContext('2d');
const humidityChartCtx = document.getElementById('humidityChart').getContext('2d');

const temperatureChart = new Chart(temperatureChartCtx, {
    type: 'line',
    data: {
        labels: labels,
        datasets: [{
            label: 'Temperatura (°C)',
            data: temperatureData,
            borderColor: 'rgba(255, 99, 132, 1)',
            backgroundColor: 'rgba(255, 99, 132, 0.2)',
            fill: true,
        }]
    }
});

const humidityChart = new Chart(humidityChartCtx, {
    type: 'line',
    data: {
        labels: labels,
        datasets: [{
            label: 'Wilgotność (%)',
            data: humidityData,
            borderColor: 'rgba(54, 162, 235, 1)',
            backgroundColor: 'rgba(54, 162, 235, 0.2)',
            fill: true,
        }]
    }
});

// Funkcja do obliczania Humidex
function calculateHumidex(temperature, humidity) {
    const dewPoint = temperature - ((100 - humidity) / 5);
    const humidex = temperature + 0.5555 * (6.11 * Math.exp(5417.7530 * (1 / 273.16 - 1 / (dewPoint + 273.15))) - 10);
    return humidex.toFixed(2); // Zaokrąglamy do dwóch miejsc po przecinku
}

// Funkcja do pobierania danych z serwera
function fetchData() {
    fetch('/api/data/latest') // Adres URL, z którego pobierasz dane
        .then(response => {
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(data => {
            const time = new Date().toLocaleTimeString();
            labels.push(time);
            temperatureData.push(data.temperature);
            humidityData.push(data.humidity);

            // Aktualizacja wykresów
            temperatureChart.update();
            humidityChart.update();

            // Oblicz komfort mikroklimatyczny i zaktualizuj wynik
            const comfortValue = calculateHumidex(data.temperature, data.humidity);
            document.getElementById('comfortResult').innerText = `Wartość komfortu mikroklimatycznego: ${comfortValue}`;
        })
        .catch(error => console.error('Error fetching data:', error));
    fetch('/api/data/summary')
        .then(response => {
            if (!response.ok) {
                throw new Error('Could not get summary');
            }
            return response.json();
        })
        .then(data => {
            document.getElementById('maxTempField').innerText = `Max: ${data.maxTemp}`;
            document.getElementById('minTempField').innerText = `Min: ${data.minTemp}`;
            document.getElementById('avgTempField').innerText = `Avg: ${data.avgTemp}`;
            document.getElementById('maxHumField').innerText = `Max: ${data.maxHum}`;
            document.getElementById('minHumField').innerText = `Min: ${data.minHum}`;
            document.getElementById('avgHumField').innerText = `Avg: ${data.avgHum}`;
        })
}

// Function to convert JSON data to CSV format
function convertToCSV(data) {
    const headers = Object.keys(data[0]).join(","); // Get headers from the first record
    const rows = data.map(row => Object.values(row).join(",")); // Convert each record to a CSV row
    return [headers, ...rows].join("\n"); // Combine headers and rows into a CSV string
}

// Function to download CSV file
function downloadCSV(csv, filename) {
    const blob = new Blob([csv], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.setAttribute('hidden', '');
    a.setAttribute('href', url);
    a.setAttribute('download', filename);
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
}

// Event listener for the form submission to download all data as CSV
document.getElementById('archive-form').addEventListener('submit', function (e) {
    e.preventDefault();

    // Fetch all data from /archive
    fetch('/api/archive')
        .then(response => {
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(data => {
            if (data.length === 0) {
                alert('No data available.');
                return;
            }

            // Convert the entire data set to CSV and download
            const csv = convertToCSV(data);
            downloadCSV(csv, 'today_data.csv');
        })
        .catch(error => console.error('Error fetching archive data:', error));
});



// Pobieranie danych co 5 sekund
setInterval(fetchData, 5000);