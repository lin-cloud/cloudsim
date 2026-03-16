package org.cloudbus.cloudsim.power;

public class Constants {
    public final static String FUZZY_RULES_PATH = "C:/Users/usuario/Desktop/CloudSimFran/cloudsim-fran/modules/cloudsim-examples/src/main/resources/fcls/RenewableInterCDCMigrationExpertRules.fcl";
    public static final boolean ACTIVATE_RENEWABLE_REFRESH = true;//Activates the dynamic renewable power consumption in the CDCs
    public static final double REFRESH_PERIOD = 3600;//in seconds 3600 = 1h de tiempo
    //CUIDADO: estoy duplicando una constante en el simulador sabiendo q esta en el modulo de ejemplo, esto es peligroso
    //pero la razon en la no visibilidad desde el simulador de la clase de constrantes...si anado la dependencia en CloudSim
    //Eso provocaria una dependencia circular a es peor
    //TODO: modificar las llamadas desde el modulo examples para pasar las constantes al modulo de cloudsim
    public final static double SIMULATION_LIMIT = 4 * 60 * 60;//24 * 60 * 60
    public static final int[] RENEWABLE_ENERGY_DISTRIBUTION = {0,0,80,100};
    public static double LAST_TIME_RENEWABLE_WAS_CHANGED = 0.0;
}
