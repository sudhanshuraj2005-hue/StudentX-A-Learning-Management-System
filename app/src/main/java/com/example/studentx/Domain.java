package com.example.studentx;

public class Domain {
    private String name;
    private String logoUrl;

    public Domain() { }

    public Domain(String name, String logoUrl) {
        this.name = name;
        this.logoUrl = logoUrl;
    }

    public String getName() {
        return name;
    }

    public String getLogoUrl() {
        return logoUrl;
    }
}

