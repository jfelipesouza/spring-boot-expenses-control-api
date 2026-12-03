package com.jfelipeosouza.saldos.modules.users.in;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {

    @Size(max = 250)
    private String name;
    private LocalDate birthday;
    private boolean nameProvided;
    private boolean birthdayProvided;

    @JsonSetter("name")
    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    @JsonSetter("birthday")
    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
        this.birthdayProvided = true;
    }

    public String getName() {
        return name;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isBirthdayProvided() {
        return birthdayProvided;
    }
}
