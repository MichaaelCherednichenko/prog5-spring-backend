package be.kdg.prog5.presentation.api;

import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.presentation.api.dto.AstronautDto;
import be.kdg.prog5.presentation.api.dto.NewAstronautDto;
import be.kdg.prog5.presentation.api.mapper.AstronautMapper;
import be.kdg.prog5.service.AstronautService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/astronauts")
public class AstronautRestController {
    private final AstronautService astronautService;
    private final AstronautMapper astronautMapper;

    public AstronautRestController(AstronautService astronautService, AstronautMapper astronautMapper) {
        this.astronautService = astronautService;
        this.astronautMapper = astronautMapper;
    }

    @GetMapping(produces = "application/json")
    public ResponseEntity<List<AstronautDto>> searchAstronauts(@RequestParam String name) {
        return ResponseEntity.ok(astronautMapper.toAstronautDtoList(
                astronautService.filterAstronauts(name, null)));
    }

    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResponseEntity<AstronautDto> addAstronaut(@RequestBody @Valid NewAstronautDto astronautDto) {
        Astronaut astronaut = astronautService.addAstronaut(
                astronautMapper.toAstronaut(astronautDto));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(astronautMapper.toAstronautDto(astronaut));
    }
}
