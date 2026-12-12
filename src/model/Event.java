package model;

import java.time.LocalDate;

public class Event {

    // stores information about the event
    private final String id;
    private String name;
    private LocalDate date;
    private int capacity;

    // constructor for creating an event
    public Event(String id, String name, LocalDate date, int capacity) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.capacity = capacity;
    }

    // getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getCapacity() {
        return capacity;
   
    }
}
