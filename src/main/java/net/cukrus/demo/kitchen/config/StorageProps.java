package net.cukrus.demo.kitchen.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import net.cukrus.demo.kitchen.model.Temperature;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "storage")
public class StorageProps {
    @Valid
    @NotEmpty
    private List<ContainerConfig> containers;

    public record ContainerConfig(@NotBlank String name, @NotNull Temperature temp,
                                  @NotNull @Positive Integer capacity) {
    }
}
