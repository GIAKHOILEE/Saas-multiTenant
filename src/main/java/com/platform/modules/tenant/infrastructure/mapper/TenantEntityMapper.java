package com.platform.modules.tenant.infrastructure.mapper;

import com.platform.modules.tenant.domain.model.Tenant;
import com.platform.modules.tenant.infrastructure.entity.TenantEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TenantEntityMapper {

    Tenant toDomain(TenantEntity entity);

    TenantEntity toEntity(Tenant domain);
}
