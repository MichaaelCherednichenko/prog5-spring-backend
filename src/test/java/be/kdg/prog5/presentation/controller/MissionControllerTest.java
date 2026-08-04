package be.kdg.prog5.presentation.controller;

import be.kdg.prog5.domain.Mission;
import be.kdg.prog5.domain.MissionType;
import be.kdg.prog5.repository.ApplicationUserRepository;
import be.kdg.prog5.repository.AstronautRepository;
import be.kdg.prog5.repository.MissionAssignmentRepository;
import be.kdg.prog5.repository.MissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.everyItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MissionControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MissionAssignmentRepository assignmentRepository;
    @Autowired
    private MissionRepository missionRepository;
    @Autowired
    private AstronautRepository astronautRepository;
    @Autowired
    private ApplicationUserRepository userRepository;

    private Mission lunarMission;

    @BeforeEach
    void setUp() {
        assignmentRepository.deleteAll();
        missionRepository.deleteAll();
        astronautRepository.deleteAll();
        userRepository.deleteAll();

        lunarMission = missionRepository.save(new Mission(
                "MVC Lunar Mission", MissionType.LUNAR, LocalDate.of(2040, 1, 1),
                10, 20000000, true, null));
        missionRepository.save(new Mission(
                "MVC Mars Mission", MissionType.MARS, LocalDate.of(2041, 2, 2),
                50, 40000000, false, null));
    }

    @Test
    void allMissionsShouldShowEveryMission() throws Exception {
        mockMvc.perform(get("/missions"))
                .andExpect(status().isOk())
                .andExpect(view().name("missions"))
                .andExpect(model().attribute("missions", hasSize(2)))
                .andExpect(model().attributeExists("types"));
    }

    @Test
    void filterMissionsShouldShowOnlyRequestedMissionType() throws Exception {
        mockMvc.perform(get("/missions/filter")
                        .queryParam("missionType", "LUNAR"))
                .andExpect(status().isOk())
                .andExpect(view().name("missions"))
                .andExpect(model().attribute("missions", hasSize(1)))
                .andExpect(model().attribute("missions",
                        everyItem(hasProperty("missionType", is(MissionType.LUNAR)))));
    }

    @Test
    void missionDetailShouldShowMissionFromPathVariable() throws Exception {
        mockMvc.perform(get("/missions/{id}", lunarMission.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("missionDetail"))
                .andExpect(model().attribute("mission",
                        hasProperty("name", is("MVC Lunar Mission"))))
                .andExpect(model().attributeExists("astronauts", "crewRoles"));
    }
}
