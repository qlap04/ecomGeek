package dev.kai.ecomgeek.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Privilege {
    PRIVILEGE_VIEW_USER("View user - Have right to view all user profiles"),
    PRIVILEGE_CREATE_USER("Create user - Have right to create a new user"),
    PRIVILEGE_MODIFY_USER("Modify user - Have right to modify an user"),
    PRIVILEGE_DELETE_USER("Delete user - Have right to delete an user"),

    PRIVILEGE_VIEW_ROLE("View role - Have right to view all role privileges"),
    PRIVILEGE_CREATE_ROLE("Create role - Have right to create a new custom role"),
    PRIVILEGE_UPDATE_ROLE("Update role - Have right to modify privileges of custom role"),
    PRIVILEGE_DELETE_ROLE("Delete role - Have right to delete a custom role"),

    PRIVILEGE_VIEW_PRODUCT("View product - Have right to view products"),
    PRIVILEGE_CREATE_PRODUCT("Create product - Have right to create products"),
    PRIVILEGE_MODIFY_PRODUCT("Modify product - Have right to modify products"),
    PRIVILEGE_DELETE_PRODUCT("Delete product - Have right to delete products"),

    PRIVILEGE_VIEW_CATEGORIES("View categories - Have right to view categories"),

    PRIVILEGE_CREATE_ORDER("Create order - Have right to create orders"),
    ;

    private final String description;
}
