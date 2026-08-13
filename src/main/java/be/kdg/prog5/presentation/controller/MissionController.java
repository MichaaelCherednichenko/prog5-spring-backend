package be.kdg.prog5.presentation.controller;

import be.kdg.prog5.domain.*;
import be.kdg.prog5.presentation.viewmodels.AstronautViewModel;
import be.kdg.prog5.presentation.viewmodels.MissionViewModel;
import be.kdg.prog5.service.AstronautService;
import be.kdg.prog5.service.MissionService;
import be.kdg.prog5.security.annotations.AdminOnly;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@Controller
@RequestMapping("/missions")
public class MissionController {
    private final MissionService missionService;
    private final AstronautService astronautService;
    private static final Logger log = LoggerFactory.getLogger(MissionController.class);

    public MissionController(MissionService missionService, AstronautService astronautService) {
        this.missionService = missionService;
        this.astronautService = astronautService;
    }

    @GetMapping
    public String allMissions(Model model) {
        Collection<Mission> missions = missionService.getMissions();
        model.addAttribute("missions", missions);
        model.addAttribute("types", MissionType.values());
        log.debug("Missions are shown: {}", missions);
        return "missions";
    }

    @GetMapping("/add")
    @AdminOnly
    public String addMission(Model model) {
        model.addAttribute("types", MissionType.values());
        model.addAttribute("specializations", AstronautSpecialization.values());
        model.addAttribute("mission", new MissionViewModel());
        model.addAttribute("astronauts", astronautService.getAstronauts());
        log.debug("Mission form is shown");
        return "addMission";
    }

    @GetMapping("/filter")
    public String filterMissions(@RequestParam(required = false) MissionType missionType, Model model) {
        Collection<Mission> missions = missionType == null ? missionService.getMissions() : missionService.filterMissions(missionType);
        model.addAttribute("missions", missions);
        model.addAttribute("types", MissionType.values());
        log.debug("Filtered Missions are shown: {}", missions);
        return "missions";
    }

    @GetMapping("/{id}")
    public String missionDetail(@PathVariable int id, Model model) {
        Mission mission = missionService.getMissionByIdWithAstronautsAndSpacecraftMissions(id);
        model.addAttribute("mission", mission);
        model.addAttribute("astronauts", astronautService.getAstronauts());
        model.addAttribute("crewRoles", CrewRole.values());
        log.debug("Mission detail shown: {}", mission);
        return "missionDetail";
    }

    @PostMapping("/add")
    @AdminOnly
    public String addMission(
            @Valid @ModelAttribute("mission") MissionViewModel mvm,
            BindingResult errors,
            Model model,
            @AuthenticationPrincipal UserDetails userDetails) {
        Mission mission = new Mission(mvm.getName(), mvm.getMissionType(), mvm.getLaunchDate(), mvm.getDurationDays(),
                mvm.getBudget(), mvm.isSuccess(), null);
        Astronaut astronaut;
        if (mvm.getAstronautId() != null) {
            astronaut = astronautService.getAstronautById(mvm.getAstronautId());
        } else {
            AstronautViewModel avm = mvm.getAstronaut();

            if (!missionService.isAstronautChoiceValid(
                    mvm.getAstronautId(),
                    avm.getFullName(),
                    avm.getBirthDate()
            )) {
                errors.reject(
                        "astronautChoice",
                        "Select an existing astronaut or fill in the new astronaut fields."
                );
            }

            astronaut = new Astronaut(avm.getFullName(), avm.getBirthDate(), avm.getMissionsCompleted(),
                    avm.getSalary(), avm.getSpecialization(), avm.isActive(), null);
        }
        if (errors.hasErrors()) {
            errors.getAllErrors().forEach(error -> {
                log.error(error.toString());
            });
            model.addAttribute("types", MissionType.values());
            model.addAttribute("specializations", AstronautSpecialization.values());
            model.addAttribute("astronauts", astronautService.getAstronauts());
            return "addMission";
        }
        missionService.insertFormMission(mission, astronaut, userDetails.getUsername());
        log.debug("Mission added: {}", mvm.getName());
        return "redirect:/missions";
    }

    @PostMapping("/{id}/delete")
    @AdminOnly
    public String deleteMission(@PathVariable int id) {
        missionService.deleteMissionById(id);
        return "redirect:/missions";
    }

    @PostMapping("/{id}/deletespacecraft")
    @AdminOnly
    public String deleteSpacecraft(@PathVariable int id) {
        missionService.deleteSpacecraftById(id);
        return "redirect:/missions";
    }
}
