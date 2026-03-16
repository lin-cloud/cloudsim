package org.cloudbus.cloudsim.power;

import org.cloudbus.cloudsim.Vm;

import java.util.List;

public class RenewableCdcScheduler implements IcdcScheduler {
    private List<RenewablePowerHost> managedHosts;

    public RenewableCdcScheduler(List<RenewablePowerHost> hostList) {

        this.managedHosts = hostList;
    }

    @Override
    public List<Vm> getVmsCandidatesForMigration(List<RenewablePowerHost> hostList) {
        return null;
    }

    @Override
    public CloudDataCenterState getCurrentCloudDataCenterState(List<RenewablePowerHost> hostList) {
        return null;
    }

    @Override
    public List<RenewablePowerHost> getManagedHosts() {
        return managedHosts;
    }

    @Override
    public void setManagedHosts(List<RenewablePowerHost> managedHosts) {
        this.managedHosts = managedHosts;
    }
}
