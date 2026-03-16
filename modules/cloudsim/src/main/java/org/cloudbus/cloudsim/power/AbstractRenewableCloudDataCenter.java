package org.cloudbus.cloudsim.power;

import java.util.List;

public abstract class AbstractRenewableCloudDataCenter {

    private IcdcScheduler scheduler;
    private double currentRenewableEnergyPercentage;

    public AbstractRenewableCloudDataCenter(IcdcScheduler scheduler, List<RenewablePowerHost> hostList, double currentRenewableEnergyPercentage) {
        this.scheduler = createScheduler(hostList);
        this.currentRenewableEnergyPercentage = currentRenewableEnergyPercentage;
    }

    public AbstractRenewableCloudDataCenter(double currentRenewableEnergyPercentage,List<RenewablePowerHost> hostList) {
        this.currentRenewableEnergyPercentage = currentRenewableEnergyPercentage;
    }

    public abstract IcdcScheduler createScheduler(List<RenewablePowerHost> hostList);

    public IcdcScheduler getScheduler() {
        return scheduler;
    }

    public double getCurrentRenewableEnergyPercentage() {
        return currentRenewableEnergyPercentage;
    }

    public void setCurrentRenewableEnergyPercentage(double currentRenewableEnergyPercentage) {
        this.currentRenewableEnergyPercentage = currentRenewableEnergyPercentage;
    }

}
