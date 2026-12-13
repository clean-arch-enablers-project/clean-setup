package com.cae.clean_setup.specifics;

import com.cae.clean_autofeatures.autoretry.AutoretryConfiguration;
import com.cae.clean_trier.retry.RetrySubscriber;

/**
 * Configures application-wide Trier retry notifications.
 */
public class CleanAutoretrySetup implements CleanSetupArea {

    /**
     * The setup area backed by the shared autofeature configuration.
     */
    public static final CleanAutoretrySetup SINGLETON = new CleanAutoretrySetup(
            AutoretryConfiguration.SINGLETON
    );

    private final AutoretryConfiguration configuration;

    /**
     * Creates a setup area backed by the supplied configuration.
     *
     * @param configuration the autofeature configuration to update
     */
    public  CleanAutoretrySetup(AutoretryConfiguration configuration) {
        this.configuration = configuration;
    }

    /**
     * Registers an observer of permitted Trier retries. Subscribers run synchronously before the retry delay.
     *
     * @param subscriber the observer to register
     * @return this setup area for further configuration
     */
    public CleanAutoretrySetup addRetrySubscriber(RetrySubscriber subscriber){
        this.configuration.addRetrySubscriber(subscriber);
        return this;
    }

}
