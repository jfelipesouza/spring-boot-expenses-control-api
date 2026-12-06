package com.jfelipeosouza.saldos.modules.users.in.requests;

import java.time.LocalDate;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {

    @Size(max = 250)
    private String name;
    @Size(max = 250)
    private String occupation;
    @Size(max = 50)
    private String gender;
    @Pattern(regexp = "^[A-Z]{3}$")
    private String currency;
    private LocalDate birthday;
    private boolean nameProvided;
    private boolean occupationProvided;
    private boolean genderProvided;
    private boolean currencyProvided;
    private boolean birthdayProvided;

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
        this.occupationProvided = true;
    }

    public void setGender(String gender) {
        this.gender = gender;
        this.genderProvided = true;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
        this.currencyProvided = true;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
        this.birthdayProvided = true;
    }

    public String getName() {
        return name;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getGender() {
        return gender;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isOccupationProvided() {
        return occupationProvided;
    }

    public boolean isGenderProvided() {
        return genderProvided;
    }

    public boolean isCurrencyProvided() {
        return currencyProvided;
    }

    public boolean isBirthdayProvided() {
        return birthdayProvided;
    }
}
