package com.smu.league.role.core.util;

import java.util.List;

public class Permissions {
    //
    public static final String USER_VIEW = "USER:VIEW";
    public static final String USER_CREATE = "USER:CREATION";
    public static final String USER_UPDATE = "USER:MODIFICATION";
    public static final String USER_ENABLE = "USER:ACTIVATION";
    public static final String USER_DISABLE = "USER:DEACTIVATION";
    public static final String USER_SET_PASSWORD = "USER:SETPASSWORD";
    public static final String ROLE_VIEW = "ROLE:VIEW";
    public static final String ROLE_CREATE = "ROLE:CREATION";
    public static final String ROLE_UPDATE = "ROLE:MODIFICATION";

    public static final String ACCOUNT_VIEW = "ACCOUNT:VIEW";
    public static final String ACCOUNT_CREATE = "ACCOUNT:CREATION";
    public static final String ACCOUNT_UPDATE = "ACCOUNT:MODIFICATION";
    public static final String ACCOUNT_ENABLE = "ACCOUNT:ACTIVATION";
    public static final String ACCOUNT_DISABLE = "ACCOUNT:DEACTIVATION";


  public static final String KPIs_VIEW_STATISTICS = "KPIs_VIEW_STATISTICS:VIEW";
    public static final String AUTOMATIC_VIEW_STATISTICS = "AUTOMATIC_VIEW_STATISTICS:VIEW";
    public static final String ADVANCED_VIEW_STATISTICS = "ADVANCED_VIEW_STATISTICS:VIEW";
    public static final String DASHBOARD_VIEW_STATISTICS = "DASHBOARD_VIEW_STATISTICS:VIEW";
    public static final String HEALTH_VIEW_STATISTICS = "HEALTH_VIEW_STATISTICS:VIEW";



    public static final String EXPEDITURE_VIEW = "EXPEDITURE:VIEW";
    public static final String EXPEDITURE_CREATE = "EXPEDITURE:CREATION";
    public static final String EXPEDITURE_UPDATE = "EXPEDITURE:MODIFICATION";
    public static final String EXPEDITURE_DELETE = "EXPEDITURE:DELETE";
    public static final String EXPEDITURE_ENABLE = "EXPEDITURE:ACTIVATION";
    public static final String EXPEDITURE_DISABLE = "EXPEDITURE:DEACTIVATION";
    public static final String ALL_ADMIN = "ALL:ADMIN";
    public static final String ALL_CENTER = "ALL:CENTER";
    public static final String ALL_COUNTRY = "ALL:COUNTRY";

