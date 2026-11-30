# Java Weather App

Academic Java project developed during Computer Science studies by Williams William Ikpe. Prepared for portfolio publication.

## Requirements

- JDK 21 (compilation verified with this version)
- Terminal with Bash or Zsh

## WeatherInformationApp

Swing desktop client for current OpenWeatherMap conditions, unit selection and search history.

From the repository root:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
export OPENWEATHER_API_KEY="your-new-key"
java -cp out WeatherApp
```

Requires a graphical desktop, internet access and your own API key. Forecasting is not implemented. Current conditions use simple response parsing; live API behavior has not been verified.

## Verification

Source compilation was checked using JDK 21. No automated test suite is included.
