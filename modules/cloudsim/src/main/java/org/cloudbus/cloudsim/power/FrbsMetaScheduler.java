package org.cloudbus.cloudsim.power;

import net.sourceforge.jFuzzyLogic.FIS;
import net.sourceforge.jFuzzyLogic.rule.Variable;
import org.antlr.runtime.RecognitionException;
import org.apache.commons.lang3.ArrayUtils;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.core.CloudSim;

import java.util.*;
import java.util.stream.Collectors;

public class FrbsMetaScheduler implements IMetaScheduler {
    List<FrbsAnswer> answers;
    int[] renewableDistrib = Constants.RENEWABLE_ENERGY_DISTRIBUTION;
    private FIS fis;
    private double minPower;

    public FrbsMetaScheduler(String pathForFCLRules, String FisFromString, String getFisFromStringOrFromPath) {
        if (getFisFromStringOrFromPath.equals("1")) {
            String fileName = Constants.FUZZY_RULES_PATH;
            this.fis = FIS.load(fileName, true);
            if (fis == null) System.err.println("Can't load file: '" + fileName + "'");
        } else {
            try {
                fis = FIS.createFromString(FisFromString, true);
            } catch (RecognitionException e) {
                e.printStackTrace();
            }
        }
    }


    public FrbsMetaScheduler() {

    }

    public FIS getFis() {
        return fis;
    }

    public void setFis(FIS fis) {
        this.fis = fis;
    }

    /**
     * Este metodo es muy importante para la selecion con FRBS de los hosts idoneos para las VMs
     * Hay que optimizarlo mucho mas
     *
     * @param vm
     * @param dcList
     * @param excludedHosts
     * @return
     */
    @Override
    public RenewablePowerHost getTheMostSuitableCDCForVm(Vm vm, List<RenewableCloudDataCenter> dcList, Set<? extends Host> excludedHosts) {
        this.minPower = Double.MAX_VALUE;
        answers = new ArrayList<>();
        List<RenewableCloudDataCenter> newDcList = getRenewableCloudDataCenters(dcList);
        RenewablePowerHost candidateHostForVm = findTheFistHostCapableOfHostingtheCurrentVMwithFRBS(vm, excludedHosts, newDcList);
        return candidateHostForVm;
    }

    private List<FrbsAnswer> getAndSortFrbsAnswers() {
        long end;
        long start;
        start = System.currentTimeMillis();
        List<FrbsAnswer> list = answers.stream()
                .filter(frbsAnswer -> frbsAnswer.isHasTheHostCapacityForTheVm() == true)
                .sorted((o1, o2) -> (int) (o2.getHost().getHostRenewableEnergyPercentage() - o1.getHost().getHostRenewableEnergyPercentage()))
                .collect(Collectors.toList());
        end = System.currentTimeMillis();
        //System.out.println("[INFO] Sorting and collecting the answers: " + (end - start));
        return list;
    }