    // --- NOUVEAUX MODULES AJOUTÉS ---
    public static final String BANK_VIEW = "BANK:VIEW";
    public static final String BANK_CREATE = "BANK:CREATION";
    public static final String BANK_UPDATE = "BANK:MODIFICATION";
    public static final String BANK_DELETE = "BANK:DELETE";
    public static final String DEPOT_VIEW = "DEPOT:VIEW";
    public static final String DEPOT_CREATE = "DEPOT:CREATION";
    public static final String DEPOT_UPDATE = "DEPOT:MODIFICATION";
    public static final String DEPOT_DELETE = "DEPOT:DELETE";
    public static final String RETRAIT_VIEW = "RETRAIT:VIEW";
    public static final String RETRAIT_CREATE = "RETRAIT:CREATION";
    public static final String RETRAIT_UPDATE = "RETRAIT:MODIFICATION";
    public static final String RETRAIT_DELETE = "RETRAIT:DELETE";
    public static final String INCIDENT_VIEW = "INCIDENT:VIEW";
    public static final String INCIDENT_CREATE = "INCIDENT:CREATION";
    public static final String INCIDENT_UPDATE = "INCIDENT:MODIFICATION";
    public static final String INCIDENT_DELETE = "INCIDENT:DELETE";
    public static final String CLOSE_VIEW = "CLOSE:VIEW";
    public static final String CLOSE_CREATE = "CLOSE:CREATION";
    public static final String CLOSE_UPDATE = "CLOSE:MODIFICATION";
    public static final String CLOSE_DELETE = "CLOSE:DELETE";
    public static final String OPERATION_VIEW = "OPERATION:VIEW";
    public static final String OPERATION_CREATE = "OPERATION:CREATION";
    public static final String OPERATION_UPDATE = "OPERATION:MODIFICATION";
    public static final String OPERATION_DELETE = "OPERATION:DELETE";
    public static final String CONTROL_VIEW = "CONTROL:VIEW";
    public static final String CONTROL_CREATE = "CONTROL:CREATION";
    public static final String CONTROL_UPDATE = "CONTROL:MODIFICATION";
    public static final String CONTROL_DELETE = "CONTROL:DELETE";
    public static final String STOCK_VIEW = "STOCK:VIEW";
    public static final String STOCK_CREATE = "STOCK:CREATION";
    public static final String STOCK_UPDATE = "STOCK:MODIFICATION";
    public static final String STOCK_DELETE = "STOCK:DELETE";
    public static final String OPERATION_INVOICE_VIEW = "OPERATION_INVOICE:VIEW";
    public static final String OPERATION_INVOICE_CREATE = "OPERATION_INVOICE:CREATION";
    public static final String OPERATION_INVOICE_UPDATE = "OPERATION_INVOICE:MODIFICATION";
    public static final String OPERATION_INVOICE_DELETE = "OPERATION_INVOICE:DELETE";
    public static final String PURCHASE_VIEW = "PURCHASE:VIEW";
    public static final String PURCHASE_CREATE = "PURCHASE:CREATION";
    public static final String PURCHASE_UPDATE = "PURCHASE:MODIFICATION";
    public static final String PURCHASE_DELETE = "PURCHASE:DELETE";

    public static List<String> getAllPermissions() {
        return List.of(
                USER_VIEW, USER_CREATE, USER_UPDATE, USER_ENABLE, USER_DISABLE, USER_SET_PASSWORD,
                ROLE_VIEW, ROLE_CREATE, ROLE_UPDATE,
                ACCOUNT_VIEW, ACCOUNT_CREATE, ACCOUNT_UPDATE, ACCOUNT_ENABLE, ACCOUNT_DISABLE,
                KPIs_VIEW_STATISTICS, AUTOMATIC_VIEW_STATISTICS, ADVANCED_VIEW_STATISTICS, DASHBOARD_VIEW_STATISTICS, HEALTH_VIEW_STATISTICS,
                EXPEDITURE_VIEW, EXPEDITURE_CREATE, EXPEDITURE_UPDATE, EXPEDITURE_DELETE, EXPEDITURE_ENABLE, EXPEDITURE_DISABLE,
                ALL_ADMIN, ALL_CENTER, ALL_COUNTRY,
                BANK_VIEW, BANK_CREATE, BANK_UPDATE, BANK_DELETE,
                DEPOT_VIEW, DEPOT_CREATE, DEPOT_UPDATE, DEPOT_DELETE,
                RETRAIT_VIEW, RETRAIT_CREATE, RETRAIT_UPDATE, RETRAIT_DELETE,
                INCIDENT_VIEW, INCIDENT_CREATE, INCIDENT_UPDATE, INCIDENT_DELETE,
                CLOSE_VIEW, CLOSE_CREATE, CLOSE_UPDATE, CLOSE_DELETE,
                OPERATION_VIEW, OPERATION_CREATE, OPERATION_UPDATE, OPERATION_DELETE,
                CONTROL_VIEW, CONTROL_CREATE, CONTROL_UPDATE, CONTROL_DELETE,
                STOCK_VIEW, STOCK_CREATE, STOCK_UPDATE, STOCK_DELETE,
                OPERATION_INVOICE_VIEW, OPERATION_INVOICE_CREATE, OPERATION_INVOICE_UPDATE, OPERATION_INVOICE_DELETE,
                PURCHASE_VIEW, PURCHASE_CREATE, PURCHASE_UPDATE, PURCHASE_DELETE
        );
    }

    private Permissions() {
    }
}