package org.cloudbus.cloudsim.power;

import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.VmScheduler;
import org.cloudbus.cloudsim.power.models.PowerModel;
import org.cloudbus.cloudsim.provisioners.BwProvisioner;
import org.cloudbus.cloudsim.provisioners.RamProvisioner;

import java.util.List;

public class RenewablePowerHost extends PowerHostUtilizationHistory{

    private double hostRenewableEnergyPercentage;
    private double energyConsumed = 0.0;
    private double renewableEnergyConsumed = 0.0;
    private String clusterName;
    private int borrame;
    /**
     * Instantiates a new PowerHost.
     *
     * @param id             the id of the host
     * @param ramProvisioner the ram provisioner
     * @param bwProvisioner  the bw provisioner
     * @param storage        the storage capacity
     * @param peList         the host's PEs list
     * @param vmScheduler    the VM scheduler
     * @param powerModel
     */
    public RenewablePowerHost(int id, RamProvisioner ramProvisioner, BwProvisioner bwProvisioner,
                              long storage, List<? extends Pe> peList, VmScheduler vmScheduler, PowerModel powerModel,
                              double hostRenewableEnergyPercentage, String clusterName) {
        super(id, ramProvisioner, bwProvisioner, storage, peList, vmScheduler, powerModel);
        this.hostRenewableEnergyPercentage = hostRenewableEnergyPercentage;
        this.clusterName = clusterName;
    }

    public double getHostRenewableEnergyPercentage() {
        return hostRenewableEnergyPercentage;
    }

    public void setHostRenewableEnergyPercentage(double hostRenewableEnergyPercentage) {
        this.hostRenewableEnergyPercentage = hostRenewableEnergyPercentage;
    }

    public String getClusterName() {
        return clusterName;
    }

    public void setClusterName(String clusterName) {
        this.clusterName = clusterName;
    }

    public double getRenewableEnergyConsumed() {
        return renewableEnergyConsumed;
    }

    public void setRenewableEnergyConsumed(double renewableEnergyConsumed) {
        this.renewableEnergyConsumed = renewableEnergyConsumed;
    }

    public double getEnergyConsumed() {
        return energyConsumed;
    }

    public void setEnergyConsumed(double energyConsumed) {
        this.energyConsumed = energyConsumed;
    }




}