    /**
     * Esta es la version (Previa) --> estoy experimentando con la que esta justo despues
     * @param vm
     * @param excludedHosts
     * @param newDcList
     * @return
     */
    private RenewablePowerHost findTheFistHostCapableOfHostingtheCurrentVMwithFRBS_back(Vm vm, Set<? extends Host> excludedHosts, List<RenewableCloudDataCenter> newDcList) {


        List<RenewablePowerHost> mergedHostList = new ArrayList<>();
        newDcList.stream().forEach(dc -> mergedHostList.addAll(dc.getScheduler().getManagedHosts()));
        List<RenewablePowerHost>newOrderedList = mergedHostList.stream().sorted((o1, o2) -> (int) (o2.getHostRenewableEnergyPercentage()-o1.getHostRenewableEnergyPercentage())).collect(Collectors.toList());
        newOrderedList = mergedHostList;
        PowerHost candidateHostForVm = newOrderedList.parallelStream()
                .filter(ph -> {//Call FRBS
                    //return findFirstHostSuitableAndAvailable((RenewablePowerHost) ph, vm, getFis(), excludedHosts);
                    return findFirstHostSuitableAndAvailable((RenewablePowerHost) ph, vm, getFis(), excludedHosts);
                })
                .findFirst().orElse(null);
        return (RenewablePowerHost) candidateHostForVm;

    }
    /**
     * Intentamos seleccionar el primer host que tenga una respuesta positiva del FRBS y que tenga capacidad de albergar la VM
     * Esto ha rebajado casi 9 veces los tiempos de busqueda
     *
     * @return
     */
    private RenewablePowerHost findTheFistHostCapableOfHostingtheCurrentVMwithFRBS(Vm vm, Set<? extends Host> excludedHosts, List<RenewableCloudDataCenter> newDcList) {
       //Obtenemos todos los hosts de todos los DCs para evaluarlos luego
        //List<RenewablePowerHost> mergedHostList = Collections.synchronizedList(new ArrayList<>());
        List<RenewablePowerHost> mergedHostList = new ArrayList<>();
        newDcList.stream().forEach(dc -> mergedHostList.addAll(dc.getScheduler().getManagedHosts()));
        //List<RenewablePowerHost> ordered = mergedHostList.stream().sorted((o1, o2) -> (int) (o2.getHostRenewableEnergyPercentage()-o1.getHostRenewableEnergyPercentage())).collect(Collectors.toList());
        //RenewablePowerHost candidateHostForVm1 = getRenewablePowerHost(vm, excludedHosts, ordered);
        List<RenewableCloudDataCenter> ordered = newDcList.stream().sorted((o1, o2) -> (int) (o2.getCurrentRenewableEnergyPercentage()-o1.getCurrentRenewableEnergyPercentage())).collect(Collectors.toList());
        RenewablePowerHost candidateHostForVm1 = null;
        //TODO: hacer q se busque en los 4 DCs en paralelo con multithreading
        for (RenewableCloudDataCenter dc: ordered) {
            candidateHostForVm1 = getRenewablePowerHost(vm, excludedHosts, dc.getScheduler().getManagedHosts());
            if (candidateHostForVm1 != null)
                break;
        }
        if (candidateHostForVm1 != null) return candidateHostForVm1;
        return null;
    }

    private RenewablePowerHost getRenewablePowerHost(Vm vm, Set<? extends Host> excludedHosts, List<RenewablePowerHost> mergedHostList) {
        PowerHost candidateHostForVm;
        //System.out.println("Available Processors : "+Runtime.getRuntime().availableProcessors());
        //1 Filter for extremely_suitable and return it if it exists
        candidateHostForVm = mergedHostList.stream()
                .filter(ph -> findFirstHostSuitableAndAvailableV2((RenewablePowerHost) ph, vm, getFis(), excludedHosts, "extremely_suitable"))
                //.sorted((o1, o2) -> (int) (o2.getHostRenewableEnergyPercentage()-o1.getHostRenewableEnergyPercentage()))
                .findFirst()
                .orElse(null);
        if (candidateHostForVm != null)
            return (RenewablePowerHost) candidateHostForVm;
        //2 then Filter for very_suitable and return it if it exists
        candidateHostForVm = mergedHostList.stream()
                .filter(ph -> findFirstHostSuitableAndAvailableV2((RenewablePowerHost) ph, vm, getFis(), excludedHosts, "very_suitable"))
                //.sorted((o1, o2) -> (int) (o2.getHostRenewableEnergyPercentage()-o1.getHostRenewableEnergyPercentage()))
                .findFirst()
                .orElse(null);
        if (candidateHostForVm != null)
            return (RenewablePowerHost) candidateHostForVm;

        //3 then Filter for suitable and return it if it exists
        candidateHostForVm = mergedHostList.stream()
                .filter(ph -> findFirstHostSuitableAndAvailableV2((RenewablePowerHost) ph, vm, getFis(), excludedHosts, "suitable"))
                //.sorted((o1, o2) -> (int) (o2.getHostRenewableEnergyPercentage()-o1.getHostRenewableEnergyPercentage()))
                .findFirst()
                .orElse(null);
        if (candidateHostForVm != null)
            return (RenewablePowerHost) candidateHostForVm;

        //4 then Filter for not_suitable and return it if it exists
        candidateHostForVm = mergedHostList.stream()
                .filter(ph -> findFirstHostSuitableAndAvailableV2((RenewablePowerHost) ph, vm, getFis(), excludedHosts, "not_suitable"))
                //.sorted((o1, o2) -> (int) (o2.getHostRenewableEnergyPercentage()-o1.getHostRenewableEnergyPercentage()))
                .findFirst()
                .orElse(null);
        if (candidateHostForVm != null)
            return (RenewablePowerHost) candidateHostForVm;

        //5 then Filter for not_very_suitable and return it if it exists
        candidateHostForVm = mergedHostList.stream()
                .filter(ph -> findFirstHostSuitableAndAvailableV2((RenewablePowerHost) ph, vm, getFis(), excludedHosts, "not_very_suitable"))
                //.sorted((o1, o2) -> (int) (o2.getHostRenewableEnergyPercentage()-o1.getHostRenewableEnergyPercentage()))
                .findFirst()
                .orElse(null);
        if (candidateHostForVm != null)
            return (RenewablePowerHost) candidateHostForVm;
        return null;
    }

