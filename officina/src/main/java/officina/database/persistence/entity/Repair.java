package officina.database.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "repair")
public class Repair {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "arrived_at", nullable = false)
    private LocalDateTime arrivedAt;

    @Column(name = "work_started_at")
    private LocalDateTime workStartedAt;

    @Column(name = "work_ended_at")
    private LocalDateTime workEndedAt;

    @Column(name = "picked_up_at")
    private LocalDateTime pickedUpAt;

    public Repair(int id, Vehicle vehicle, String status, LocalDateTime arrivedAt, LocalDateTime workStartedAt, LocalDateTime workEndedAt, LocalDateTime pickedUpAt) {
        this.id = id;
        this.vehicle = vehicle;
        this.status = status;
        this.arrivedAt = arrivedAt;
        this.workStartedAt = workStartedAt;
        this.workEndedAt = workEndedAt;
        this.pickedUpAt = pickedUpAt;
    }

    public Repair() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getArrivedAt() {
        return arrivedAt;
    }

    public void setArrivedAt(LocalDateTime arrivedAt) {
        this.arrivedAt = arrivedAt;
    }

    public LocalDateTime getWorkStartedAt() {
        return workStartedAt;
    }

    public void setWorkStartedAt(LocalDateTime workStartedAt) {
        this.workStartedAt = workStartedAt;
    }

    public LocalDateTime getWorkEndedAt() {
        return workEndedAt;
    }

    public void setWorkEndedAt(LocalDateTime workEndedAt) {
        this.workEndedAt = workEndedAt;
    }

    public LocalDateTime getPickedUpAt() {
        return pickedUpAt;
    }

    public void setPickedUpAt(LocalDateTime pickedUpAt) {
        this.pickedUpAt = pickedUpAt;
    }
}
