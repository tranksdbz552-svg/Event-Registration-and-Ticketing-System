package model;

public class Participant implements Person {

    //stores the participant ID and name
    private int id;
    private String name;

    //constructor for a new participant
    public Participant(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;

    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }
}