    private List<RenewableCloudDataCenter> getRenewableCloudDataCenters(List<RenewableCloudDataCenter> dcList) {
        List<RenewableCloudDataCenter> newDcList = refreshRenewableEnergyInCDCs(dcList);
        return newDcList;
    }

    public boolean findFirstHostSuitableAndAvailableV2(RenewablePowerHost renewablePowerHost, Vm vm, FIS fis, Set<? extends Host> excludedHosts, String suitableOutcome) {
        FrbsAnswer answer = evaluateHostForVm(renewablePowerHost, vm, fis, excludedHosts);
        boolean cond = suitableOutcome.equals(answer.getFuzzyAnswer());
        if (answer.isHasTheHostCapacityForTheVm() && cond) {
            return true;
        } else {
            return false;
        }
    }

    public boolean findFirstHostSuitableAndAvailable(RenewablePowerHost renewablePowerHost, Vm vm, FIS fis, Set<? extends Host> excludedHosts) {
        FrbsAnswer answer = evaluateHostForVm(renewablePowerHost, vm, fis, excludedHosts);
        //boolean cond = suitableOutcome.equals(answer.getFuzzyAnswer());
        //if (answer.isHasTheHostCapacityForTheVm() && cond) {
        if (answer.isHasTheHostCapacityForTheVm()) {
            return true;
        } else {
            return false;
        }
    }

    public List<RenewableCloudDataCenter> refreshRenewableEnergyInCDCs(List<RenewableCloudDataCenter> dcList) {
        double currentTime = CloudSim.clock();
        List<RenewableCloudDataCenter> list = new ArrayList<>();
        list = dcList;
        if (currentTime != Constants.LAST_TIME_RENEWABLE_WAS_CHANGED && Constants.ACTIVATE_RENEWABLE_REFRESH && (int) currentTime % (int) Constants.REFRESH_PERIOD == 0) {
            //Este if gestiona el cambio de fin de intervalo de una iteracion a otra para resetear el ultimo tiempo q hubo modificacion
            if (!((int) Constants.LAST_TIME_RENEWABLE_WAS_CHANGED + (int) Constants.REFRESH_PERIOD == (int) Constants.SIMULATION_LIMIT)) {//-(int)Constants.REFRESH_PERIOD
                list = updateTheRenewableEnergyInCDC(dcList);
            }
            Constants.LAST_TIME_RENEWABLE_WAS_CHANGED = currentTime;
        }
        return list;
    }

    //Todo O(n) noooooooo
    private List<RenewableCloudDataCenter> updateTheRenewableEnergyInCDC(List<RenewableCloudDataCenter> dcList) {
        int size = dcList.size();
        for (int i = 0; i < size; i++) {
            renewableDistrib[i] = (int) dcList.get(i).getScheduler().getManagedHosts().get(0).getHostRenewableEnergyPercentage();
        }
        int aux = -1;
        for (int i = 0; i < size - 1; i++) {
            if (i == 0) {
                aux = renewableDistrib[0];
                renewableDistrib[i] = renewableDistrib[i + 1];
            } else {
                renewableDistrib[i] = renewableDistrib[i + 1];
            }
        }
        if (aux != -1) renewableDistrib[size - 1] = aux;

        int[] backup = ArrayUtils.addAll(renewableDistrib);
        dcList.stream().forEach(rCDC -> {
            final int percentage = renewableDistrib[0];
            renewableDistrib = ArrayUtils.remove(renewableDistrib, 0);
            rCDC.setCurrentRenewableEnergyPercentage(percentage);
            rCDC.getScheduler().getManagedHosts().stream().forEach(rPH -> {
                rPH.setHostRenewableEnergyPercentage(percentage);
            });
        });
        renewableDistrib = ArrayUtils.addAll(backup);
        return dcList;
    }

