package com.platform.modules.website.infrastructure.mapper;

import com.platform.modules.website.domain.model.WebsiteConfig;
import com.platform.modules.website.infrastructure.entity.WebsiteConfigEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WebsiteConfigEntityMapper {

    @Mapping(target = "metaData", ignore = true) // handled separately due to JSON conversion
    WebsiteConfig toDomain(WebsiteConfigEntity entity);

    @Mapping(target = "metaData", ignore = true)
    WebsiteConfigEntity toEntity(WebsiteConfig domain);
}
