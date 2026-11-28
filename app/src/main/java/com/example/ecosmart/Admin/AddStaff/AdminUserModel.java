package com.example.ecosmart.Admin.AddStaff;

public class AdminUserModel {

    private int id;
    private String fullName;
    private String mobile;
    private String email;
    private String profilePhoto;
    private String state;
    private String city;
    private String address;
    private String userType;
    private String accountStatus;
    private String createdAt;

    public AdminUserModel(int id, String fullName, String mobile,
                          String email, String profilePhoto,
                          String state, String city, String address,
                          String userType, String accountStatus,
                          String createdAt) {

        this.id = id;
        this.fullName = fullName;
        this.mobile = mobile;
        this.email = email;
        this.profilePhoto = profilePhoto;
        this.state = state;
        this.city = city;
        this.address = address;
        this.userType = userType;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
    }

    public int getId() {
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

    public String getState() {
        return state;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public String getUserType() {
        return userType;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }
}