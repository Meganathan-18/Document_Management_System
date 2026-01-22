package com.dms.Management.System.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

//@Entity
//@Table(name = "document_shares",
//        uniqueConstraints = @UniqueConstraint(
//                columnNames = {"document_id", "shared_with_id"}
//        ))
//@Getter
//@Setter
//public class DocumentShare {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "document_id", nullable = false)
//    private Document document;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "shared_with_id", nullable = false)
//    private User sharedWith;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private Permission permission;
//
//}

@Entity
@Table(
        name = "document_shares",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"document_id", "shared_email"}
        )
)
@Getter
@Setter
public class DocumentShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    // nullable → for non-registered users
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shared_with_id")
    private User sharedWith;

    @Column(name = "shared_email", nullable = false)
    private String sharedEmail;

    @Enumerated(EnumType.STRING)
    private Permission permission;

    @Enumerated(EnumType.STRING)
    private ShareStatus status; // PENDING, ACCEPTED
}

