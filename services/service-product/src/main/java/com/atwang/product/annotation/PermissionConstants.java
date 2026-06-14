package com.atwang.product.annotation;

public class PermissionConstants {

    public static final String SUPER_ADMIN = "SUPER_ADMIN";

    public static final String ORDER_MANAGER = "ORDER_MANAGER";
    public static final String ORDER_VIEW = "ORDER_VIEW";
    public static final String ORDER_EDIT = "ORDER_EDIT";
    public static final String ORDER_DELIVER = "ORDER_DELIVER";
    public static final String ORDER_REFUND = "ORDER_REFUND";

    public static final String USER_MANAGER = "USER_MANAGER";
    public static final String USER_VIEW = "USER_VIEW";
    public static final String USER_EDIT = "USER_EDIT";

    public static final String PRODUCT_MANAGER = "PRODUCT_MANAGER";
    public static final String PRODUCT_VIEW = "PRODUCT_VIEW";
    public static final String PRODUCT_EDIT = "PRODUCT_EDIT";
    public static final String PRODUCT_DELETE = "PRODUCT_DELETE";

    public static final String CATEGORY_MANAGER = "CATEGORY_MANAGER";
    public static final String EVALUATION_MANAGER = "EVALUATION_MANAGER";

    public static final String DASHBOARD_VIEW = "DASHBOARD_VIEW";
    public static final String STATISTICS_VIEW = "STATISTICS_VIEW";

    public static final String[][] ROLE_PERMISSIONS = {
        {"SUPER_ADMIN", "ORDER_*", "USER_*", "PRODUCT_*", "CATEGORY_*", "EVALUATION_*", "DASHBOARD_*", "STATISTICS_*"},
        {"ORDER_MANAGER", ORDER_VIEW, ORDER_EDIT, ORDER_DELIVER, ORDER_REFUND},
        {"USER_MANAGER", USER_VIEW, USER_EDIT},
        {"PRODUCT_MANAGER", PRODUCT_VIEW, PRODUCT_EDIT, PRODUCT_DELETE, CATEGORY_MANAGER, EVALUATION_MANAGER},
    };

    public static boolean hasPermission(String[] userPermissions, String required) {
        if (userPermissions == null) return false;
        for (String p : userPermissions) {
            if (p.equals("*")) return true;
            if (p.endsWith("_MANAGER")) {
                String module = p.replace("_MANAGER", "");
                if (required.startsWith(module + "_") || required.equals(module + "_MANAGER")) {
                    return true;
                }
            }
            if (p.endsWith("_VIEW") && required.endsWith("_VIEW")) {
                String module = p.replace("_VIEW", "");
                if (required.startsWith(module + "_") || required.equals(module + "_VIEW")) {
                    return true;
                }
            }
            if (p.equals(required)) return true;
        }
        return false;
    }
}
