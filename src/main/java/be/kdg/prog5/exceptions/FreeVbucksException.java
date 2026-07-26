package be.kdg.prog5.exceptions;

public class FreeVbucksException extends RuntimeException {

    public FreeVbucksException() {
        super("Free cheese is found only in mousetraps :(");
    }

    public FreeVbucksException(String message) {
        super(message);
    }
}