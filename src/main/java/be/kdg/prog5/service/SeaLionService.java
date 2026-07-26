package be.kdg.prog5.service;

import be.kdg.prog5.exceptions.FreeVbucksException;
import org.springframework.stereotype.Service;

@Service
public class SeaLionService {

    public void scamThisFool() {
        throw new FreeVbucksException();
    }
}
