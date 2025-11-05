package net.cukrus.demo.kitchen.config;

import net.cukrus.demo.kitchen.model.Temperature;
import net.cukrus.demo.kitchen.storage.CASStorageContainer;
import net.cukrus.demo.kitchen.storage.ExpiryAwareStorageContainer;
import net.cukrus.demo.kitchen.storage.StorageContainer;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.stream.Collectors;

@Component
public class DefaultStorageContainerFactory implements StorageContainerFactory {
    @Override
    public Collection<StorageContainer> makeFromProps(StorageProps props) {
        return props.getContainers().stream()
                .map(cfg -> Temperature.ROOM == cfg.temp()
                        // Only room temp(shelf) needs ability to sort by expiry
                        ? new ExpiryAwareStorageContainer(cfg.name(), cfg.temp(), cfg.capacity())
                        // Others can have faster more efficient storage
                        : new CASStorageContainer(cfg.name(), cfg.temp(), cfg.capacity()))
                .collect(Collectors.toList());
    }
}
