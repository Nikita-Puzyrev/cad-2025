package ru.bsuedu.cad.lab;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "login_history")
public class LoginHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, updatable = false)
    private Instant loggedAt;
    @Column(nullable = false, updatable = false, length = 45)
    private String ipAddress;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private AppUser user;

    protected LoginHistory() {
    }

    LoginHistory(AppUser user, String ipAddress) {
        this.user = user;
        this.ipAddress = ipAddress;
        this.loggedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Instant getLoggedAt() { return loggedAt; }
    public String getIpAddress() { return ipAddress; }
    public AppUser getUser() { return user; }
}
