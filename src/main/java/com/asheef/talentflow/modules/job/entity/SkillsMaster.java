package com.asheef.talentflow.modules.job.entity;

import com.asheef.talentflow.modules.auth.entity.LoginUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "skills_master")
@Getter
@Setter
@NoArgsConstructor
public class SkillsMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "skill_name", nullable = false, length = 150, unique = true)
    private String skillName;

    @Column(name = "skill_code", nullable = false, length = 50, unique = true)
    private String skillCode;

    @Column(length = 50)
    private String category;

    @Column(nullable = false)
    private Boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private LoginUser createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modified_by")
    private LoginUser modifiedBy;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public SkillsMaster(String skillName, String skillCode, String category, LoginUser createdBy) {
        this.skillName = skillName;
        this.skillCode = skillCode;
        this.category = category;
        this.createdBy = createdBy;
    }
}