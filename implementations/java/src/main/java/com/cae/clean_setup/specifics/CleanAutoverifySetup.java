package com.cae.clean_setup.specifics;

import com.cae.clean_autofeatures.autoverify.AutoverifyConfiguration;
import com.cae.clean_autofeatures.autoverify.VerificationMode;

/**
 * Configures the input verification mode.
 */
public class CleanAutoverifySetup implements CleanSetupArea {

    /**
     * The setup area backed by the shared autofeature configuration.
     */
    public static final CleanAutoverifySetup SINGLETON = new CleanAutoverifySetup(
            AutoverifyConfiguration.SINGLETON
    );

    private final AutoverifyConfiguration configuration;

    /**
     * Creates a setup area backed by the supplied configuration.
     *
     * @param configuration the autofeature configuration to update
     */
    public CleanAutoverifySetup(AutoverifyConfiguration configuration) {
        this.configuration = configuration;
    }

    /**
     * Sets whether verification stops at the first failure or collects failures.
     *
     * @param verificationMode the verification mode to use
     * @return this setup area for further configuration
     */
    public CleanAutoverifySetup verificationMode(VerificationMode verificationMode){
        this.configuration.setVerificationMode(verificationMode);
        return this;
    }



}
