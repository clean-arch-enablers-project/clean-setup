package com.cae.clean_setup.specifics;

import com.cae.clean_env_vars.EnvVarProvider;
import com.cae.clean_env_vars.EnvVarProviderChain;
import com.cae.clean_env_vars.EnvVarRetriever;
import com.cae.clean_mapped_exceptions.specifics.InternalMappedException;
import com.cae.clean_setup.CleanSetup;
import com.cae.clean_setup.ExecutionContextBasedAutofeaturesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Isolated
class CleanEnvVarsSetupTest {

    @Test
    void facadesShareTheProviderChainWithoutEnablingHooks() {
        var repository = new ExecutionContextBasedAutofeaturesRepository();
        var section = new CleanSetup(repository).envVars();
        assertSame(CleanEnvVarsSetup.SINGLETON, section);
        assertSame(CleanSetup.SINGLETON.envVars(), section);
        assertTrue(repository.getEnabledPreExecAutofeatures().isEmpty());
        assertTrue(repository.getEnabledPostExecAutofeatures().isEmpty());
    }

    @Test
    void retrieverUsesProvidersInRegistrationOrder() {
        String key = "CLEAN_SETUP_TEST_" + UUID.randomUUID();
        String fallbackKey = key + "_FALLBACK";
        EnvVarProvider first = name -> key.equals(name) ? Optional.of("first") : Optional.empty();
        EnvVarProvider second = name -> key.equals(name) || fallbackKey.equals(name)
                ? Optional.of("second") : Optional.empty();
        var section = CleanSetup.SINGLETON.envVars();
        try {
            assertSame(section, section.addProvider(first).addProvider(second));
            assertEquals("first", EnvVarRetriever.getRequired(key, String.class));
            assertEquals("second", EnvVarRetriever.getRequired(fallbackKey, String.class));
        } finally {
            EnvVarProviderChain.SINGLETON.remove(first);
            EnvVarProviderChain.SINGLETON.remove(second);
        }
    }

    @Test
    void doneLocksRegistrationAndReturnsTheSharedFacadeEvenOnRepeatedCalls() throws ReflectiveOperationException {
        // Locking is irreversible, so exercise it on a chain private to this test.
        var constructor = EnvVarProviderChain.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        var chain = constructor.newInstance();
        var section = new CleanEnvVarsSetup(chain);
        EnvVarProvider provider = name -> Optional.empty();

        assertSame(CleanSetup.SINGLETON, section.addProvider(provider).done());
        assertTrue(chain.isLocked());
        assertSame(CleanSetup.SINGLETON, section.done());
        assertThrows(InternalMappedException.class, () -> section.addProvider(name -> Optional.of("late")));
    }
}
