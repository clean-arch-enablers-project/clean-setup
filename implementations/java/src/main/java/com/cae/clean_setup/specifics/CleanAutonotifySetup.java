package com.cae.clean_setup.specifics;

import com.cae.clean_autofeatures.autonotify.AutonotifyConfiguration;
import com.cae.clean_autofeatures.autonotify.NotificationWriter;

import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * Configures notification criteria, writers, and delivery.
 */
public class CleanAutonotifySetup implements CleanSetupArea {

    /**
     * The setup area backed by the shared autofeature configuration.
     */
    public static final CleanAutonotifySetup SINGLETON = new CleanAutonotifySetup(AutonotifyConfiguration.SINGLETON);

    private final AutonotifyConfiguration configuration;

    /**
     * Creates a setup area backed by the supplied configuration.
     *
     * @param configuration the autofeature configuration to update
     */
    public  CleanAutonotifySetup(AutonotifyConfiguration configuration) {
        this.configuration = configuration;
    }

    /**
     * Adds a writer to receive generated notifications.
     *
     * @param writer the writer to add
     * @return this setup area for further configuration
     */
    public CleanAutonotifySetup addWriter(NotificationWriter writer){
        this.configuration.addNotificationWriter(writer);
        return this;
    }

    /**
     * Sets the latency above which an execution qualifies for notification.
     * The threshold is converted to milliseconds.
     *
     * @param latency the threshold in the supplied time unit
     * @param timeUnit the unit of the threshold
     * @return this setup area for further configuration
     */
    public CleanAutonotifySetup notifyOnLatencyGreaterThan(long latency, TimeUnit timeUnit){
        this.configuration.setLatencyThresholdMillis(timeUnit.toMillis(latency));
        return this;
    }

    /**
     * Adds an exception type to the notification criteria.
     *
     * @param exceptionType the exception type to match
     * @return this setup area for further configuration
     */
    public CleanAutonotifySetup notifyOnExceptionsOfType(Class<? extends Exception> exceptionType){
        this.configuration.addExceptionType(exceptionType);
        return this;
    }

    /**
     * Controls whether unexpected exceptions qualify for notification.
     *
     * @param notifyOnUnexpectedExceptionTypes whether to notify on unexpected exceptions
     * @return this setup area for further configuration
     */
    public CleanAutonotifySetup notifyOnUnexpectedExceptionTypes(boolean notifyOnUnexpectedExceptionTypes){
        this.configuration.setNotifyUnexpectedExceptions(notifyOnUnexpectedExceptionTypes);
        return this;
    }

    /**
     * Selects asynchronous or synchronous notification delivery.
     *
     * @param notifyAsync whether to submit notification writes to an executor
     * @return this setup area for further configuration
     */
    public CleanAutonotifySetup notifyAsync(boolean notifyAsync){
        this.configuration.setAsync(notifyAsync);
        return this;
    }

    /**
     * Sets the executor used for asynchronous notification delivery.
     *
     * @param executor the executor on which to submit notification writes
     * @return this setup area for further configuration
     */
    public CleanAutonotifySetup setExecutor(Executor executor){
        this.configuration.setExecutor(executor);
        return this;
    }


}
