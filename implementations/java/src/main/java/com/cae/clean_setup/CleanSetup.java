package com.cae.clean_setup;

import com.cae.clean_autofeatures.autolog.AutologEngine;
import com.cae.clean_autofeatures.autometrics.AutometricsEngine;
import com.cae.clean_autofeatures.autonotify.AutonotifyEngine;
import com.cae.clean_autofeatures.autoverify.AutoverifyEngine;
import com.cae.clean_setup.specifics.*;

/**
 * Configures environment variable providers and shared autofeatures, and enables execution-context hooks.
 * Configure features during application startup, before workflows read the repository.
 */
public final class CleanSetup {

    /**
     * The facade backed by the application-wide execution-context repository.
     */
    public static final CleanSetup SINGLETON = new CleanSetup(ExecutionContextBasedAutofeaturesRepository.SINGLETON);

    /**
     * Creates a facade that uses the supplied repository and the shared feature settings.
     *
     * @param repository the repository in which to enable execution-context hooks
     */
    public CleanSetup(ExecutionContextBasedAutofeaturesRepository repository) {
        this.execBasedAutofeaturesRepository = repository;
    }

    private final ExecutionContextBasedAutofeaturesRepository execBasedAutofeaturesRepository;

    /**
     * Opens the application-wide environment variable provider chain without enabling any hooks.
     * Register all providers before calling {@link CleanEnvVarsSetup#done()}, which locks the chain.
     *
     * @return the shared environment variable setup area
     */
    public CleanEnvVarsSetup envVars(){
        return CleanEnvVarsSetup.SINGLETON;
    }

    /**
     * Opens configuration for shared authorization retrievers.
     *
     * @return the shared authorization setup area
     */
    public CleanAutoauthSetup autoauth(){
        return CleanAutoauthSetup.SINGLETON;
    }

    /**
     * Opens the placeholder for future cache configuration.
     *
     * @return a new cache setup placeholder
     */
    public CleanAutocacheSetup autocache(){
        return new CleanAutocacheSetup();
    }

    /**
     * Enables the logging hook immediately and opens its shared configuration.
     *
     * @return the shared logging setup area
     */
    public CleanAutologSetup autolog(){
        this.execBasedAutofeaturesRepository.enable(AutologEngine.SINGLETON);
        return CleanAutologSetup.SINGLETON;
    }

    /**
     * Enables the metrics hook immediately and opens its shared configuration.
     *
     * @return the shared metrics setup area
     */
    public CleanAutometricsSetup autometrics(){
        this.execBasedAutofeaturesRepository.enable(AutometricsEngine.SINGLETON);
        return CleanAutometricsSetup.SINGLETON;
    }

    /**
     * Enables the notification hook immediately and opens its shared configuration.
     *
     * @return the shared notification setup area
     */
    public CleanAutonotifySetup autonotify(){
        this.execBasedAutofeaturesRepository.enable(AutonotifyEngine.SINGLETON);
        return CleanAutonotifySetup.SINGLETON;
    }

    /**
     * Opens configuration for application-wide retry subscriptions.
     *
     * @return the shared retry setup area
     */
    public CleanAutoretrySetup autoretry(){
        return CleanAutoretrySetup.SINGLETON;
    }

    /**
     * Enables the input verification hook immediately and opens its shared configuration.
     *
     * @return the shared verification setup area
     */
    public CleanAutoverifySetup autoverify(){
        this.execBasedAutofeaturesRepository.enable(AutoverifyEngine.SINGLETON);
        return CleanAutoverifySetup.SINGLETON;
    }

}
