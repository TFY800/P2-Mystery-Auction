package auction.persistence;

import auction.domain.AuctionRecord;
import auction.domain.GameSession;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class SaveRepository {
    private final Path path;
    public SaveRepository(Path path) {
        if (path == null) throw new IllegalArgumentException("Save path is required.");
        this.path = path.toAbsolutePath();
    }
    public boolean exists() { return Files.exists(path); }
    public void save(GameSession session, boolean overwrite) throws IOException {
        if (session == null || !session.isBetweenRounds()) {
            throw new IllegalStateException("Save only between rounds.");
        }

        List<String> lines = new ArrayList<>();
        lines.add("MYSTERY-SAVE-2");
        lines.add(session.getId() + "\t" + session.getPlayer().getName() + "\t"
                + session.getPlayer().getBalance() + "\t" + session.getNextRound());

        for (AuctionRecord record : session.getHistory()) {
            lines.add(record.getRound() + "\t" + record.getWinner() + "\t" + record.getWinningBid() + "\t"
                    + record.getResaleValue() + "\t" + record.getIdentity());
        }

        Files.createDirectories(path.getParent());
        if (overwrite) {
            Files.write(path, lines, StandardCharsets.UTF_8);
        } else {
            Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        }
    }
    public GameSession load() throws IOException {
        if (!exists()) throw new IOException("Save file is missing: " + path);
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            if (!"MYSTERY-SAVE-2".equals(reader.readLine())) throw new IllegalArgumentException("Invalid save header.");
            String playerLine = reader.readLine();
            if (playerLine == null) throw new IllegalArgumentException("Missing player data.");
            String[] header = playerLine.split("\t", -1);
            if (header.length != 4) throw new IllegalArgumentException("Invalid player data.");
            List<AuctionRecord> records = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (records.size() == 10) throw new IllegalArgumentException("Too many rounds.");
                String[] f = line.split("\t", -1);
                if (f.length != 5) throw new IllegalArgumentException("Invalid auction record.");
                records.add(new AuctionRecord(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                        Integer.parseInt(f[2]), Integer.parseInt(f[3]), f[4]));
            }
            return GameSession.restore(header[0], header[1], Integer.parseInt(header[2]),
                    Integer.parseInt(header[3]), records);
        } catch (IllegalArgumentException e) {
            throw new IOException("Corrupt save: " + e.getMessage(), e);
        }
    }
}
