package org.cloudbus.cloudsim.power;

import java.util.Objects;

public class MigrationsHistory {

    private double migrationTime;
    private String cdcOrigin;
    private String cdcDestination;
    private int cdcOriginRenewablePercentage;
    private int cdcDestinationRenewablePercentage;
    private String vmUid;
    private int originHostId;
    private int destinationHostId;

    public MigrationsHistory(double migrationTime, String cdcOrigin, String cdcDestination, int cdcOriginRenewablePercentage, int cdcDestinationRenewablePercentage, String vmUid, int originHostId, int destinationHostId) {
        this.migrationTime = migrationTime;
        this.cdcOrigin = cdcOrigin;
        this.cdcDestination = cdcDestination;
        this.cdcOriginRenewablePercentage = cdcOriginRenewablePercentage;
        this.cdcDestinationRenewablePercentage = cdcDestinationRenewablePercentage;
        this.vmUid = vmUid;
        this.originHostId = originHostId;
        this.destinationHostId = destinationHostId;
    }

    public double getMigrationTime() {
        return migrationTime;
    }

    public void setMigrationTime(double migrationTime) {
        this.migrationTime = migrationTime;
    }

    public String getCdcOrigin() {
        return cdcOrigin;
    }

    public void setCdcOrigin(String cdcOrigin) {
        this.cdcOrigin = cdcOrigin;
    }

    public String getCdcDestination() {
        return cdcDestination;
    }

    public void setCdcDestination(String cdcDestination) {
        this.cdcDestination = cdcDestination;
    }

    public int getCdcOriginRenewablePercentage() {
        return cdcOriginRenewablePercentage;
    }

    public void setCdcOriginRenewablePercentage(int cdcOriginRenewablePercentage) {
        this.cdcOriginRenewablePercentage = cdcOriginRenewablePercentage;
    }

    public int getCdcDestinationRenewablePercentage() {
        return cdcDestinationRenewablePercentage;
    }

    public void setCdcDestinationRenewablePercentage(int cdcDestinationRenewablePercentage) {
        this.cdcDestinationRenewablePercentage = cdcDestinationRenewablePercentage;
    }

    public String getVmUid() {
        return vmUid;
    }

    public void setVmUid(String vmUid) {
        this.vmUid = vmUid;
    }

    public int getOriginHostId() {
        return originHostId;
    }

    public void setOriginHostId(int originHostId) {
        this.originHostId = originHostId;
    }

    public int getDestinationHostId() {
        return destinationHostId;
    }

    public void setDestinationHostId(int destinationHostId) {
        this.destinationHostId = destinationHostId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MigrationsHistory that = (MigrationsHistory) o;
        return Double.compare(that.migrationTime, migrationTime) == 0 && cdcOriginRenewablePercentage == that.cdcOriginRenewablePercentage && cdcDestinationRenewablePercentage == that.cdcDestinationRenewablePercentage && originHostId == that.originHostId && destinationHostId == that.destinationHostId && Objects.equals(cdcOrigin, that.cdcOrigin) && Objects.equals(cdcDestination, that.cdcDestination) && Objects.equals(vmUid, that.vmUid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(migrationTime, cdcOrigin, cdcDestination, cdcOriginRenewablePercentage, cdcDestinationRenewablePercentage, vmUid, originHostId, destinationHostId);
    }

    @Override
    public String toString() {
        return "MigrationsHistory{" +
                "migrationTime=" + migrationTime +
                ", cdcOrigin='" + cdcOrigin + '\'' +
                ", cdcDestination='" + cdcDestination + '\'' +
                ", cdcOriginRenewablePercentage=" + cdcOriginRenewablePercentage +
                ", cdcDestinationRenewablePercentage=" + cdcDestinationRenewablePercentage +
                ", vmUid='" + vmUid + '\'' +
                ", originHostId=" + originHostId +
                ", destinationHostId=" + destinationHostId +
                '}';
    }
}



