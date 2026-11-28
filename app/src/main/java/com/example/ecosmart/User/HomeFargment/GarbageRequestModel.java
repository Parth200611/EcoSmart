
package com.example.ecosmart.User.HomeFargment;

public class GarbageRequestModel {

    private int id;
    private int userId;

    private String wasteCategories;
    private String quantity;
    private String quantityUnit;

    private String pickupDate;
    private String pickupTime;

    private String address;
    private String city;
    private String pincode;
    private String landmark;

    private String latitude;
    private String longitude;

    private String instructions;
    private String garbagePhoto;

    private String status;
    private String createdAt;
    private String updatedAt;

    public GarbageRequestModel(
            int id,
            int userId,
            String wasteCategories,
            String quantity,
            String quantityUnit,
            String pickupDate,
            String pickupTime,
            String address,
            String city,
            String pincode,
            String landmark,
            String latitude,
            String longitude,
            String instructions,
            String garbagePhoto,
            String status,
            String createdAt,
            String updatedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.wasteCategories = wasteCategories;
        this.quantity = quantity;
        this.quantityUnit = quantityUnit;
        this.pickupDate = pickupDate;
        this.pickupTime = pickupTime;
        this.address = address;
        this.city = city;
        this.pincode = pincode;
        this.landmark = landmark;
        this.latitude = latitude;
        this.longitude = longitude;
        this.instructions = instructions;
        this.garbagePhoto = garbagePhoto;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getWasteCategories() {
        return wasteCategories;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getQuantityUnit() {
        return quantityUnit;
    }

    public String getPickupDate() {
        return pickupDate;
    }

    public String getPickupTime() {
        return pickupTime;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getPincode() {
        return pincode;
    }

    public String getLandmark() {
        return landmark;
    }

    public String getLatitude() {
        return latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public String getInstructions() {
        return instructions;
    }

    public String getGarbagePhoto() {
        return garbagePhoto;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
