package cz.doghotel.customer.mapper;

import cz.doghotel.customer.api.server.model.CustomerPage;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

/**
 * Mapuje doménovou entitu {@link cz.doghotel.customer.domain.Customer} na generované
 * DTO z kontraktu bc-dh-customer-api. Opačný směr (request → entita) řeší behaviorální
 * metody na entitě, aby entita zůstala zapouzdřená (bez setterů).
 */
@Mapper(componentModel = "spring")
public interface CustomerApiMapper {

    cz.doghotel.customer.api.server.model.Customer toDto(cz.doghotel.customer.domain.Customer entity);

    default CustomerPage toPage(Page<cz.doghotel.customer.domain.Customer> page) {
        CustomerPage dto = new CustomerPage();
        dto.setContent(page.getContent().stream().map(this::toDto).toList());
        dto.setPage(page.getNumber());
        dto.setSize(page.getSize());
        dto.setTotalElements(page.getTotalElements());
        dto.setTotalPages(page.getTotalPages());
        return dto;
    }
}
