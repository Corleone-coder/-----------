package com.library.librarysystem.entity;

import com.library.librarysystem.enums.CopyStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "book_copy")
public class BookCopy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "copy_no", nullable = false, unique = true, length = 40)
    private String copyNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CopyStatus status = CopyStatus.AVAILABLE;

    @Column(length = 100)
    private String location;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = CopyStatus.AVAILABLE;
        }
    }
}
