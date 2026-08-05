package org.example.iam_charity_backend.rbac.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
public class RolePermissionId implements Serializable {

    private Long role;
    private Long permission;

    public RolePermissionId() {
    }

    public RolePermissionId(Long role, Long permission) {
        this.role = role;
        this.permission = permission;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof RolePermissionId that)) return false;
        return Objects.equals(role, that.role) && Objects.equals(permission, that.permission);
    }

    @Override
    public int hashCode() {
        return Objects.hash(role, permission);
    }
}
