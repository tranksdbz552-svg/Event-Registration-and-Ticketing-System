package model;

import java.time.LocalDate;

public class Event {

    // stores information about the event
    private final int id;
    private String name;
    private LocalDate date;
    private int capacity;

    // constructor for creating an event
    public Event(int id, String name, LocalDate date, int capacity) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.capacity = capacity;
    }

    // getters
    public int getId() {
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

    // setters
    public void setName(String name) {
        this.name = name;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
