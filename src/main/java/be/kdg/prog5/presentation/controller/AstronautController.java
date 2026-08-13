package be.kdg.prog5.presentation.controller;

import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.domain.AstronautSpecialization;
import be.kdg.prog5.presentation.viewmodels.AstronautViewModel;
import be.kdg.prog5.service.AstronautService;
import be.kdg.prog5.service.AstronautCsvService;
import be.kdg.prog5.security.annotations.AdminOnly;
import jakarta.validation.Valid;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org. slf4j.Logger;

import java.time.LocalDate;
import java.io.IOException;
import java.util.Collection;

@Controller
@RequestMapping("/astronauts")
public class AstronautController {
    private final AstronautService astronautService;
    private final AstronautCsvService astronautCsvService;
    private static final Logger log = LoggerFactory.getLogger(AstronautController.class);

    public AstronautController(AstronautService astronautService, AstronautCsvService astronautCsvService) {
        this.astronautService = astronautService;
        this.astronautCsvService = astronautCsvService;
    }

    @GetMapping
    public String allAstronauts(Model model) {
        Collection<Astronaut> astronauts  = astronautService.getAstronauts();
        model.addAttribute("astronauts", astronauts);
        log.debug("Astronauts shown: {}", astronauts);
        return "astronauts";
    }

    @GetMapping("/add")
    @AdminOnly
    public String addAstronaut(Model model) {
        model.addAttribute("astronaut", new AstronautViewModel());
        model.addAttribute("specializations", AstronautSpecialization.values());
        log.debug("Astronaut form is shown");
        return "addAstronaut";
    }

    @GetMapping("/filter")
    public String filterAstronauts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) LocalDate birthDate,
            Model model) {
        Collection<Astronaut> astronauts = astronautService.filterAstronauts(name, birthDate);
        model.addAttribute("astronauts", astronauts);
        log.debug("Filtered astronauts are shown: {}", astronauts);
        return "astronauts";
    }

    @GetMapping("/{id}")
    public String astronautDetail(@PathVariable int id, Model model) {
        Astronaut astronaut = astronautService.getAstronautByIdWithMissions(id);
        model.addAttribute("astronaut", astronaut);
        log.debug("Astronaut detail shown: {}", astronaut);
        return "astronautDetail";
    }

    @PostMapping("/add")
    @AdminOnly
    public String addAstronaut(@Valid @ModelAttribute("astronaut") AstronautViewModel vm, BindingResult errors,
                               Model model) {
        if (errors.hasErrors()) {
            errors.getAllErrors().forEach(error -> {
                log.error(error.toString());
            });
            model.addAttribute("specializations", AstronautSpecialization.values());
            return "addAstronaut";
        }
        Astronaut astronaut = new Astronaut(vm.getFullName(), vm.getBirthDate(), vm.getMissionsCompleted(),
                vm.getSalary(), vm.getSpecialization(), vm.isActive(), null);
        astronautService.addAstronaut(astronaut);
        log.debug("Astronaut added: {}", vm.getFullName());
        return "redirect:/astronauts";
    }

    @GetMapping("/upload")
    @AdminOnly
    public String uploadAstronauts(Model model) {
        model.addAttribute("inProgress", false);
        return "uploadAstronauts";
    }

    @PostMapping("/upload")
    @AdminOnly
    public String uploadAstronauts(@RequestParam("astronauts_csv") MultipartFile file, Model model)
            throws IOException {
        if (file.isEmpty()) {
            model.addAttribute("inProgress", false);
            model.addAttribute("uploadError", "Select a non-empty CSV file.");
            return "uploadAstronauts";
        }

        astronautCsvService.importAstronauts(file.getInputStream());
        model.addAttribute("inProgress", true);
        return "uploadAstronauts";
    }

    @PostMapping("/{id}/delete")
    @AdminOnly
    public String deleteAstronaut(@PathVariable int id) {
        astronautService.deleteAstronautById(id);
        return "redirect:/astronauts";
    }
}
