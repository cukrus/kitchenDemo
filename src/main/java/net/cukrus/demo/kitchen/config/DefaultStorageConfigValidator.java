package net.cukrus.demo.kitchen.config;

import net.cukrus.demo.kitchen.model.Temperature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class DefaultStorageConfigValidator implements StorageConfigValidator {
    private final LocalValidatorFactoryBean validatorFactory;

    @Autowired
    public DefaultStorageConfigValidator(LocalValidatorFactoryBean validatorFactory) {
        this.validatorFactory = validatorFactory;
    }

    @Override
    public void validateStorageProps(StorageProps props) throws InvalidConfigurationException {
        var validator = validatorFactory.getValidator();
        var containerTemps = Optional.ofNullable(props.getContainers()).stream()
                .flatMap(Collection::stream)
                .map(StorageProps.ContainerConfig::temp)
                .collect(Collectors.toSet());
        List<String> validationMessages = validator.validate(props).stream()
                .map(violation -> violation.getPropertyPath().toString() + " - " + violation.getMessage())
                .collect(Collectors.toList());
        validationMessages.addAll(Arrays.stream(Temperature.values())
                .filter(temp -> !containerTemps.contains(temp))
                .map(temp -> "Missing StorageContainer configuration for temp=" + temp)
                .toList());
        if (!validationMessages.isEmpty()) {
            throw new InvalidConfigurationException("StorageProps validation errors:"
                    + System.lineSeparator()
                    + String.join(System.lineSeparator(), validationMessages));
        }
    }
}
