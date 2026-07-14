package com.privateer.security;

public class AclEnums {

    public enum Action {
        READ, WRITE, DELETE
    }

    public enum CoarseRole {
        ADMIN("admin"), USER("user");
        private final String value;
        CoarseRole(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    public enum Role {
        SUPER_ADMIN("sa"), ADMIN("admin"), TEAM_CAPTAIN("team_captain"), USER("user");
        private final String value;
        Role(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    public static CoarseRole toCoarseRole(Role role) {
        if (role == Role.SUPER_ADMIN || role == Role.ADMIN) {
            return CoarseRole.ADMIN;
        }
        return CoarseRole.USER;
    }
}
