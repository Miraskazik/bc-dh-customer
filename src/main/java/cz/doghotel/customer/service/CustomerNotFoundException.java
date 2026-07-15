package cz.doghotel.customer.service;

import java.util.UUID;

/** Zákazník neexistuje nebo je soft-deleted. Mapuje se na HTTP 404. */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(UUID id) {
        super("Zákazník nenalezen: " + id);
    }
}
