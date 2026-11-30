import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class FileScoreStorage implements HighScoreStorage {
    private final Path file;
    private int highScore;
    private boolean saveFailed;

    public FileScoreStorage(Path file) throws IOException {
        this.file = file;

        try {
            highScore = Math.max(0, Integer.parseInt(Files.readString(file).trim()));
        } catch (NoSuchFileException error) {
            highScore = 0;
        } catch (NumberFormatException error) {
            throw new IOException("The high-score file must contain a whole number.", error);
        }
    }

    @Override
    public int loadHighScore() {
        return highScore;
    }

    @Override
    public void saveHighScore(int score) {
        highScore = score;

        try {
            Files.writeString(file, Integer.toString(score));
            saveFailed = false;
        } catch (IOException error) {
            saveFailed = true;
            System.err.println("Could not save the high score: " + error.getMessage());
        }
    }

    public boolean hasSaveError() {
        return saveFailed;
    }
}