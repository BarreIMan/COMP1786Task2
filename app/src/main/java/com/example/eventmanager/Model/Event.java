package com.example.eventmanager.Model;

import java.io.Serializable;

public class Event implements Serializable {
    public String _Name;
    public String _Location;
    public String _Type;
    public String _Organiser;
    public String _Date;
    public Event(String Name, String Location, String Type, String Organiser, String Date){
        _Name = Name;
        _Location = Location;
        _Organiser = Organiser;
        _Date = Date;
        _Type = Type;
    }

    @Override
    public String toString() {
        return _Name;
    }
}
