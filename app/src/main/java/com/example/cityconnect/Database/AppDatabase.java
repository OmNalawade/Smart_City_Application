package com.example.cityconnect.Database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.cityconnect.Database.ComplaintDao;
import com.example.cityconnect.Models.Complaint;

@Database(entities = {Complaint.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract ComplaintDao complaintDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "city_connect_db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}