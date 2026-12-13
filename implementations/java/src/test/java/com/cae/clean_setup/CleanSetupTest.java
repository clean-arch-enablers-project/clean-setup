package com.cae.clean_setup;

import com.cae.clean_autofeatures.autolog.AutologEngine;
import com.cae.clean_autofeatures.autometrics.AutometricsEngine;
import com.cae.clean_autofeatures.autonotify.AutonotifyEngine;
import com.cae.clean_autofeatures.autoverify.AutoverifyEngine;
import com.cae.clean_setup.specifics.CleanAutoauthSetup;
import com.cae.clean_setup.specifics.CleanAutologSetup;
import com.cae.clean_setup.specifics.CleanAutometricsSetup;
import com.cae.clean_setup.specifics.CleanAutonotifySetup;
import com.cae.clean_setup.specifics.CleanAutoretrySetup;
import com.cae.clean_setup.specifics.CleanAutoverifySetup;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CleanSetupTest {

    @Test
    void openingHookSectionsEnablesTheirEnginesInTheSuppliedRepository() {
        var repository = new ExecutionContextBasedAutofeaturesRepository();
        var setup = new CleanSetup(repository);

        assertSame(CleanAutonotifySetup.SINGLETON, setup.autonotify());
        assertSame(CleanAutometricsSetup.SINGLETON, setup.autometrics());
        assertSame(CleanAutologSetup.SINGLETON, setup.autolog());
        assertSame(CleanAutoverifySetup.SINGLETON, setup.autoverify());

        assertEquals(List.of(AutoverifyEngine.SINGLETON), repository.getEnabledPreExecAutofeatures());
        assertEquals(List.of(AutologEngine.SINGLETON, AutometricsEngine.SINGLETON, AutonotifyEngine.SINGLETON),
                repository.getEnabledPostExecAutofeatures());
        assertSame(CleanSetup.SINGLETON, setup.autolog().done());
    }

    @Test
    void perUnitSectionsLeaveTheContextHookRepositoryEmpty() {
        var repository = new ExecutionContextBasedAutofeaturesRepository();
        var setup = new CleanSetup(repository);

        assertSame(CleanAutoauthSetup.SINGLETON, setup.autoauth());
        assertSame(CleanAutoretrySetup.SINGLETON, setup.autoretry());
        var autocache = setup.autocache();
        assertNotSame(autocache, setup.autocache());
        assertSame(CleanSetup.SINGLETON, autocache.done());
        assertTrue(repository.getEnabledPreExecAutofeatures().isEmpty());
        assertTrue(repository.getEnabledPostExecAutofeatures().isEmpty());
    }
}
