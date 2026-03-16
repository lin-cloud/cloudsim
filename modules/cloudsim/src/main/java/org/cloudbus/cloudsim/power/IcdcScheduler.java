package org.cloudbus.cloudsim.power;

import org.cloudbus.cloudsim.Vm;
import java.util.List;

public interface IcdcScheduler {

    public List<Vm> getVmsCandidatesForMigration(List<RenewablePowerHost> hostList);
    public CloudDataCenterState getCurrentCloudDataCenterState(List<RenewablePowerHost> hostList);
    public List<RenewablePowerHost> getManagedHosts();
    public void setManagedHosts(List<RenewablePowerHost> managedHosts);
}
