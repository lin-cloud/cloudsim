package org.cloudbus.cloudsim.power;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

import java.util.*;
import java.util.stream.Collectors;

public class PowerVmAllocationPolicyMigrationRenewablePowerAware extends PowerVmAllocationPolicyMigrationAbstract {

    private double utilizationThreshold = 0.9;
    private double renewableHostThreshold = 0.3;
    private FrbsMetaScheduler metaScheduler;
    /**
     * Instantiates a new PowerVmAllocationPolicyMigrationAbstract.
     *
     * @param hostList          the host list
     * @param vmSelectionPolicy the vm selection policy
     */
    public PowerVmAllocationPolicyMigrationRenewablePowerAware(List<? extends Host> hostList,
                                                               PowerVmSelectionPolicy vmSelectionPolicy,
                                                               double parameter,
                                                               double renewableParameter
                                                                ) {
        super(hostList, vmSelectionPolicy);
        this.utilizationThreshold = parameter;
        this.renewableHostThreshold = renewableParameter;
        this.metaScheduler = new FrbsMetaScheduler();
    }

    @Override
    protected boolean isHostOverUtilized(PowerHost host) {
        addHistoryEntry(host, getUtilizationThreshold());
        double totalRequestedMips = 0;
        for (Vm vm : host.getVmList()) {
            totalRequestedMips += vm.getCurrentRequestedTotalMips();
        }
        double utilization = totalRequestedMips / host.getTotalMips();
        return utilization > getUtilizationThreshold();
    }

    protected void setUtilizationThreshold(double utilizationThreshold) {
        this.utilizationThreshold = utilizationThreshold;
    }


    protected double getUtilizationThreshold() {
        return utilizationThreshold;
    }

    @Override
    public PowerHost findHostForVm(Vm vm, Set<? extends Host> excludedHosts) {
        //long start = System.currentTimeMillis();
        double minPower = Double.MAX_VALUE;
        PowerHost allocatedHost = null;
        //Aplicamos la rotacion de los porcentajes de energia renovable
        List<RenewableCloudDataCenter> availableCdCList = super.getRenewableCloudDataCentersList();
        List<RenewablePowerHost> l = metaScheduler.rotateRenewableEnergyForNonFuzzyAlgorithms(availableCdCList);

        //List<RenewablePowerHost> orderedPowerHostList = orderRenewablePowerHostByRenewableEnergy(this.<RenewablePowerHost> getHostList());
        List<RenewablePowerHost> orderedPowerHostList = orderRenewablePowerHostByRenewableEnergy(l);
        for (PowerHost host : orderedPowerHostList) {
            if (excludedHosts.contains(host)) {
                continue;
            }
            RenewablePowerHost re =  (RenewablePowerHost) host;

            if (host.isSuitableForVm(vm)) {
                if (getUtilizationOfCpuMips(host) != 0 && isHostOverUtilizedAfterAllocation(host, vm)) {
                    continue;
                }

                try {
                    double powerAfterAllocation = getPowerAfterAllocation(host, vm);
                    //RenewablePowerHost rph = (RenewablePowerHost) host;
                    //if (powerAfterAllocation != -1 && rph.getHostRenewableEnergyPercentage() > getRenewableHostThreshold()*100) {
                    if (powerAfterAllocation != -1) {
                        double powerDiff = powerAfterAllocation - host.getPower();
                        if (powerDiff < minPower) {
                            minPower = powerDiff;
                            allocatedHost = host;
                        }
                    }
                } catch (Exception e) {
                }
            }
        }
        //long end = System.currentTimeMillis();
        //System.out.println("[INFO] findHostForVm time: " + (end - start));
        return allocatedHost;
    }

    private List<RenewablePowerHost> orderRenewablePowerHostByRenewableEnergy(List<RenewablePowerHost> hostList) {
        Collections.sort(hostList,new Comparator<RenewablePowerHost>() {
            @Override
            public int compare(RenewablePowerHost a1, RenewablePowerHost a2) {
                return (int) (a2.getHostRenewableEnergyPercentage() - a1.getHostRenewableEnergyPercentage());
            }
        });
        return hostList;
    }

    public double getRenewableHostThreshold() {
        return renewableHostThreshold;
    }

    public void setRenewableHostThreshold(double renewableHostThreshold) {
        this.renewableHostThreshold = renewableHostThreshold;
    }

}
