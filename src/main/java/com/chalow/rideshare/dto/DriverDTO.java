package com.chalow.rideshare.dto;

public class DriverDTO {
    public static class DriverProfileResponse {
        private Long userId;
        private String licenseNumber;
        private String insurancePolicyNumber;
        private String vehicleRegistrationNumber;
        private String firstName;
        private String lastName;
        private String extra;

        public DriverProfileResponse() {}

        public DriverProfileResponse(Long userId, String licenseNumber, String insurancePolicyNumber, String vehicleRegistrationNumber, String firstName, String lastName, String extra) {
            this.userId = userId;
            this.licenseNumber = licenseNumber;
            this.insurancePolicyNumber = insurancePolicyNumber;
            this.vehicleRegistrationNumber = vehicleRegistrationNumber;
            this.firstName = firstName;
            this.lastName = lastName;
            this.extra = extra;
        }

        public Long getUserId() { return userId; }
        public String getLicenseNumber() { return licenseNumber; }
        public String getInsurancePolicyNumber() { return insurancePolicyNumber; }
        public String getVehicleRegistrationNumber() { return vehicleRegistrationNumber; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public String getExtra() { return extra; }
    }

    public static class PendingDriverResponse {
        private Long driverId; private String name; private String email;
        public PendingDriverResponse() {}
        public PendingDriverResponse(Long driverId, String name, String email) { this.driverId = driverId; this.name = name; this.email = email; }
        public Long getDriverId() { return driverId; }
        public String getName() { return name; }
        public String getEmail() { return email; }
    }

    public static class DriverDetailsResponse {
        private Long driverId; private String name; private String email; private String phone; private String address; private String extra;
        public DriverDetailsResponse() {}
        public DriverDetailsResponse(Long driverId, String name, String email, String phone, String address, String extra) { this.driverId = driverId; this.name = name; this.email = email; this.phone = phone; this.address = address; this.extra = extra; }
        public Long getDriverId() { return driverId; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getExtra() { return extra; }
    }
}
