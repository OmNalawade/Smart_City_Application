package com.example.cityconnect.Database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.cityconnect.Models.Complaint;
import java.util.List;

@Dao
public interface ComplaintDao {

    @Insert
    void insert(Complaint complaint);

    // This fetches all complaints (Waste, Road, etc.) for your History list
    @Query("SELECT * FROM complaints_table ORDER BY id DESC")
    List<Complaint> getAllComplaints();

    // This updates the "0" numbers in your Pending/Resolved cards
    @Query("SELECT COUNT(*) FROM complaints_table WHERE status = :status")
    int getCountByStatus(String status);
}