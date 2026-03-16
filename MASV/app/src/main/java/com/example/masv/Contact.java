package com.example.masv;

import java.io.Serializable;

public class Contact implements Serializable {
    private int id;
    private String name;
    private String phoneNumber;
    private boolean isSelected;
    private int isGroup;

    public Contact(int id, String name, String phoneNumber, int isGroup) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.isSelected = false;
        this.isGroup = isGroup;
    }

    public Contact(String name, String phoneNumber, int isGroup) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.isSelected = false;
        this.isGroup = isGroup;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public int getIsGroup() {
        return isGroup;
    }

    public void setIsGroup(int isGroup) {
        this.isGroup = isGroup;
    }
}
