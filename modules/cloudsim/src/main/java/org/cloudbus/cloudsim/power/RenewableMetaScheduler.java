package org.cloudbus.cloudsim.power;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.core.CloudSimTags;
import org.cloudbus.cloudsim.core.SimEvent;

import java.util.*;

/**
 * @author dseddiki
 */
public class RenewableMetaScheduler extends PowerDatacenter {

    private double[] solarEnergyDistributionDuringTheDay;//Distrb for 24h
    private double totalRenewableEnergyConsumed;
    private double makeSpan = 0.0;
    private List<MigrationsHistory> migrationsHistory;

    public RenewableMetaScheduler(
            String name,
            DatacenterCharacteristics characteristics,
            VmAllocationPolicy vmAllocationPolicy,
            List<Storage> storageList,
            double schedulingInterval) throws Exception {
        super(name, characteristics, vmAllocationPolicy, storageList, schedulingInterval);

        setPower(0.0);
        setDisableMigrations(false);
        setCloudletSubmitted(-1);
        setMigrationCount(0);
        migrationsHistory = new ArrayList<>();
    }


    public double[] getSolarEnergyDistributionDuringTheDay() {
        return solarEnergyDistributionDuringTheDay;
    }

    public void setSolarEnergyDistributionDuringTheDay(double[] solarEnergyDistributionDuringTheDay) {
        this.solarEnergyDistributionDuringTheDay = solarEnergyDistributionDuringTheDay;
    }

    public double getSolarPower(int hourOfTheDay){
        return solarEnergyDistributionDuringTheDay[hourOfTheDay];
    }

    @Override
    protected double updateCloudetProcessingWithoutSchedulingFutureEventsForce() {

        double currentTime = CloudSim.clock();
        double minTime = Double.MAX_VALUE;
        double timeDiff = currentTime - getLastProcessTime();
        double timeFrameDatacenterEnergy = 0.0;
        double timeFrameDatacenterRenewableEnergy = 0.0;

        Log.printLine("\n\n--------------------------------------------------------------\n\n");
        Log.formatLine("New resource usage for the time frame starting at %.2f:", currentTime);

        for (RenewablePowerHost host : this.<RenewablePowerHost> getHostList()) {
            Log.printLine();

            double time = host.updateVmsProcessing(currentTime); // inform VMs to update processing
            if (time < minTime) {
                minTime = time;
            }

            Log.formatLine(
                    "%.2f: [Cluster # %s][Renewable energy %s][Host #%d] utilization is %.2f%%",
                    currentTime,
                    host.getClusterName(),
                    host.getHostRenewableEnergyPercentage(),
                    host.getId(),
                    host.getUtilizationOfCpu() * 100);

        }

        if (timeDiff > 0) {
            Log.formatLine(
                    "\nEnergy consumption for the last time frame from %.2f to %.2f:",
                    getLastProcessTime(),
                    currentTime);

            for (RenewablePowerHost host : this.<RenewablePowerHost> getHostList()) {
                double previousUtilizationOfCpu = host.getPreviousUtilizationOfCpu();
                double utilizationOfCpu = host.getUtilizationOfCpu();
                double timeFrameHostEnergy = host.getEnergyLinearInterpolation(
                        previousUtilizationOfCpu,
                        utilizationOfCpu,
                        timeDiff);
                timeFrameDatacenterEnergy += timeFrameHostEnergy;
                host.setEnergyConsumed(host.getEnergyConsumed()+timeFrameHostEnergy);

                //Renewable V2
                host.setRenewableEnergyConsumed(host.getEnergyConsumed()*host.getHostRenewableEnergyPercentage()/100);
                timeFrameDatacenterRenewableEnergy += timeFrameHostEnergy * host.getHostRenewableEnergyPercentage()/100;

                /* REnewable version 1
                double timeFrameHostRenewableEnergy = this.getSolaPowerEnergyEstimationConsummedInTheHost(host,timeFrameHostEnergy);
                timeFrameDatacenterRenewableEnergy += timeFrameHostRenewableEnergy;
                host.setRenewableEnergyConsumed(host.getRenewableEnergyConsumed()+timeFrameHostRenewableEnergy);
                */
                Log.printLine();
                Log.formatLine(
                        "%.2f: [Cluster # %s][Renewable energy %s][Host #%d] utilization at %.2f was %.2f%%, now is %.2f%%",
                        currentTime,
                        host.getClusterName(),
                        host.getHostRenewableEnergyPercentage(),
                        host.getId(),
                        getLastProcessTime(),
                        previousUtilizationOfCpu * 100,
                        utilizationOfCpu * 100);
                Log.formatLine(
                        "%.2f: [Cluster # %s][Renewable energy %s][Host #%d] energy utilization is %.2f W*sec",
                        currentTime,
                        host.getClusterName(),
                        host.getHostRenewableEnergyPercentage(),
                        host.getId(),
                        timeFrameHostEnergy);

                Log.formatLine(
                        "%.2f: [Cluster # %s][Renewable energy %s][Host #%d] Total energy utilization is %.2f (W*sec) From which %.2f (W*sec) of Renewable energy",
                        currentTime,
                        host.getClusterName(),
                        host.getHostRenewableEnergyPercentage(),
                        host.getId(),
                        timeFrameHostEnergy,
                        timeFrameHostEnergy * host.getHostRenewableEnergyPercentage());
            }

            Log.formatLine(
                    "\n%.2f: Data center's energy is %.2f W*sec From which %.2f W*sec is Renewable -- Corresponding to %.2f \n",
                    currentTime,
                    timeFrameDatacenterEnergy,
                    timeFrameDatacenterRenewableEnergy,
                    timeFrameDatacenterRenewableEnergy/timeFrameDatacenterEnergy*100);
        }

        setPower(getPower() + timeFrameDatacenterEnergy);
        //Renewable V2
        setTotalRenewableEnergyConsumed(getTotalRenewableEnergyConsumed()+timeFrameDatacenterRenewableEnergy);
        //Renawable V1
        //setTotalRenewableEnergyConsumed(getTotalRenewableEnergyConsumed()+timeFrameDatacenterRenewableEnergy);

        checkCloudletCompletion();

        /** Remove completed VMs **/
        for (PowerHost host : this.<PowerHost> getHostList()) {
            for (Vm vm : host.getCompletedVms()) {
                getVmAllocationPolicy().deallocateHostForVm(vm);
                getVmList().remove(vm);
                Log.printLine("VM #" + vm.getId() + " has been deallocated from host #" + host.getId());
            }
        }

        Log.printLine();

        setLastProcessTime(currentTime);
        makeSpan = this.getLastProcessTime();

        return minTime;
    }

