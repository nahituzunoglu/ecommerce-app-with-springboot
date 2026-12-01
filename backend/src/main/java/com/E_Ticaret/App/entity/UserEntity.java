package com.E_Ticaret.App.entity;

import com.E_Ticaret.App.entity.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
//BURADAN DEVAM ET!!!!!!!!!
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="user_id")
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private String id;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    @Column(name = "tcNo", length = 11)
    private String tcNo;

    @Column(name= "email",unique = true,nullable = false)
    private String email;

    @Enumerated(EnumType.STRING) //BURAYA DÖN!
    @Column(name = "role")
    private Role role = Role.CUSTOMER;

}
