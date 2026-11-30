package ru.bsuedu.cad.lab;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginAuditService {
    private final AppUserRepository users;
    private final LoginHistoryRepository logins;

    public LoginAuditService(AppUserRepository users, LoginHistoryRepository logins) {
        this.users = users;
        this.logins = logins;
    }

    @Transactional
    public void record(String username, String ipAddress) {
        AppUser user = users.findByUsername(username).orElseThrow();
        logins.save(new LoginHistory(user, ipAddress));
    }
}
