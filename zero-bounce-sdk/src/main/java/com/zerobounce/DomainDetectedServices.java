package com.zerobounce;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The {@code domain_detected_services} block returned with {@code domain_info}:
 * the integrations and the services detected on the domain.
 */
public class DomainDetectedServices {

    @NotNull
    @com.google.gson.annotations.JsonAdapter(value = StrictTypes.NullAsNoRows.class, nullSafe = false)
    private List<DetectedService> integrations = new ArrayList<>();

    @NotNull
    @com.google.gson.annotations.JsonAdapter(value = StrictTypes.NullAsNoRows.class, nullSafe = false)
    private List<DetectedService> services = new ArrayList<>();

    public @NotNull List<DetectedService> getIntegrations() {
        return integrations;
    }

    public void setIntegrations(@NotNull List<DetectedService> integrations) {
        this.integrations = integrations;
    }

    public @NotNull List<DetectedService> getServices() {
        return services;
    }

    public void setServices(@NotNull List<DetectedService> services) {
        this.services = services;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DomainDetectedServices that = (DomainDetectedServices) o;
        return Objects.equals(integrations, that.integrations) && Objects.equals(services, that.services);
    }

    @Override
    public int hashCode() {
        return Objects.hash(integrations, services);
    }

    @Override
    public String toString() {
        return "DomainDetectedServices{" +
                "integrations=" + integrations +
                ", services=" + services +
                '}';
    }
}
