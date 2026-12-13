package com.cae.clean_setup.specifics;

import com.cae.clean_autofeatures.autolog.AutologConfiguration;
import com.cae.clean_autofeatures.autolog.LogWriter;

import java.util.concurrent.Executor;

/**
 * Configures log content, writers, and delivery.
 */
public class CleanAutologSetup implements CleanSetupArea {

    /**
     * The setup area backed by the shared autofeature configuration.
     */
    public static final CleanAutologSetup SINGLETON = new CleanAutologSetup(AutologConfiguration.SINGLETON);

    private final AutologConfiguration configuration;

    /**
     * Creates a setup area backed by the supplied configuration.
     *
     * @param configuration the autofeature configuration to update
     */
    public CleanAutologSetup(AutologConfiguration configuration) {
        this.configuration = configuration;
    }

    /**
     * Adds a writer to receive generated log content.
     *
     * @param logWriter the writer to add
     * @return this setup area for further configuration
     */
    public CleanAutologSetup addWriter(LogWriter logWriter){
        this.configuration.addLogWriter(logWriter);
        return this;
    }

    /**
     * Selects the log output format.
     *
     * @param logInStructuredFormat {@code true} for structured output or {@code false} for plain text
     * @return this setup area for further configuration
     */
    public CleanAutologSetup logInStructuredFormat(boolean logInStructuredFormat){
        this.configuration.setStructured(logInStructuredFormat);
        return this;
    }

    /**
     * Controls inclusion of inner-flow input and output in logs.
     *
     * @param logInnerFlowIO whether to include inner-flow input and output
     * @return this setup area for further configuration
     */
    public CleanAutologSetup logInnerFlowIO(boolean logInnerFlowIO){
        this.configuration.setInnerFlowIOIncluded(logInnerFlowIO);
        return this;
    }

    /**
     * Controls inclusion of step input and output in logs.
     *
     * @param logInnerFlowStepsIO whether to include step input and output
     * @return this setup area for further configuration
     */
    public CleanAutologSetup logInnerFlowStepsIO(boolean  logInnerFlowStepsIO){
        this.configuration.setStepIOIncluded(logInnerFlowStepsIO);
        return this;
    }

    /**
     * Controls inclusion of exception stack traces in logs.
     *
     * @param logStackTrace whether to include exception stack traces
     * @return this setup area for further configuration
     */
    public CleanAutologSetup logStackTrace(boolean logStackTrace){
        this.configuration.setStackTraceIncluded(logStackTrace);
        return this;
    }

    /**
     * Sets the length limit for included stack traces.
     *
     * @param stackTraceLinesToLog the maximum number of stack-trace lines
     * @return this setup area for further configuration
     */
    public CleanAutologSetup stackTraceLinesToLog(int stackTraceLinesToLog){
        this.configuration.setStackTraceLines(stackTraceLinesToLog);
        return this;
    }

    /**
     * Selects asynchronous or synchronous log delivery.
     *
     * @param logAsync whether to submit log writes to an executor
     * @return this setup area for further configuration
     */
    public CleanAutologSetup logAsync(boolean logAsync){
        this.configuration.setAsync(logAsync);
        return this;
    }

    /**
     * Sets the executor used for asynchronous log delivery.
     *
     * @param executor the executor on which to submit log writes
     * @return this setup area for further configuration
     */
    public CleanAutologSetup asyncExecutor(Executor executor){
        this.configuration.setExecutor(executor);
        return this;
    }



}
