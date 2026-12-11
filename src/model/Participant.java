package model;

public class Participant implements Person {

    //stores the participant ID and name
    private String id;
    private String name;

    //constructor for a new participant
    public Participant(String id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    
    }
}
