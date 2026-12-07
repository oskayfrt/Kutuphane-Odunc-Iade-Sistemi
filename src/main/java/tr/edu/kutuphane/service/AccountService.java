package tr.edu.kutuphane.service;

import java.io.IOException;
import java.nio.file.*;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;
import java.util.Properties;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Accounts for a local installation of the desktop application. */
public final class AccountService {
    public enum Role {
        ADMIN("Yönetici"), STAFF("Personel"), STUDENT("Öğrenci"), VISITOR("Ziyaretçi");

        private final String label;
        Role(String label) { this.label = label; }
        @Override public String toString() { return label; }
        public boolean canManageLibrary() { return this == ADMIN || this == STAFF; }
    }

    public static final class Session {
        private final AccountService owner;
        private final String username;
        private final Role role;
        private boolean active = true;

        private Session(AccountService owner, String username, Role role) {
            this.owner = owner;
            this.username = username;
            this.role = role;
        }

        public String username() { return username; }
        public Role role() { return role; }
        public void close() { active = false; }
    }

    private static final int HASH_ROUNDS = 600_000;
    private final SecureRandom random = new SecureRandom();
    private final Path file;
    private final Properties accounts = new Properties();

    public AccountService(Path file) throws IOException {
        this.file = file.toAbsolutePath().normalize();
        try (var input = Files.newInputStream(this.file)) {
            accounts.load(input);
            validateAccounts();
        } catch (NoSuchFileException exception) {
            // A new installation creates its first administrator through the setup form.
        }
    }

    private void validateAccounts() throws IOException {
        boolean hasAdmin = false;
        try {
            for (String username : accounts.stringPropertyNames()) {
                String[] fields = accountFields(username);
                if (fields.length != 3 || Base64.getDecoder().decode(fields[1]).length != 16
                        || Base64.getDecoder().decode(fields[2]).length != 32) {
                    throw new IllegalArgumentException();
                }
                if (Role.valueOf(fields[0]) == Role.ADMIN) hasAdmin = true;
            }
            if (!hasAdmin) throw new IllegalArgumentException();
        } catch (IllegalArgumentException exception) {
            throw new IOException("Geçersiz hesap dosyası.", exception);
        }
    }

    public synchronized boolean needsSetup() { return accounts.isEmpty(); }

    public synchronized void setupAdmin(String username, char[] password) throws IOException {
        if (!needsSetup()) throw new IllegalArgumentException("Yönetici hesabı zaten kurulmuş.");
        create(username, password, Role.ADMIN);
    }

    public synchronized void register(String username, char[] password, Role role) throws IOException {
        if (needsSetup()) throw new IllegalArgumentException("Önce yönetici hesabı kurulmalı.");
        if (role != Role.STUDENT && role != Role.VISITOR) {
            throw new IllegalArgumentException("Kayıt için Öğrenci veya Ziyaretçi seçin.");
        }
        create(username, password, role);
    }

    public synchronized Session login(String username, char[] password) {
        String key = normalize(username);
        String[] fields = accountFields(key);
        if (fields == null || password.length > 128) return null;
        byte[] salt = Base64.getDecoder().decode(fields[1]);
        byte[] expected = Base64.getDecoder().decode(fields[2]);
        byte[] actual = hash(password, salt);
        try {
            if (!MessageDigest.isEqual(expected, actual)) return null;
            return new Session(this, key, Role.valueOf(fields[0]));
        } finally {
            Arrays.fill(actual, (byte) 0);
        }
    }

    public synchronized void grantStaff(Session admin, String username) throws IOException {
        if (admin == null || admin.owner != this || !admin.active || admin.role != Role.ADMIN) {
            throw new IllegalArgumentException("Bu işlem için yönetici oturumu gerekir.");
        }
        String key = normalize(username);
        String[] fields = accountFields(key);
        if (fields == null) throw new IllegalArgumentException("Kullanıcı bulunamadı.");
        Role role = Role.valueOf(fields[0]);
        if (role == Role.ADMIN || role == Role.STAFF) {
            throw new IllegalArgumentException("Bu hesap zaten kütüphaneyi yönetebiliyor.");
        }
        save(key, Role.STAFF.name() + ":" + fields[1] + ":" + fields[2]);
    }

    private void create(String username, char[] password, Role role) throws IOException {
        String key = normalize(username);
        if (!key.matches("[\\p{L}\\p{N}_.-]{3,32}")) {
            throw new IllegalArgumentException("Kullanıcı adı 3-32 karakter olmalı. Harf, rakam, nokta, tire veya alt çizgi kullanın.");
        }
        if (accounts.containsKey(key)) throw new IllegalArgumentException("Bu kullanıcı adı zaten kayıtlı.");
        if (password.length < 8 || password.length > 128) {
            throw new IllegalArgumentException("Şifre 8-128 karakter olmalı.");
        }
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] derived = hash(password, salt);
        try {
            var encoder = Base64.getEncoder();
            save(key, role.name() + ":" + encoder.encodeToString(salt) + ":" + encoder.encodeToString(derived));
        } finally {
            Arrays.fill(derived, (byte) 0);
        }
    }

    private String[] accountFields(String key) {
        String value = accounts.getProperty(key);
        return value == null ? null : value.split(":", -1);
    }

    private void save(String key, String value) throws IOException {
        Properties updated = new Properties();
        updated.putAll(accounts);
        updated.setProperty(key, value);
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "accounts-", ".tmp");
        try {
            try (var output = Files.newOutputStream(temporary)) { updated.store(output, "Library accounts"); }
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            accounts.setProperty(key, value);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static byte[] hash(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, HASH_ROUNDS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Şifre doğrulayıcısı başlatılamadı.", exception);
        } finally {
            spec.clearPassword();
        }
    }

    private static String normalize(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }
}
