package br.com.supermercados.prices.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import br.com.supermercados.prices.subscription.PremiumSource;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "app_users")
public class User {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole role;

    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;

    @Column(nullable = false)
    private boolean subscriber;

    @Column(name = "premium_paid_until")
    private Instant premiumPaidUntil;

    @Column(name = "google_subject", unique = true)
    private String googleSubject;

    @Column(name = "picture_url", length = 2048)
    private String pictureUrl;

    @Column(name = "has_password", nullable = false)
    private boolean hasPassword;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected User() {}

    public User(
        String name,
        String email,
        String passwordHash,
        Instant now) {

        this.id = UUID.randomUUID();
        this.name = name.strip();
        this.email = normalizeEmail(email);
        this.passwordHash = passwordHash;
        this.role = UserRole.USER;
        this.subscriber = false;
        this.hasPassword = true;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public static User fromGoogle(
        String name,
        String email,
        String unusablePasswordHash,
        String googleSubject,
        String pictureUrl,
        Instant now) {

        User user = new User(name, email, unusablePasswordHash, now);

        user.hasPassword = false;
        user.googleSubject = googleSubject;
        user.pictureUrl = pictureUrl;
        user.emailVerifiedAt = now;

        return user;
    }

    public static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public void rename(String name, Instant now) {
        this.name = name.strip();
        this.updatedAt = now;
    }

    public void verifyEmail(Instant now) {
        if (emailVerifiedAt == null) {
            emailVerifiedAt = now;
            updatedAt = now;
        }
    }

    public void promoteToAdmin(Instant now) {
        role = UserRole.ADMIN;
        updatedAt = now;
    }

    public void activateSubscription(Instant now) {
        if (!subscriber) {
            subscriber = true;
            updatedAt = now;
        }
    }

    public void extendPaidPremium(Instant until, Instant now) {
        if (premiumPaidUntil == null || until.isAfter(premiumPaidUntil)) {
            premiumPaidUntil = until;
            updatedAt = now;
        }
    }

    public void endPaidPremium(Instant now) {
        if (premiumPaidUntil != null && premiumPaidUntil.isAfter(now)) {
            premiumPaidUntil = now;
            updatedAt = now;
        }
    }

    public PremiumSource premiumSource(Instant now) {
        if (role == UserRole.ADMIN) {return PremiumSource.ADMIN;}

        if (subscriber || (premiumPaidUntil != null && premiumPaidUntil.isAfter(now))) {
            return PremiumSource.SUBSCRIPTION;
        }

        return PremiumSource.NONE;
    }

    public void changePassword(String passwordHash, Instant now) {
        this.passwordHash = passwordHash;
        hasPassword = true;
        updatedAt = now;
    }

    public void linkGoogle(String googleSubject, Instant now) {
        this.googleSubject = googleSubject;
        updatedAt = now;
    }

    public void dropPassword(String unusablePasswordHash, Instant now) {
        passwordHash = unusablePasswordHash;
        hasPassword = false;
        updatedAt = now;
    }

    public void updatePicture(String pictureUrl, Instant now) {
        if (Objects.equals(this.pictureUrl, pictureUrl)) {return;}

        this.pictureUrl = pictureUrl;
        updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }

    public boolean isSubscriber() {
        return subscriber;
    }

    public Instant getPremiumPaidUntil() {
        return premiumPaidUntil;
    }

    public String getGoogleSubject() {
        return googleSubject;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public boolean hasPassword() {
        return hasPassword;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
