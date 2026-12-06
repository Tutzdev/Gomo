package br.com.supermercados.prices.auth.google;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.supermercados.prices.auth.SecureTokenValues;
import br.com.supermercados.prices.auth.TokenService;
import br.com.supermercados.prices.user.User;
import br.com.supermercados.prices.user.UserRepository;

@Service
class GoogleAccountService {

    private static final int MAX_NAME_LENGTH = 120;

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final Clock clock;

    GoogleAccountService(
        UserRepository users,
        PasswordEncoder passwordEncoder,
        TokenService tokens,
        Clock clock) {

        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.clock = clock;
    }

    @Transactional
    UUID signIn(GoogleIdentity identity) {
        Instant now = clock.instant();

        User user = users.findByGoogleSubject(identity.subject())
                .orElseGet(() -> linkOrCreate(identity, now));

        user.updatePicture(identity.pictureUrl(), now);

        return user.getId();
    }

    private User linkOrCreate(GoogleIdentity identity, Instant now) {
        String email = User.normalizeEmail(identity.email());

        return users.findByEmail(email)
                .map(existing -> link(existing, identity, now))
                .orElseGet(() -> users.saveAndFlush(User.fromGoogle(
                    displayName(identity, email),
                    email,
                    unusablePasswordHash(),
                    identity.subject(),
                    identity.pictureUrl(),
                    now)));
    }

    private User link(User user, GoogleIdentity identity, Instant now) {
        if (user.getGoogleSubject() != null) {throw new GoogleSignInException("e-mail ligado a outra conta Google");}

        if (!user.isEmailVerified()) {
            // Quem cadastrou este e-mail sem confirmá-lo não é o dono: a senha e as sessões dessa conta caem.
            user.dropPassword(unusablePasswordHash(), now);
            tokens.revokeAll(user.getId());
        }

        user.linkGoogle(identity.subject(), now);
        user.verifyEmail(now);

        return user;
    }

    private String unusablePasswordHash() {
        return passwordEncoder.encode(SecureTokenValues.random());
    }

    private static String displayName(GoogleIdentity identity, String email) {
        String name = identity.name() == null ? email.split("@")[0] : identity.name();

        return name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH).strip() : name;
    }
}
