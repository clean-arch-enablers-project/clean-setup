package com.cae.clean_setup;

import com.cae.clean_autofeatures.ExecutionContextBasedAutofeature;
import com.cae.clean_autofeatures.autolog.AutologEngine;
import com.cae.clean_autofeatures.autometrics.AutometricsEngine;
import com.cae.clean_autofeatures.autonotify.AutonotifyEngine;
import com.cae.clean_autofeatures.autoverify.AutoverifyEngine;

import java.util.List;

import static com.cae.clean_autofeatures.ExecutionContextBasedAutofeature.Phase;

/**
 * Tracks enablement of the built-in execution-context hooks.
 * Each repository tracks its own enablement and refers to the shared engines.
 * Configure it before workflows begin using it.
 */
public class ExecutionContextBasedAutofeaturesRepository {

    /**
     * The application-wide repository for execution-context hooks.
     */
    public static final ExecutionContextBasedAutofeaturesRepository SINGLETON = new ExecutionContextBasedAutofeaturesRepository();

    private final List<AutofeatureWrapper> autofeatures = List.of(
            new AutofeatureWrapper(AutoverifyEngine.SINGLETON),
            new AutofeatureWrapper(AutologEngine.SINGLETON),
            new AutofeatureWrapper(AutometricsEngine.SINGLETON),
            new AutofeatureWrapper(AutonotifyEngine.SINGLETON)
    );

    /** Creates a repository with all built-in hooks initially disabled. */
    public ExecutionContextBasedAutofeaturesRepository() {
    }

    /**
     * Enables the matching built-in engine by instance identity.
     * Repeated calls keep one entry. Unrecognized instances are ignored.
     *
     * @param autofeature the engine to enable
     */
    public void enable(ExecutionContextBasedAutofeature autofeature){
        this.autofeatures.stream()
                .filter(wrapper -> wrapper.getAutofeature() == autofeature)
                .findFirst()
                .ifPresent(AutofeatureWrapper::enable);
    }

    /**
     * Lists the enabled hooks that run before the workflow action.
     *
     * @return an unmodifiable snapshot of the enabled pre-execution engines
     */
    public List<ExecutionContextBasedAutofeature> getEnabledPreExecAutofeatures() {
        return this.getEnabledAutofeatures(Phase.PRE_EXEC);
    }

    /**
     * Lists the enabled hooks that consume the recorded workflow outcome.
     * The fixed order is Autolog, Autometrics, then Autonotify.
     *
     * @return an unmodifiable snapshot of the enabled post-execution engines
     */
    public List<ExecutionContextBasedAutofeature> getEnabledPostExecAutofeatures() {
        return this.getEnabledAutofeatures(Phase.POST_EXEC);
    }

    /**
     * Lists the enabled hooks in the repository's fixed order.
     *
     * @param phase the execution phase to select
     * @return an unmodifiable snapshot of the matching engines
     */
    public List<ExecutionContextBasedAutofeature> getEnabledAutofeatures(Phase phase) {
        return this.autofeatures.stream()
                .filter(AutofeatureWrapper::isEnabled)
                .map(AutofeatureWrapper::getAutofeature)
                .filter(autofeature -> autofeature.getPhase().equals(phase))
                .toList();
    }

    /**
     * Holds an autofeature instance and its enablement flag.
     */
    public static class AutofeatureWrapper{

        private boolean enabled;
        private final ExecutionContextBasedAutofeature autofeature;

        /**
         * Creates a disabled entry for the supplied autofeature.
         *
         * @param autofeature the autofeature instance to hold
         */
        public AutofeatureWrapper(ExecutionContextBasedAutofeature autofeature) {
            this.autofeature = autofeature;
        }

        /**
         * Marks this entry enabled.
         */
        public void enable(){
            this.enabled = true;
        }

        /**
         * Reports whether this entry is enabled.
         *
         * @return whether this entry is enabled
         */
        public boolean isEnabled() {
            return this.enabled;
        }

        /**
         * Returns the wrapped autofeature.
         *
         * @return the wrapped autofeature instance
         */
        public ExecutionContextBasedAutofeature getAutofeature() {
            return this.autofeature;
        }
    }

}
