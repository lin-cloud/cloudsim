package org.cloudbus.cloudsim.power;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

import java.util.List;
import java.util.Set;

public interface IMetaScheduler {

    RenewablePowerHost getTheMostSuitableCDCForVm(Vm vm, List<RenewableCloudDataCenter> dcList, Set<? extends Host> excludedHosts);

    boolean tryAllocatingVmToHost(Vm vm, RenewablePowerHost host, Set<? extends Host> excludedHosts);

}
