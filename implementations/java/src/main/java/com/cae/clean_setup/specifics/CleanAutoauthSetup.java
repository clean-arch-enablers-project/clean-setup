package com.cae.clean_setup.specifics;

import com.cae.clean_autofeatures.autoauth.AutoauthConfiguration;
import com.cae.clean_autofeatures.autoauth.retrievers.OwnershipRetriever;
import com.cae.clean_autofeatures.autoauth.retrievers.OwnershipRetrievers;
import com.cae.clean_autofeatures.autoauth.retrievers.RoleRetriever;

/**
 * Configures the role and ownership retrievers used by Autoauth at the use-case boundary.
 */
public class CleanAutoauthSetup implements CleanSetupArea {

    /**
     * The setup area backed by the shared autofeature configuration.
     */
    public static final CleanAutoauthSetup SINGLETON = new CleanAutoauthSetup(
            AutoauthConfiguration.SINGLETON,
            OwnershipRetrievers.SINGLETON
    );

    private final AutoauthConfiguration configuration;
    private final OwnershipRetrievers  ownershipRetrievers;

    /**
     * Creates a setup area backed by the supplied configuration.
     *
     * @param configuration the authorization configuration to update
     * @param ownershipRetrievers the ownership registry to update
     */
    public CleanAutoauthSetup(
            AutoauthConfiguration configuration,
            OwnershipRetrievers ownershipRetrievers) {
        this.configuration = configuration;
        this.ownershipRetrievers = ownershipRetrievers;
    }

    /**
     * Sets the retriever used to look up an actor's roles.
     *
     * @param roleRetriever the role retriever
     * @return this setup area for further configuration
     */
    public CleanAutoauthSetup roleRetriever(RoleRetriever roleRetriever){
        this.configuration.setRoleRetriever(roleRetriever);
        return this;
    }

    /**
     * Sets the fallback retriever for resource types without a dedicated registration.
     *
     * @param defaultOwnershipRetriever the fallback ownership retriever
     * @return this setup area for further configuration
     */
    public CleanAutoauthSetup defaultOwnershipRetriever(OwnershipRetriever defaultOwnershipRetriever){
        this.ownershipRetrievers.setDefaultRetriever(defaultOwnershipRetriever);
        return this;
    }

    /**
     * Registers an ownership retriever for a specific business entity type.
     *
     * @param ownershipRetriever the retriever for this resource type
     * @param resourceType the class declaring the business entity
     * @return this setup area for further configuration
     */
    public CleanAutoauthSetup ownershipRetrieverPerResourceType(OwnershipRetriever ownershipRetriever, Class<?> resourceType){
        this.ownershipRetrievers.register(resourceType, ownershipRetriever);
        return this;
    }

}
