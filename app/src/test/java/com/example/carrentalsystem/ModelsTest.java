package com.example.carrentalsystem;

import com.example.carrentalsystem.Models.BookingDetails;
import com.example.carrentalsystem.Models.DriverDetails;
import com.example.carrentalsystem.Models.PackageDetails;
import com.example.carrentalsystem.Models.Users;
import com.example.carrentalsystem.Models.VehiclesDetails;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ModelsTest {

    @Test
    public void vehicleModelPreservesFields() {
        VehiclesDetails vehicle = new VehiclesDetails("v1", "img", "CAA-1234", "Prius", "15000", "Toyota", "4", "Sedan", "Kamal");
        assertEquals("v1", vehicle.getId());
        assertEquals("CAA-1234", vehicle.getVehicleNo());
        assertEquals("Prius", vehicle.getModel());
        assertEquals("Toyota", vehicle.getBrand());
        assertEquals("15000", vehicle.getPrice());
    }

    @Test
    public void packageAndBookingModelsPreserveFields() {
        PackageDetails pkg = new PackageDetails("p1", "img", "CAA-1234", "Prius", "Toyota", "Weekend Escape", "Kandy", "3", "45000");
        assertEquals("Weekend Escape", pkg.getName());
        assertEquals("Kandy", pkg.getDestination());
        assertEquals("3", pkg.getDays());

        BookingDetails booking = new BookingDetails("b1", "img", "CAA-1234", "45000", "3", "2026-12-20", "2026-12-23", "Alex", "0771234567");
        assertEquals("3", booking.getRentaldate());
        assertEquals("2026-12-20", booking.getRentdate());
        assertEquals("2026-12-23", booking.getHandover());
    }

    @Test
    public void driverAndUserModelsPreserveFields() {
        DriverDetails driver = new DriverDetails("d1", "Nimal", "991234567V", "B123456", "0712345678", "nimal@example.com");
        assertEquals("Nimal", driver.getName());
        assertEquals("B123456", driver.getLicen());

        Users user = new Users("u1", "Poornitha", "user@example.com", "23", "0770000000", "");
        assertEquals("Poornitha", user.getName());
        assertEquals("", user.getPassword());
    }
}
