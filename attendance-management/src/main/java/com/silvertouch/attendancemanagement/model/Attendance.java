package com.silvertouch.attendancemanagement.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.sql.Date;
import java.sql.Time;
import java.util.UUID;

@Entity
@Table(
        name = "attendance",
        indexes = {
                @Index(name = "idx_attendance_user_id", columnList = "user_id"),
                @Index(name = "idx_attendance_date", columnList = "attendance_date")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_attendance_user")
    )
    private Users user;

    @Column(nullable = false, name = "attendance_date")
    private Date attendanceDate;

    @Column(name = "in_time")
    private Time inTime;

    @Column(name = "out_time")
    private Time outTime;

    @Column(length = 50)
    private String duration;

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public Date getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(Date attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public Time getIn_time() {
        return inTime;
    }

    public void setIn_time(Time inTime) {
        this.inTime = inTime;
    }

    public Time getOut_time() {
        return outTime;
    }

    public void setOut_time(Time outTime) {
        this.outTime = outTime;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Column(length = 50)
    private String status;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}
