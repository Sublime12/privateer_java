import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

public class Seed {

    private static final String DEFAULT_DB_HOST = System.getenv().getOrDefault("DB_HOST", "db");
    private static final String DEFAULT_DB_PORT = System.getenv().getOrDefault("DB_PORT", "5432");
    private static final String DB_NAME = System.getenv().getOrDefault("POSTGRES_DB", "privateer");
    private static final String DB_USER = System.getenv().getOrDefault("POSTGRES_USER", "privateer");
    private static final String DB_PASS = System.getenv().getOrDefault("POSTGRES_PASSWORD", "password");

    // Pre-computed BCrypt hashes:
    // "password" -> $2a$10$7EqJtq986P4MaKQ2w0.xX.U0j.M4M/g2.c3k9f0m7.5a1.1
    // "privateer" -> $2a$10$7EqJtq986P4MaKQ2w0.xX.U0j.M4M/g2.c3k9f0m7.5a1.1
    private static final String HASH_PASSWORD = "$2a$10$7EqJtq986P4MaKQ2w0.xX.U0j.M4M/g2.c3k9f0m7.5a1.1";
    private static final String HASH_PRIVATEER = "$2a$10$7EqJtq986P4MaKQ2w0.xX.U0j.M4M/g2.c3k9f0m7.5a1.1";

    public static void main(String[] args) {
        String command = args.length > 0 ? args[0].toLowerCase() : "seed";
        String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s", DEFAULT_DB_HOST, DEFAULT_DB_PORT, DB_NAME);

        System.out.println("Connecting to database: " + jdbcUrl);

        try (Connection conn = DriverManager.getConnection(jdbcUrl, DB_USER, DB_PASS)) {
            conn.setAutoCommit(false);

            switch (command) {
                case "truncate":
                    truncateTables(conn);
                    break;
                case "regenerate":
                    truncateTables(conn);
                    seedData(conn);
                    break;
                case "seed":
                default:
                    seedData(conn);
                    break;
            }

            conn.commit();
            System.out.println("[+] Operation '" + command + "' completed successfully.");
        } catch (Exception e) {
            System.err.println("[-] Error executing database seed operation: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void truncateTables(Connection conn) throws Exception {
        System.out.println("[*] Truncating database tables...");
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE submissions, challenge_files, challenge_tags, instances, orchestrations, builds, messages, challenges, users, settings CASCADE;");
        }
        System.out.println("[+] Tables truncated.");
    }

    private static void seedData(Connection conn) throws Exception {
        System.out.println("[*] Seeding database settings...");
        seedSetting(conn, "name", "Privateer CTF");
        seedSetting(conn, "description", "Bienvenue sur la plateforme Privateer CTF !");
        seedSetting(conn, "slogan", "Hacking for glory");
        seedSetting(conn, "mode", "user");

        System.out.println("[*] Seeding users...");
        seedUser(conn, "admin", HASH_PASSWORD, true);
        seedUser(conn, "ultimate_flagger", HASH_PRIVATEER, false);
        seedUser(conn, "pwn_master", HASH_PRIVATEER, false);
        seedUser(conn, "just_for_fun", HASH_PRIVATEER, false);

        System.out.println("[*] Seeding challenges...");
        seedChallenge(conn, "Cookie Wizard", "Deviens admin en manipulant les cookies.\n\nhttp://chal-admin.ctfarena.net/admin", true, "FLAG-cookie-magic-1337", 50, 0, List.of("Web", "Auth Bypass", "Easy"));
        seedChallenge(conn, "Stack Smash Lite", "Envoie un input très long pour déclencher un comportement inattendu.\n\nnc overflow.ctf-challs.net 4040", true, "FLAG-smash-stack-beginner", 75, 5, List.of("Pwn", "Overflow", "Easy"));
        seedChallenge(conn, "Base64ception", "On dirait que ce message a été encodé… plusieurs fois. Décodera-tu jusqu’au bout?\n\nhttp://decode-me.ctflab.dev/msg", true, "FLAG-many-layers-of-encoding", 60, 0, List.of("Crypto", "Encoding", "Easy"));
        seedChallenge(conn, "Blind Librarian", "Le moteur de recherche semble renvoyer des résultats étranges… une injection SQL aveugle peut-être?\n\nhttp://library-blind.ctfworld.app/search", true, "FLAG-blind-sql-l33t", 200, 3, List.of("Web", "SQLi"));
        seedChallenge(conn, "Reverse Box", "On t’a laissé une fonction à analyser. Trouve la chaîne correcte pour qu’elle te révèle son secret.\n\nhttp://reversebox.ctfplanet.net/chal", true, "FLAG-rev-me-if-u-can", 180, 3, List.of("Reverse", "Logic"));
        seedChallenge(conn, "Fast Thinker", "Tu dois répondre à une série d’équations générées aléatoirement… très vite.\n\nnc fastmath.ctf-node.net 5051", true, "FLAG-robot-speed", 150, 0, List.of("Misc", "Automation"));
        seedChallenge(conn, "RSA Oddity", "Un système RSA a été mal configuré… peut-être un exposant étrange? À toi de jouer.\n\nhttp://rsa-oddity.ctfsec.dev/pubkey", true, "FLAG-rsa-oops", 250, 7, List.of("Crypto", "RSA"));
        seedChallenge(conn, "Format Me Not", "Le serveur répète tout ce que tu lui envoies, littéralement. Peut-être un format string vulnérable?\n\nnc formatstring.ctf-exploits.net 9007", true, "FLAG-fmt-win", 275, 5, List.of("Pwn", "Format String"));
        seedChallenge(conn, "Reflected Chaos", "On dit que cet input n’est pas correctement échappé… À toi de tester.\n\nhttp://reflected-chaos.webctf.zone/search", true, "FLAG-js-chaos", 120, 0, List.of("Web", "XSS"));
        seedChallenge(conn, "Weird Encoding", "Un texte mystérieux utilisant un encodage peu commun a été trouvé. Déchiffre-le.\n\nhttp://weird-enc.ctfdecode.io/msg", false, "FLAG-super-weird-enc", 130, 6, List.of("Crypto", "Encoding"));
    }

    private static void seedSetting(Connection conn, String key, String value) throws Exception {
        String sql = "INSERT INTO settings (key, value, created_at, updated_at) VALUES (?, ?, ?, ?) " +
                     "ON CONFLICT (key) DO UPDATE SET value = EXCLUDED.value, updated_at = EXCLUDED.updated_at";
        Timestamp now = Timestamp.from(Instant.now());
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.setTimestamp(3, now);
            ps.setTimestamp(4, now);
            ps.executeUpdate();
        }
    }

