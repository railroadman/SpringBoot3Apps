package demo.acl;

import jakarta.persistence.*;

@Entity
@Table(name = "documents")
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String content;
    private String owner;
    private boolean shared; // shared documents are readable by everyone

    protected Document() {}

    public Document(String title, String content, String owner, boolean shared) {
        this.title = title;
        this.content = content;
        this.owner = owner;
        this.shared = shared;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getOwner() { return owner; }
    public boolean isShared() { return shared; }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setShared(boolean shared) { this.shared = shared; }
}
