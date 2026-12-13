package com.cae.clean_setup.specifics;

import com.cae.clean_autofeatures.autometrics.AutometricsConfiguration;
import com.cae.clean_autofeatures.autometrics.MetricWriter;

import java.util.concurrent.Executor;

/**
 * Configures metric content, writers, and delivery.
 */
public class CleanAutometricsSetup implements CleanSetupArea {

    /**
     * The setup area backed by the shared autofeature configuration.
     */
    public static final CleanAutometricsSetup SINGLETON = new CleanAutometricsSetup(
            AutometricsConfiguration.SINGLETON
    );

    private final AutometricsConfiguration configuration;

    /**
     * Creates a setup area backed by the supplied configuration.
     *
     * @param configuration the autofeature configuration to update
     */
    public CleanAutometricsSetup(AutometricsConfiguration configuration) {
        this.configuration = configuration;
    }

    /**
     * Adds a writer to receive generated metrics.
     *
     * @param metricWriter the writer to add
     * @return this setup area for further configuration
     */
    public CleanAutometricsSetup addWriter(MetricWriter metricWriter){
        this.configuration.addMetricWriter(metricWriter);
        return this;
    }

    /**
     * Controls inclusion of inner-flow input and output in metrics.
     *
     * @param includeInnerFlowIO whether to include inner-flow input and output
     * @return this setup area for further configuration
     */
    public CleanAutometricsSetup includeInnerFlowIO(boolean includeInnerFlowIO){
        this.configuration.setInnerFlowIOIncluded(includeInnerFlowIO);
        return this;
    }

    /**
     * Controls inclusion of step input and output in metrics.
     *
     * @param includeInnerFlowStepsIO whether to include step input and output
     * @return this setup area for further configuration
     */
    public CleanAutometricsSetup includeInnerFlowStepsIO(boolean includeInnerFlowStepsIO){
        this.configuration.setStepIOIncluded(includeInnerFlowStepsIO);
        return this;
    }

    /**
     * Selects asynchronous or synchronous metric delivery.
     *
     * @param sendMetricsAsync whether to submit metric writes to an executor
     * @return this setup area for further configuration
     */
    public CleanAutometricsSetup sendMetricsAsync(boolean sendMetricsAsync){
        this.configuration.setAsync(sendMetricsAsync);
        return this;
    }

    /**
     * Sets the executor used for asynchronous metric delivery.
     *
     * @param executor the executor on which to submit metric writes
     * @return this setup area for further configuration
     */
    public CleanAutometricsSetup setExecutor(Executor executor){
        this.configuration.setExecutor(executor);
        return this;
    }

}
