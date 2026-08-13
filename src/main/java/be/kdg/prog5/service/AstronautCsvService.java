package be.kdg.prog5.service;

import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.domain.AstronautSpecialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AstronautCsvService {
    private static final Logger log = LoggerFactory.getLogger(AstronautCsvService.class);
    private final AstronautService astronautService;

    public AstronautCsvService(AstronautService astronautService) {
        this.astronautService = astronautService;
    }

    @Async
    public void importAstronauts(InputStream inputStream) {
        List<Astronaut> astronauts = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                inputStream, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || lineNumber == 1 && line.startsWith("fullName,")) {
                    continue;
                }
                astronauts.add(parseAstronaut(line, lineNumber));
            }
            astronautService.addAstronauts(astronauts);
            log.info("Asynchronous CSV import created {} astronauts", astronauts.size());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read astronaut CSV", exception);
        }
    }

    private Astronaut parseAstronaut(String line, int lineNumber) {
        String[] columns = line.split(",", -1);
        if (columns.length != 7) {
            throw new IllegalArgumentException("Invalid astronaut CSV at line " + lineNumber);
        }

        String image = columns[6].isBlank() ? null : columns[6].trim();
        return new Astronaut(
                columns[0].trim(),
                LocalDate.parse(columns[1].trim()),
                Integer.parseInt(columns[2].trim()),
                Double.parseDouble(columns[3].trim()),
                AstronautSpecialization.valueOf(columns[4].trim().toUpperCase()),
                Boolean.parseBoolean(columns[5].trim()),
                image
        );
    }
}
