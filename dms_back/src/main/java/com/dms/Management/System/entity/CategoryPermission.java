package com.dms.Management.System.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
        name = "category_permissions",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"category_id", "user_id"}
        )
)
@Data
public class CategoryPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Permission permission; // READ / WRITE
}
