import java.util.Objects;

public class Quiz {
    private int id;
    private String title;
    private String description;

    public Quiz(String title, String description) {
        setTitle(title);
        setDescription(description);
    }

    public Quiz(int id, String title, String description) {
        this(title, description);
        setId(id);
    }

    // Getters and Setters with validation
    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID cannot be negative");
        this.id = id;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title.trim();
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description != null ? description.trim() : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Quiz quiz = (Quiz) o;
        return id == quiz.id && title.equals(quiz.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title);
    }

    @Override
    public String toString() {
        return "Quiz{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + (description.length() > 20 ?
                description.substring(0, 17) + "..." : description) + '\'' +
                '}';
    }
}