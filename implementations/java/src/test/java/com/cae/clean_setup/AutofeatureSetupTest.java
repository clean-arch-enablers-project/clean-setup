package com.cae.clean_setup;

import com.cae.clean_autofeatures.autoauth.AutoauthConfiguration;
import com.cae.clean_autofeatures.autoauth.AutoauthEngine;
import com.cae.clean_autofeatures.autoauth.annotations.ResourceOwnerId;
import com.cae.clean_autofeatures.autoauth.models.Action;
import com.cae.clean_autofeatures.autoauth.models.Role;
import com.cae.clean_autofeatures.autoauth.retrievers.OwnershipRetriever;
import com.cae.clean_autofeatures.autoauth.retrievers.OwnershipRetrievers;
import com.cae.clean_autofeatures.autoauth.retrievers.RoleRetriever;
import com.cae.clean_autofeatures.autolog.AutologConfiguration;
import com.cae.clean_autofeatures.autolog.LogWriter;
import com.cae.clean_autofeatures.autometrics.AutometricsConfiguration;
import com.cae.clean_autofeatures.autometrics.MetricWriter;
import com.cae.clean_autofeatures.autonotify.AutonotifyConfiguration;
import com.cae.clean_autofeatures.autonotify.NotificationWriter;
import com.cae.clean_autofeatures.autoretry.AutoretryConfiguration;
import com.cae.clean_autofeatures.autoverify.AutoverifyConfiguration;
import com.cae.clean_autofeatures.autoverify.VerificationMode;
import com.cae.clean_execution_context.Actor;
import com.cae.clean_execution_context.ExecutionContext;
import com.cae.clean_mapped_exceptions.specifics.InputMappedException;
import com.cae.clean_mapped_exceptions.specifics.InternalMappedException;
import com.cae.clean_ontology.BusinessEntity;
import com.cae.clean_ontology.UseCase;
import com.cae.clean_setup.specifics.CleanAutoauthSetup;
import com.cae.clean_setup.specifics.CleanAutologSetup;
import com.cae.clean_setup.specifics.CleanAutometricsSetup;
import com.cae.clean_setup.specifics.CleanAutonotifySetup;
import com.cae.clean_setup.specifics.CleanAutoretrySetup;
import com.cae.clean_setup.specifics.CleanAutoverifySetup;
import com.cae.clean_trier.RetryNotifier;
import com.cae.clean_trier.Trier;
import com.cae.clean_trier.retry.RetryNotification;
import com.cae.clean_trier.retry.RetrySubscriber;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutofeatureSetupTest {

    @Test
    void configuresLogWritersFormatContentAndDelivery() {
        var configuration = new AutologConfiguration();
        var setup = new CleanAutologSetup(configuration);
        LogWriter writer = new LogWriter() {
            @Override
            public void writeInfo(String info) {}

            @Override
            public void writeWarning(String warning) {}

            @Override
            public void writeError(String error) {}
        };
        Executor executor = Runnable::run;

        assertSame(setup, setup.addWriter(writer));
        assertSame(setup, setup.logInStructuredFormat(true));
        assertSame(setup, setup.logInnerFlowIO(false));
        assertSame(setup, setup.logInnerFlowStepsIO(true));
        assertSame(setup, setup.logStackTrace(true));
        assertSame(setup, setup.stackTraceLinesToLog(12));
        assertSame(setup, setup.logAsync(false));
        assertSame(setup, setup.asyncExecutor(executor));

        assertEquals(List.of(writer), configuration.getLogWriters());
        assertTrue(configuration.isStructured());
        assertFalse(configuration.isInnerFlowIOIncluded());
        assertTrue(configuration.isStepIOIncluded());
        assertTrue(configuration.isStackTraceIncluded());
        assertEquals(12, configuration.getStackTraceLines());
        assertFalse(configuration.isAsync());
        assertSame(executor, configuration.getExecutor());
    }

    @Test
    void configuresMetricWritersContentAndDelivery() {
        var configuration = new AutometricsConfiguration().setStepIOIncluded(true);
        var setup = new CleanAutometricsSetup(configuration);
        MetricWriter writer = metric -> {};
        Executor executor = Runnable::run;

        assertSame(setup, setup.addWriter(writer));
        assertSame(setup, setup.includeInnerFlowIO(true));
        assertSame(setup, setup.includeInnerFlowStepsIO(false));
        assertSame(setup, setup.sendMetricsAsync(false));
        assertSame(setup, setup.setExecutor(executor));

        assertEquals(List.of(writer), configuration.getMetricWriters());
        assertTrue(configuration.isInnerFlowIOIncluded());
        assertFalse(configuration.isStepIOIncluded());
        assertFalse(configuration.isAsync());
        assertSame(executor, configuration.getExecutor());
    }

    @Test
    void configuresNotificationWritersCriteriaAndDelivery() {
        var configuration = new AutonotifyConfiguration().setNotifyUnexpectedExceptions(false);
        var setup = new CleanAutonotifySetup(configuration);
        NotificationWriter writer = notification -> {};
        Executor executor = Runnable::run;

        assertSame(setup, setup.addWriter(writer));
        assertSame(setup, setup.notifyOnLatencyGreaterThan(2, TimeUnit.SECONDS));
        assertSame(setup, setup.notifyOnExceptionsOfType(IllegalStateException.class));
        assertSame(setup, setup.notifyOnUnexpectedExceptionTypes(true));
        assertSame(setup, setup.notifyAsync(false));
        assertSame(setup, setup.setExecutor(executor));

        assertEquals(List.of(writer), configuration.getNotificationWriters());
        assertEquals(Optional.of(2_000L), configuration.getLatencyThresholdMillis());
        assertEquals(Set.of(IllegalStateException.class), configuration.getExceptionTypes());
        assertTrue(configuration.isNotifyUnexpectedExceptions());
        assertFalse(configuration.isAsync());
        assertSame(executor, configuration.getExecutor());
    }

    @Test
    void setsBothVerificationModes() {
        var configuration = new AutoverifyConfiguration();
        var setup = new CleanAutoverifySetup(configuration);

        assertSame(setup, setup.verificationMode(VerificationMode.FULL));
        assertEquals(VerificationMode.FULL, configuration.getVerificationMode());
        assertSame(setup, setup.verificationMode(VerificationMode.EAGER));
        assertEquals(VerificationMode.EAGER, configuration.getVerificationMode());
    }

    @Test
    void configuresDefaultAndResourceSpecificOwnershipRetrievers() {
        var ownership = new OwnershipRetrievers();
        var setup = new CleanAutoauthSetup(new AutoauthConfiguration(ownership), ownership);
        OwnershipRetriever fallback = id -> List.of("fallback-owner");
        OwnershipRetriever resourceSpecific = id -> List.of("resource-owner");

        assertSame(setup, setup.defaultOwnershipRetriever(fallback));
        assertSame(setup, setup.ownershipRetrieverPerResourceType(resourceSpecific, Resource.class));

        assertSame(resourceSpecific, ownership.findFor(Resource.class).orElseThrow());
        assertSame(fallback, ownership.findFor(OtherResource.class).orElseThrow());
    }

    @Test
    void suppliesTheRoleRetrieverUsedByAuthorization() {
        var ownership = new OwnershipRetrievers();
        var configuration = new AutoauthConfiguration(ownership);
        var setup = new CleanAutoauthSetup(configuration, ownership);
        var actor = new Actor() {
            @Override
            public String getId() {
                return "actor";
            }

            @Override
            public List<String> getScopes() {
                return List.of();
            }
        };
        var role = new Role();
        role.setOwnerId("owner");
        var context = ExecutionContext.of("request", actor);
        context.startInnerFlowAsLocal("read-resource", new Input("owner"));

        assertSame(setup, setup.roleRetriever(new RoleRetriever() {
            @Override
            public Optional<Role> findForbiddingRole(Actor requester, Action action, String ownerId) {
                return Optional.empty();
            }

            @Override
            public Optional<Role> findAllowingRole(Actor requester, Action action, String ownerId) {
                assertSame(actor, requester);
                assertEquals("resources.read", action.getId());
                assertEquals("owner", ownerId);
                return Optional.of(role);
            }
        }));

        new AutoauthEngine(configuration).run(context, ReadResource.class);

        assertEquals(List.of("autoauth: allowed"), context.getInnerFlow().getAnnotations());
    }

    @Test
    void registersAnObserverForTrierRetries() {
        var setup = new CleanAutoretrySetup(AutoretryConfiguration.SINGLETON);
        var notifications = new ArrayList<RetryNotification>();
        RetrySubscriber subscriber = notifications::add;
        var failure = new InputMappedException("Try again");
        var attempts = new AtomicInteger();
        var trier = Trier.of((Supplier<String>) () -> {
            if (attempts.getAndIncrement() == 0) {
                throw failure;
            }
            return "ready";
        }).retryOn(InputMappedException.class, 1, 0, TimeUnit.MILLISECONDS)
                .onUnexpectedExceptions(cause -> new InternalMappedException("Unexpected failure", cause));

        try {
            assertSame(setup, setup.addRetrySubscriber(subscriber));
            assertEquals("ready", trier.execute());
            assertEquals(List.of(new RetryNotification(failure, 1)), notifications);
        } finally {
            RetryNotifier.SINGLETON.unsubscribe(subscriber);
        }
    }

    @BusinessEntity
    private static class Resource {}

    @BusinessEntity
    private static class OtherResource {}

    @UseCase(boundary = UseCase.Boundary.EDGE, authorization = UseCase.Authorization.RBAC,
            requirement = "resources.read")
    private static class ReadResource {}

    private record Input(@ResourceOwnerId String ownerId) {}
}
