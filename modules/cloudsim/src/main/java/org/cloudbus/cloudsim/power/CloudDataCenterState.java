package org.cloudbus.cloudsim.power;

public class CloudDataCenterState {

    private double maxMips;
    private double availableMips;
    private double maxRam;
    private double availableRam;
    private double maxBw;
    private double availableBw;
    private double renewableEnergyPercentage;
    private double currentCdcUsagePercentage;

    public double getMaxMips() {
        return maxMips;
    }

    public void setMaxMips(double maxMips) {
        this.maxMips = maxMips;
    }

    public double getAvailableMips() {
        return availableMips;
    }

    public void setAvailableMips(double availableMips) {
        this.availableMips = availableMips;
    }

    public double getMaxRam() {
        return maxRam;
    }

    public void setMaxRam(double maxRam) {
        this.maxRam = maxRam;
    }

    public double getAvailableRam() {
        return availableRam;
    }

    public void setAvailableRam(double availableRam) {
        this.availableRam = availableRam;
    }

    public double getMaxBw() {
        return maxBw;
    }

    public void setMaxBw(double maxBw) {
        this.maxBw = maxBw;
    }

    public double getAvailableBw() {
        return availableBw;
    }

    public void setAvailableBw(double availableBw) {
        this.availableBw = availableBw;
    }

    public double getRenewableEnergyPercentage() {
        return renewableEnergyPercentage;
    }

    public void setRenewableEnergyPercentage(double renewableEnergyPercentage) {
        this.renewableEnergyPercentage = renewableEnergyPercentage;
    }

    public double getCurrentCdcUsagePercentage() {
        return currentCdcUsagePercentage;
    }

    public void setCurrentCdcUsagePercentage(double currentCdcUsagePercentage) {
        this.currentCdcUsagePercentage = currentCdcUsagePercentage;
    }
}
