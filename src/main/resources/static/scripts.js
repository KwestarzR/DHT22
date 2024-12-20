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
    fetch('/api/data/latest')
        .then(response => {
            if (!response.ok) throw new Error('Network response was not ok');
            return response.json();
        })
        .then(data => {
            const time = new Date().toLocaleTimeString();
            labels.push(time);
            temperatureData.push(data.temperature);
            humidityData.push(data.humidity);

            temperatureChart.update();
            humidityChart.update();

            const comfortValue = calculateHumidex(data.temperature, data.humidity);
            document.getElementById('comfortResult').innerText = `Wartość komfortu mikroklimatycznego: ${comfortValue}`;
        })
        .catch(error => console.error('Error fetching data:', error));

    fetch('/api/data/summary')
        .then(response => {
            if (!response.ok) throw new Error('Could not get summary');
            return response.json();
        })
        .then(data => {
            document.getElementById('maxTempField').innerText = `Max: ${data.maxTemp}`;
            document.getElementById('minTempField').innerText = `Min: ${data.minTemp}`;
            document.getElementById('avgTempField').innerText = `Avg: ${data.avgTemp}`;
            document.getElementById('maxHumField').innerText = `Max: ${data.maxHum}`;
            document.getElementById('minHumField').innerText = `Min: ${data.minHum}`;
            document.getElementById('avgHumField').innerText = `Avg: ${data.avgHum}`;
        });
}

function buttonHandler(startDate, endDate, endpoint, filename) {
    fetch(`/api/data/time`)
        .then(response => {
            if (!response.ok) throw new Error('Could not get headers');
            return response.text();
        })
        .then(headers => {
            fetch(endpoint)
                .then(response => {
                    if (!response.ok) throw new Error('Network response was not ok');
                    return response.json();
                })
                .then(data => {
                    const rows = Object.keys(data)
                        .filter(key => key !== "time")
                        .map(key => data[key])
                        .join("\n");
                    const csv = `${headers}\n${rows}`;
                    downloadCSV(csv, filename);
                });
        })
        .catch(error => console.error('Error fetching archive data:', error));
}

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

document.getElementById('archive-form-temp').addEventListener('submit', function (e) {
    e.preventDefault();
    const startDate = document.getElementById('start-date-temp').value;
    const endDate = document.getElementById('end-date-temp').value;
    if (startDate && endDate) {
        buttonHandler(startDate, endDate, `/api/data/temperature/${startDate}/${endDate}`, 'temperature_range_csv');
    } else {
        alert('Please select a valid date range.');
    }
});

document.getElementById('archive-form-hum').addEventListener('submit', function (e) {
    e.preventDefault();
    const startDate = document.getElementById('start-date-hum').value;
    const endDate = document.getElementById('end-date-hum').value;
    if (startDate && endDate) {
        buttonHandler(startDate, endDate, `/api/data/humidity/${startDate}/${endDate}`, 'humidity_range_csv');
    } else {
        alert('Please select a valid date range.');
    }
});

// Pobieranie danych co 5 sekund
setInterval(fetchData, 5000);
