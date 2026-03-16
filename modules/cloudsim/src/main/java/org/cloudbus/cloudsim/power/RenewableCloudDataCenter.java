package org.cloudbus.cloudsim.power;

import java.util.List;

public class RenewableCloudDataCenter extends AbstractRenewableCloudDataCenter{

    public RenewableCloudDataCenter(double hostRenewableEnergyPercentage, List<RenewablePowerHost> renewablePowerHostsList) {
        super(hostRenewableEnergyPercentage,renewablePowerHostsList);
    }

    @Override
    public IcdcScheduler createScheduler(List<RenewablePowerHost> hostList) {
        IcdcScheduler scheduler  = new RenewableCdcScheduler(hostList);
        return scheduler;
    }

    public RenewableCloudDataCenter(IcdcScheduler scheduler, List<RenewablePowerHost> hostList, double currentRenewableEnergyPercentage) {
        super(scheduler, hostList, currentRenewableEnergyPercentage);
    }

    public String toString(){
        return super.toString();
    }

}
