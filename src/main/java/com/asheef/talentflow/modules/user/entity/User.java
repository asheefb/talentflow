package com.asheef.talentflow.modules.user.entity;

import com.asheef.talentflow.common.constants.Constant;
import com.asheef.talentflow.entity.CommonModules;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_login", columnNames = "login")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "MEDIUMINT UNSIGNED")
    private Integer id;

    @Column(name = "login", nullable = false, length = 155)
    private String login;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "name", nullable = false, length = 155)
    private String name;

    @Column(name = "firstname", length = 155)
    private String firstname;

    @Column(name = "lastname", length = 155)
    private String lastname;

    @Column(name = "title", length = 155)
    private String title;

    @Column(name = "email_work", length = 155)
    private String emailWork;

    @Column(name = "email_home", length = 155)
    private String emailHome;

    @Column(name = "phone_work", length = 155)
    private String phoneWork;

    @Column(name = "phone_home", length = 155)
    private String phoneHome;

    @Column(unique = true, length = 155)
    @Pattern(regexp = Constant.EMAIL_REGEX, message = "Invalid email format")
    private String email;

    @Column(name = "country_code", nullable = false, length = 5)
    private String countryCode;

    @Column(name = "mobile", nullable = false, length = 155)
    private String mobile;

    @Column(name = "fax", length = 155)
    private String fax;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profil", referencedColumnName = "ref_module", nullable = false, columnDefinition = "varchar(50)", foreignKey = @ForeignKey(name = "fk_users_profil"))
    private CommonModules profil;

    @Column(name = "change_pwd", nullable = false, length = 1)
    private String changePwd = "0";

    @Column(name = "is_employee", nullable = false, length = 1)
    private String isEmployee = "0";

    @Column(name = "landing_page")
    private Integer landingPage = 0;

    @Column(name = "limited_access")
    private Integer limitedAccess = 0;

    @Column(nullable = false, length = 3)
    private String timezone = "5.5";

    private LocalDate dob;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "type", referencedColumnName = "id", nullable = false, columnDefinition = "MEDIUMINT")
    private CommonModules type;

    @Column(name = "reference_id")
    private Integer referenceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", columnDefinition = "MEDIUMINT UNSIGNED", foreignKey = @ForeignKey(name = "fk_user_created_by"))
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modified_by", columnDefinition = "MEDIUMINT UNSIGNED", foreignKey = @ForeignKey(name = "fk_user_modified_by"))
    private User modifiedBy;

    @CreationTimestamp
    @Column(name = "created", updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime created;

    @UpdateTimestamp
    @Column(name = "modified", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime modified;


    public static User create(String login, String password, String name, String firstname, String lastname, String email, String countryCode, String mobile, CommonModules profil, CommonModules type, User createdBy, User modifiedBy) {
        User user = new User();
        user.setLogin(login);
        user.setPassword(password);
        user.setName(name);
        user.setFirstname(firstname);
        user.setLastname(lastname);
        user.setEmail(email);
        user.setCountryCode(countryCode);
        user.setMobile(mobile);
        user.setProfil(profil);
        user.setType(type);
        user.setCreatedBy(createdBy);
        user.setModifiedBy(modifiedBy);
        return user;
    }
}