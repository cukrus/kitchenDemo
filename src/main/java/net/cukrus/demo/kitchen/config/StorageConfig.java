package net.cukrus.demo.kitchen.config;

import lombok.Getter;
import net.cukrus.demo.kitchen.storage.StorageContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

@Configuration
public class StorageConfig {
    @Getter
    private final Collection<StorageContainer> storageContainers;

    @Autowired
    public StorageConfig(StorageProps storageProps, StorageConfigValidator validator,
                         StorageContainerFactory containerFactory) throws InvalidConfigurationException {
        validator.validateStorageProps(storageProps);
        this.storageContainers = containerFactory.makeFromProps(storageProps);
    }
}