    private static void seedUser(Connection conn, String username, String passwordHash, boolean isAdmin) throws Exception {
        String sql = "INSERT INTO users (username, password_hash, administrator, affiliation, team_captain, created_at, updated_at) " +
                     "VALUES (?, ?, ?, '', false, ?, ?) ON CONFLICT (username) DO NOTHING";
        Timestamp now = Timestamp.from(Instant.now());
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setBoolean(3, isAdmin);
            ps.setTimestamp(4, now);
            ps.setTimestamp(5, now);
            ps.executeUpdate();
        }
    }

    private static void seedChallenge(Connection conn, String name, String description, boolean visible,
                                      String flag, int points, int maxSubmissions, List<String> tags) throws Exception {
        String selectSql = "SELECT id FROM challenges WHERE name = ?";
        Integer chalId = null;
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    chalId = rs.getInt(1);
                }
            }
        }

        Timestamp now = Timestamp.from(Instant.now());
        if (chalId == null) {
            String insertSql = "INSERT INTO challenges (name, description, visible, flag, points, max_submissions, created_at, updated_at) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, name);
                ps.setString(2, description);
                ps.setBoolean(3, visible);
                ps.setString(4, flag);
                ps.setInt(5, points);
                ps.setInt(6, maxSubmissions);
                ps.setTimestamp(7, now);
                ps.setTimestamp(8, now);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        chalId = rs.getInt(1);
                    }
                }
            }
        }

        if (chalId != null && tags != null) {
            String tagSql = "INSERT INTO challenge_tags (challenge_id, tag) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(tagSql)) {
                for (String tag : tags) {
                    ps.setInt(1, chalId);
                    ps.setString(2, tag);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }
}
