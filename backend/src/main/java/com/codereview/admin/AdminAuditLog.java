package com.codereview.admin;

import com.codereview.common.BaseEntity;
import com.codereview.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "admin_audit_log")
@Getter
@NoArgsConstructor
public class AdminAuditLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(nullable = false, length = 255)
    private String target;

    public AdminAuditLog(User actor, String action, String target) {
        this.actor = actor;
        this.action = action;
        this.target = target;
    }
}