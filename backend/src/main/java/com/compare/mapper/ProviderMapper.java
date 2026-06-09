package com.compare.mapper;

import com.compare.domain.CoverageOption;
import com.compare.domain.Provider;
import com.compare.dto.CoverageOptionDto;
import com.compare.dto.ProviderDto;
import com.compare.dto.ProviderLocationDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProviderMapper {

    public ProviderDto toDto(Provider provider) {
        if (provider == null) {
            return null;
        }
        List<CoverageOptionDto> options = provider.getCoverageOptions() != null
                ? provider.getCoverageOptions().stream()
                        .map(this::toCoverageOptionDto)
                        .collect(Collectors.toList())
                : List.of();
        return new ProviderDto(
                provider.getId(),
                provider.getName(),
                provider.getBaseRate(),
                provider.getRiskMultiplier(),
                provider.getFixedFee(),
                provider.getRating(),
                provider.getFeatures(),
                provider.getExclusions(),
                provider.getAssumptions(),
                provider.getLatitude(),
                provider.getLongitude(),
                options
        );
    }

    public List<ProviderDto> toDtoList(List<Provider> providers) {
        if (providers == null) {
            return List.of();
        }
        return providers.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ProviderLocationDto toLocationDto(Provider provider) {
        if (provider == null) {
            return null;
        }
        return new ProviderLocationDto(
                provider.getId(),
                provider.getName(),
                provider.getRating(),
                provider.getLatitude(),
                provider.getLongitude()
        );
    }

    public List<ProviderLocationDto> toLocationDtoList(List<Provider> providers) {
        if (providers == null) {
            return List.of();
        }
        return providers.stream()
                .filter(p -> p.getLatitude() != null && p.getLongitude() != null)
                .map(this::toLocationDto)
                .collect(Collectors.toList());
    }

    private CoverageOptionDto toCoverageOptionDto(CoverageOption option) {
        if (option == null) {
            return null;
        }
        return new CoverageOptionDto(
                option.getId(),
                option.getCoverLevel(),
                option.getCoverMultiplier(),
                option.getDescription()
        );
    }
}
