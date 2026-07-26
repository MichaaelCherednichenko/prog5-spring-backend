package be.kdg.prog5.presentation.controller;

import be.kdg.prog5.exceptions.FreeVbucksException;
import be.kdg.prog5.service.SeaLionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/sealion")
public class SeaLionController {
    private static final Logger log = LoggerFactory.getLogger(SeaLionController.class);
    private final SeaLionService seaLionService;

    public SeaLionController(SeaLionService seaLionService) {
        this.seaLionService = seaLionService;
    }

    @GetMapping
    public String seaLion() {
        log.debug("Sea lion page shown");
        return "sealion";
    }

    @GetMapping("/free-vbucks")
    public void scamThisFool() {
        seaLionService.scamThisFool();
    }

    @ExceptionHandler(FreeVbucksException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleFreeVbucksException(FreeVbucksException exception, Model model) {
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        model.addAttribute("message", exception.getMessage());
        return "error";
    }
}
