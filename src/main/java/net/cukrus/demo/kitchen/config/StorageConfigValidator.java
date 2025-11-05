package net.cukrus.demo.kitchen.config;

public interface StorageConfigValidator {
    void validateStorageProps(StorageProps props) throws InvalidConfigurationException;
}
