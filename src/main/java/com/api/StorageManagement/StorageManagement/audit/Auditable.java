package com.api.StorageManagement.StorageManagement.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a service method for AOP-based audit logging.
 * The aspect will capture before/after state and persist an audit entry.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {

    /**
     * Action name, e.g. "CREATE", "UPDATE", "DELETE"
     */
    String action();

    /**
     * Entity type, e.g. "User", "Item", "Reservation", "Order"
     */
    String entityType();
}
