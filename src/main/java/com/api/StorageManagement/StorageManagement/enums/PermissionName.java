package com.api.StorageManagement.StorageManagement.enums;

/**
 * Defines all fine-grained permissions in the system.
 * Stored as strings in the permissions table for extensibility.
 */
public final class PermissionName {

    private PermissionName() {
    }

    public static final String ITEM_CREATE = "ITEM_CREATE";
    public static final String ITEM_UPDATE = "ITEM_UPDATE";
    public static final String ITEM_DELETE = "ITEM_DELETE";

    public static final String RESERVATION_CREATE = "RESERVATION_CREATE";
    public static final String RESERVATION_UPDATE = "RESERVATION_UPDATE";
    public static final String RESERVATION_DELETE = "RESERVATION_DELETE";

    public static final String ORDER_CREATE = "ORDER_CREATE";
    public static final String ORDER_UPDATE = "ORDER_UPDATE";
    public static final String ORDER_DELETE = "ORDER_DELETE";

    public static final String EXPORT_DATA = "EXPORT_DATA";
}
