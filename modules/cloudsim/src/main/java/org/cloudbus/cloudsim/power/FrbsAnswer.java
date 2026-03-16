package org.cloudbus.cloudsim.power;

import net.sourceforge.jFuzzyLogic.rule.Variable;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.OptionalDouble;

public class FrbsAnswer {

    private RenewablePowerHost host;
    private Vm vm;
    private String fuzzyAnswer;
    private boolean hasTheHostCapacityForTheVm;
    private ArrayList<String> eligibility;


    public FrbsAnswer(Vm vm,RenewablePowerHost host,Variable host_eligibility,boolean hasTheHostCapacityForTheVm) {
        this.host = host;
        this.vm = vm;
        this.eligibility = new ArrayList<>();
        this.eligibility.add("not_very_suitable");
        this.eligibility.add("not_suitable");
        this.eligibility.add("suitable");
        this.eligibility.add("very_suitable");
        this.eligibility.add("extremely_suitable");
        this.fuzzyAnswer = getFrbsAnswer(host_eligibility);
        this.hasTheHostCapacityForTheVm = hasTheHostCapacityForTheVm;
    }

    public String toString(){
        return "The VM (id) : "+ vm.getId()+" - CPU: "+vm.getCurrentRequestedTotalMips()+" - RAM: "+vm.getCurrentRequestedRam()
                +" is "+fuzzyAnswer+" for the host : "+host.getId()+"-CPU1: "+host.getPeList().get(0).getPeProvisioner().getAvailableMips()+"-CPU1: "+host.getPeList().get(1).getPeProvisioner().getAvailableMips()+"-RAM: "+host.getRamProvisioner().getAvailableRam()
                +" in the cluster: "+ host.getClusterName()
                +" - HOST Capacity for VM: "+isHasTheHostCapacityForTheVm();
    }

    private String getFrbsAnswer(Variable host_eligibility) {
        ArrayList<Double> elj = new ArrayList<Double>();
        if(host_eligibility!=null) {
            host_eligibility.getMembership("not_very_suitable");
            elj.add(host_eligibility.getMembership("not_very_suitable"));
            elj.add(host_eligibility.getMembership("not_suitable"));
            elj.add(host_eligibility.getMembership("suitable"));
            elj.add(host_eligibility.getMembership("very_suitable"));
            elj.add(host_eligibility.getMembership("extremely_suitable"));
            int max = elj.indexOf(Collections.max(elj));
            return this.eligibility.get(max);
        }else{
            return null;
        }
    }
    public RenewablePowerHost getHost() {
        return host;
    }

    public void setHost(RenewablePowerHost host) {
        this.host = host;
    }

    public Vm getVm() {
        return vm;
    }

    public void setVm(Vm vm) {
        this.vm = vm;
    }

    public ArrayList<String> getEligibility() {
        return eligibility;
    }

    public String getFuzzyAnswer() {
        return fuzzyAnswer;
    }

    public boolean isHasTheHostCapacityForTheVm() {
        return hasTheHostCapacityForTheVm;
    }

    public void setHasTheHostCapacityForTheVm(boolean hasTheHostCapacityForTheVm) {
        this.hasTheHostCapacityForTheVm = hasTheHostCapacityForTheVm;
    }

}
