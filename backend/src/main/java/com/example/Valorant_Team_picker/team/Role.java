package com.example.Valorant_Team_picker.team;

public enum Role {
    DUELIST(0.25, 0.15, 0.20, 0.05, 0.10),
    INITIATOR(0.15, 0.25, 0.10, 0.25, 0.05),
    CONTROLLER(0.15, 0.30, 0.10, 0.20, 0.05),
    SENTINEL(0.15, 0.25, 0.10, 0.25, 0.05),
    UNKNOWN(0.2, 0.2, 0.2, 0.2, 0.2);

    private final double acsWeight;
    private final double kastWeight;
    private final double kprWeight;
    private final double adrWeight;
    private final double hsWeight;

    Role(double acsWeight, double kastWeight, double kprWeight, double adrWeight, double hsWeight) {
        this.acsWeight = acsWeight;
        this.kastWeight = kastWeight;
        this.kprWeight = kprWeight;
        this.adrWeight = adrWeight;
        this.hsWeight = hsWeight;
    }

    public double acsWeight() {
        return acsWeight;
    }

    public double kastWeight() {
        return kastWeight;
    }

    public double kprWeight() {
        return kprWeight;
    }

    public double adrWeight() {
        return adrWeight;
    }

    public double hsWeight() {
        return hsWeight;
    }

    public double totalWeight() {
        return acsWeight + kastWeight + kprWeight + adrWeight + hsWeight;
    }
}
