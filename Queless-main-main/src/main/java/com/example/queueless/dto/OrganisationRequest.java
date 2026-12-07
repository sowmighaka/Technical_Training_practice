package com.example.queueless.dto;

import jakarta.validation.constraints.*;

public class OrganisationRequest {

    @NotBlank(message = "Organisation name is required")
    @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
    private String name;

    @NotBlank(message = "Category is required")
    private String category;

    @Size(max = 500)
    private String description;

    @Size(max = 200)
    private String website;

    @Pattern(regexp = "^[+]?[0-9]{7,15}$",
             message = "Please enter a valid phone number")
    private String phone;

    @Email(message = "Please enter a valid email address")
    @Size(max = 150)
    private String email;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
