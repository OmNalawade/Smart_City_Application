package com.example.cityconnect.Models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "complaints_table")
public class Complaint {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String type;
    public String category;
    public String description;
    public String status;
    public String date;

    public Complaint(String type, String category, String description, String status, String date) {
        this.type = type;
        this.category = category;
        this.description = description;
        this.status = status;
        this.date = date;
    }

    // ADD THESE GETTERS SO YOUR ADAPTER CAN READ THE DATA
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getType() { return type; }
    public String getDate() { return date; }
}