    private double getSolaPowerEnergyEstimationConsummedInTheHost(RenewablePowerHost host, double timeFrameHostEnergy) {

        double percentageOfRenewableEnergy  = host.getHostRenewableEnergyPercentage();
        double energyConsummedInTheHost = timeFrameHostEnergy;
        double renewableEnergyConsummed = energyConsummedInTheHost * (percentageOfRenewableEnergy/100);

        return renewableEnergyConsummed;
    }

    public double getTotalRenewableEnergyConsumed() {
        return totalRenewableEnergyConsumed;
    }

    public void setTotalRenewableEnergyConsumed(double totalRenewableEnergyConsumed) {
        this.totalRenewableEnergyConsumed = totalRenewableEnergyConsumed;
    }

    public double getMakeSpan() {
        return makeSpan;
    }

    public void setMakeSpan(double makeSpan) {
        this.makeSpan = makeSpan;
    }

    /**
     * Necesitamos sobreescribir este metodo q es originalemente de la clqse Datacenter (2 niveles mas arriba de esta)
     * Para poder muestrear las migraciones que se hacen desde y hacia los diferentes detacenters de las VM
     * @param ev
     * @param ack
     */
    @Override
    protected void processVmMigrate(SimEvent ev, boolean ack) {
        Object tmp = ev.getData();
        if (!(tmp instanceof Map<?, ?>)) {
            throw new ClassCastException("The data object must be Map<String, Object>");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> migrate = (HashMap<String, Object>) tmp;

        Vm vm = (Vm) migrate.get("vm");
        Host host = (Host) migrate.get("host");

        /**
         * En esta version sobreescrita de este metodo, anadimos los registros de las migraciones
         */
        Vm originalVm = vm;
        RenewablePowerHost destinationHost = (RenewablePowerHost) host;
        MigrationsHistory record = new MigrationsHistory(CloudSim.clock(), ((RenewablePowerHost) vm.getHost()).getClusterName(), destinationHost.getClusterName()
                , (int) ((RenewablePowerHost) vm.getHost()).getHostRenewableEnergyPercentage(), (int) destinationHost.getHostRenewableEnergyPercentage()
                , vm.getUid(), vm.getHost().getId(), destinationHost.getId() );


        getVmAllocationPolicy().deallocateHostForVm(vm);
        host.removeMigratingInVm(vm);
        boolean result = getVmAllocationPolicy().allocateHostForVm(vm, host);
        if (!result) {
            Log.printLine("[Datacenter.processVmMigrate] VM allocation to the destination host failed");
            System.exit(0);
        }

        if (ack) {
            int[] data = new int[3];
            data[0] = getId();
            data[1] = vm.getId();

            if (result) {
                data[2] = CloudSimTags.TRUE;
            } else {
                data[2] = CloudSimTags.FALSE;
            }
            sendNow(ev.getSource(), CloudSimTags.VM_CREATE_ACK, data);
        }

        Log.formatLine(
                "%.2f: Migration of VM #%d to Host #%d is completed",
                CloudSim.clock(),
                vm.getId(),
                host.getId());
        vm.setInMigration(false);
        /**
         * todo: crear una estructura donde podamos poner la evolucin de las migraciones
         * Necesito una lista por cada CDC con:
         *      Momento/tiempo de la muestra :  CloudSim.time()
         *      El datacenter en cuestion (dc0-1-2...)
         *      Energia renovable en el DC en ese
         *      Lista de las MVs en esete DC en este momento
         *      MV que se migra + Origen + Destino
         */
        if(Constants.ACTIVATE_RENEWABLE_REFRESH){
            migrationsHistory.add(record);
        }

    }

    public List<MigrationsHistory> getMigrationsHistory() {
        return migrationsHistory;
    }

    public void setMigrationsHistory(List<MigrationsHistory> migrationsHistory) {
        this.migrationsHistory = migrationsHistory;
    }
}
