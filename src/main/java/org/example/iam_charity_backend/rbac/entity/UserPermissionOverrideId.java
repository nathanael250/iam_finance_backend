package org.example.iam_charity_backend.rbac.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
public class UserPermissionOverrideId implements Serializable {

    private Long user;
    private Long permission;

    public UserPermissionOverrideId() {
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof UserPermissionOverrideId that)) return false;
        return Objects.equals(user, that.user) && Objects.equals(permission, that.permission);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, permission);
    }
}
