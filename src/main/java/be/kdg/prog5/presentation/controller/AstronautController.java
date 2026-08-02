package be.kdg.prog5.presentation.controller;

import be.kdg.prog5.domain.Astronaut;
import be.kdg.prog5.domain.AstronautSpecialization;
import be.kdg.prog5.presentation.viewmodels.AstronautViewModel;
import be.kdg.prog5.service.AstronautService;
import be.kdg.prog5.security.annotations.AdminOnly;
import jakarta.validation.Valid;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org. slf4j.Logger;

import java.time.LocalDate;
import java.util.Collection;

@Controller
@RequestMapping("/astronauts")
public class AstronautController {
    private final AstronautService astronautService;
    private static final Logger log = LoggerFactory.getLogger(AstronautController.class);

    public AstronautController(AstronautService astronautService) {
        this.astronautService = astronautService;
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

    @PostMapping("/{id}/delete")
    @AdminOnly
    public String deleteAstronaut(@PathVariable int id) {
        astronautService.deleteAstronautById(id);
        return "redirect:/astronauts";
    }
}
