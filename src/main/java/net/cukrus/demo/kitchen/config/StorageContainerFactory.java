package net.cukrus.demo.kitchen.config;

import net.cukrus.demo.kitchen.storage.StorageContainer;

import java.util.Collection;

public interface StorageContainerFactory {
    Collection<StorageContainer> makeFromProps(StorageProps props);
}
