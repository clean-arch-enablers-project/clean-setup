package com.cae.clean_setup;

import com.cae.clean_autofeatures.ExecutionContextBasedAutofeature.Phase;
import com.cae.clean_autofeatures.autolog.AutologConfiguration;
import com.cae.clean_autofeatures.autolog.AutologEngine;
import com.cae.clean_autofeatures.autometrics.AutometricsEngine;
import com.cae.clean_autofeatures.autoverify.AutoverifyEngine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecutionContextBasedAutofeaturesRepositoryTest {

    @Test
    void enablesKnownInstancesOnlyAndKeepsOneEntryPerEngine() {
        var repository = new ExecutionContextBasedAutofeaturesRepository();
        assertTrue(repository.getEnabledPreExecAutofeatures().isEmpty());
        assertTrue(repository.getEnabledPostExecAutofeatures().isEmpty());

        repository.enable(new AutologEngine(new AutologConfiguration()));
        assertTrue(repository.getEnabledAutofeatures(Phase.POST_EXEC).isEmpty());

        repository.enable(AutoverifyEngine.SINGLETON);
        repository.enable(AutologEngine.SINGLETON);
        repository.enable(AutologEngine.SINGLETON);

        assertEquals(List.of(AutoverifyEngine.SINGLETON), repository.getEnabledAutofeatures(Phase.PRE_EXEC));
        assertEquals(List.of(AutologEngine.SINGLETON), repository.getEnabledAutofeatures(Phase.POST_EXEC));
    }

    @Test
    void queryReturnsAnUnmodifiableSnapshotOfEnablement() {
        var repository = new ExecutionContextBasedAutofeaturesRepository();
        repository.enable(AutometricsEngine.SINGLETON);
        var snapshot = repository.getEnabledPostExecAutofeatures();

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(AutologEngine.SINGLETON));
        repository.enable(AutologEngine.SINGLETON);

        assertEquals(List.of(AutometricsEngine.SINGLETON), snapshot);
        assertEquals(List.of(AutologEngine.SINGLETON, AutometricsEngine.SINGLETON),
                repository.getEnabledPostExecAutofeatures());
    }

    @Test
    void wrapperStartsDisabledAndRetainsItsEngineWhenEnabled() {
        var entry = new ExecutionContextBasedAutofeaturesRepository.AutofeatureWrapper(AutologEngine.SINGLETON);
        assertFalse(entry.isEnabled());

        entry.enable();

        assertTrue(entry.isEnabled());
        assertSame(AutologEngine.SINGLETON, entry.getAutofeature());
    }
}
