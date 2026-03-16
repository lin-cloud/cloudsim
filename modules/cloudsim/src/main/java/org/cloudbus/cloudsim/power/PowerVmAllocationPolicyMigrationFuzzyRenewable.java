package org.cloudbus.cloudsim.power;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

import java.util.*;

public class PowerVmAllocationPolicyMigrationFuzzyRenewable extends PowerVmAllocationPolicyMigrationAbstract{
    private double utilizationThreshold = 0.9;
    private double renewableHostThreshold = 0.3;
    private FrbsMetaScheduler metaScheduler;
    private String fisStr;

    /**
     * Instantiates a new PowerVmAllocationPolicyMigrationAbstract.
     *
     * @param hostList          the host list
     * @param vmSelectionPolicy the vm selection policy
     */
    public PowerVmAllocationPolicyMigrationFuzzyRenewable(List<? extends Host> hostList,
                                                               PowerVmSelectionPolicy vmSelectionPolicy,
                                                               double parameter,
                                                               double renewableParameter) {
        super(hostList, vmSelectionPolicy);
        this.utilizationThreshold = parameter;
        this.renewableHostThreshold = renewableParameter;
        //1 for fis file and 2 for incoming string with fis description
        this.metaScheduler = new FrbsMetaScheduler(Constants.FUZZY_RULES_PATH, fisStr, "1");
    }

    public PowerVmAllocationPolicyMigrationFuzzyRenewable(List<? extends Host> hostList,
                                                          PowerVmSelectionPolicy vmSelectionPolicy,
                                                          String fisStr,
                                                          double parameter,
                                                          double renewableParameter) {
        super(hostList, vmSelectionPolicy);
        this.utilizationThreshold = parameter;
        this.renewableHostThreshold = renewableParameter;
        //1 for fis file and 2 for incoming string with fis description
        this.metaScheduler = new FrbsMetaScheduler(Constants.FUZZY_RULES_PATH, fisStr, "2");
    }

    public PowerVmAllocationPolicyMigrationFuzzyRenewable() {
        super(new ArrayList<>(), new PowerVmSelectionPolicy() {
            @Override
            public Vm getVmToMigrate(PowerHost host) {
                return null;
            }
        });

    }

    /**
     * The implementation that we propose is using a threshold to identify the
     * overutilization of a host
     * @param host the host
     * @return
     */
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

    @Override
    public PowerHost findHostForVm(Vm vm, Set<? extends Host> excludedHosts) {
        List<RenewableCloudDataCenter> availableCdCList = super.getRenewableCloudDataCentersList();
        long end;
        long start;
        start = System.currentTimeMillis();
        RenewablePowerHost theMostSuitableCDCForVm = this.metaScheduler.getTheMostSuitableCDCForVm(vm, availableCdCList, excludedHosts);
        end = System.currentTimeMillis();
        //System.out.println("findHostForVm(Vm vm, Set<? extends Host> excludedHosts): " + (end - start));
        return theMostSuitableCDCForVm;
    }

    public double getUtilizationThreshold() {
        return utilizationThreshold;
    }

    public void setUtilizationThreshold(double utilizationThreshold) {
        this.utilizationThreshold = utilizationThreshold;
    }

    public double getRenewableHostThreshold() {
        return renewableHostThreshold;
    }

    public void setRenewableHostThreshold(double renewableHostThreshold) {
        this.renewableHostThreshold = renewableHostThreshold;
    }

}
