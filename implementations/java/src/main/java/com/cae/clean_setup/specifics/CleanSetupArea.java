package com.cae.clean_setup.specifics;

import com.cae.clean_setup.CleanSetup;

/**
 * A section of the fluent Clean Setup API.
 */
public interface CleanSetupArea {

    /**
     * Ends the fluent section and returns the shared facade.
     * Settings are applied as their methods are called.
     *
     * @return {@link CleanSetup#SINGLETON}
     */
    default CleanSetup done(){
        return CleanSetup.SINGLETON;
    }

}
