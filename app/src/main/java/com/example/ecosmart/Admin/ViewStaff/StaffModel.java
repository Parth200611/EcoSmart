
package com.example.ecosmart.Admin.ViewStaff;

public class StaffModel {

    private String id;
    private String fullName;
    private String mobile;
    private String email;
    private String profilePhoto;
    private String gender;
    private String dateOfBirth;
    private String state;
    private String city;
    private String address;
    private String employeeId;
    private String joiningDate;
    private String accountStatus;

    public StaffModel(
            String id,
            String fullName,
            String mobile,
            String email,
            String profilePhoto,
            String gender,
            String dateOfBirth,
            String state,
            String city,
            String address,
            String employeeId,
            String joiningDate,
            String accountStatus
    ) {
        this.id = id;
        this.fullName = fullName;
        this.mobile = mobile;
        this.email = email;
        this.profilePhoto = profilePhoto;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.state = state;
        this.city = city;
        this.address = address;
        this.employeeId = employeeId;
        this.joiningDate = joiningDate;
        this.accountStatus = accountStatus;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getMobile() {
        return mobile;
    }

    public String getEmail() {
        return email;
    }

    public String getProfilePhoto() {
        return profilePhoto;
    }

    public String getGender() {
        return gender;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getState() {
        return state;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getJoiningDate() {
        return joiningDate;
    }

    public String getAccountStatus() {
        return accountStatus;
    }
}
