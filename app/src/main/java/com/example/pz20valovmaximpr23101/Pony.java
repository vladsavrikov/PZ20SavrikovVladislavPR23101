package com.example.pz20valovmaximpr23101;

// Pony.java
public class Pony {
    public String name;
    public String race;
    public String furColor;
    public String cutieMark;
    public String age;
    public String hobby;

    // ВАЖНО: Публичный конструктор без аргументов необходим для корректной работы Firebase
    public Pony() { }

    public Pony(String name, String race, String furColor, String cutieMark, String age, String hobby) {
        this.name = name;
        this.race = race;
        this.furColor = furColor;
        this.cutieMark = cutieMark;
        this.age = age;
        this.hobby = hobby;
    }
}