    @Override
    public boolean tryAllocatingVmToHost(Vm vm, RenewablePowerHost host, Set<? extends Host> excludedHosts) {
        boolean isHostSuitableForVm = false;
        PowerVmAllocationPolicyMigrationFuzzyRenewable frbsPolicy = new PowerVmAllocationPolicyMigrationFuzzyRenewable();
        if (!excludedHosts.contains(host)) {
            if (host.isSuitableForVm(vm)) {
                if (!(frbsPolicy.getUtilizationOfCpuMips(host) != 0 && frbsPolicy.isHostOverUtilizedAfterAllocation(host, vm))) {
                    try {
                        double powerAfterAllocation = frbsPolicy.getPowerAfterAllocation(host, vm);
                        if (powerAfterAllocation != -1) {
                            double powerDiff = powerAfterAllocation - host.getPower();
                            isHostSuitableForVm = true;
                            if (powerDiff < minPower) {
                                minPower = powerDiff;
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("[Error] It seems that there is a problem allocating the current VM to a host!!");
                        isHostSuitableForVm = false;
                    }
                }
            }

        }


        return isHostSuitableForVm;
    }

    private FrbsAnswer evaluateHostForVm(RenewablePowerHost host, Vm vm, FIS fis, Set<? extends Host> excludedHosts) {
        long start, end;
        start = System.currentTimeMillis();
        FrbsAnswer answer;
        boolean hasTheHostCapacityForTheVm;
        fis.setVariable("host_cdc_renewable_efficiency", host.getHostRenewableEnergyPercentage() / 100);
        fis.setVariable("host_computational_capacity", host.getMaxAvailableMips() / host.getMaxAvailableMips());
        fis.setVariable("host_computational_availability", host.getAvailableMips() / host.getMaxAvailableMips());
        fis.setVariable("vm_computational_max_needs", vm.getCurrentRequestedMaxMips() / vm.getCurrentRequestedMaxMips());
        fis.setVariable("vm_computational_actual_needs", vm.getCurrentRequestedTotalMips() / vm.getCurrentRequestedMaxMips());
        fis.evaluate();
        //boolean cond1 = "extremely_suitable".equals(answer.getFuzzyAnswer()) || "very_suitable".equals(answer.getFuzzyAnswer()) || "suitable".equals(answer.getFuzzyAnswer());.evaluate();
        Variable host_eligibility = fis.getVariable("host_eligibility");
        hasTheHostCapacityForTheVm = tryAllocatingVmToHost(vm, host, excludedHosts);
        answer = new FrbsAnswer(vm, host, host_eligibility, hasTheHostCapacityForTheVm);
        //todo: Programar un metodo que me muestree la evolucion del sentido de las migraciones cuando cambia la ER en los CDCs
        //MuestreaCembioDeSentidoDeLasMigraciones(Vm,Host)-->loguea los cambios

        end = System.currentTimeMillis();
        //System.out.println("[INFO] evaluateHostForVm time: " + (end - start));
        //System.out.println(answer.toString());
        //JFuzzyChart.get().chart(fis);
        //fis.getVariable("host_eligibility");
        return answer;
    }

    public List<RenewablePowerHost> rotateRenewableEnergyForNonFuzzyAlgorithms(List<RenewableCloudDataCenter> availableCdCList) {
        List<RenewableCloudDataCenter> newDcList = refreshRenewableEnergyInCDCs(availableCdCList);
        List<RenewablePowerHost> l = new ArrayList<>();
        newDcList.stream().forEach(renewableCloudDataCenter -> {
            l.addAll(renewableCloudDataCenter.getScheduler().getManagedHosts());
        });
        return l;
    }

}
