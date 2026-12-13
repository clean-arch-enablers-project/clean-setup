package com.cae.clean_setup.specifics;

import com.cae.clean_env_vars.EnvVarProvider;
import com.cae.clean_env_vars.EnvVarProviderChain;
import com.cae.clean_mapped_exceptions.specifics.InternalMappedException;
import com.cae.clean_setup.CleanSetup;

/** Registers Clean Env Vars providers in fallback order during application startup. */
public final class CleanEnvVarsSetup implements CleanSetupArea {

    /** The setup area backed by the application-wide provider chain. */
    public static final CleanEnvVarsSetup SINGLETON = new CleanEnvVarsSetup(EnvVarProviderChain.SINGLETON);

    private final EnvVarProviderChain chain;

    CleanEnvVarsSetup(EnvVarProviderChain chain) {
        this.chain = chain;
    }

    /**
     * Appends a custom provider unless already registered. The process environment always comes first.
     *
     * @param provider the provider to register
     * @return this setup area for further configuration
     * @throws InternalMappedException if the chain is locked or the provider is null
     */
    public CleanEnvVarsSetup addProvider(EnvVarProvider provider) {
        chain.add(provider);
        return this;
    }

    /**
     * Permanently freezes provider registration and returns to the shared facade.
     * Repeated calls are safe. Lookups continue to read current values.
     *
     * @return {@link CleanSetup#SINGLETON}
     */
    @Override
    public CleanSetup done() {
        chain.lock();
        return CleanSetupArea.super.done();
    }
}
