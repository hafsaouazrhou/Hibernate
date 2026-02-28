package com.cinema.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "films")
public class Film {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "titre", nullable = false, length = 200)
    private String titre;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "duree", nullable = false)
    private int duree; // en minutes

    @Column(name = "genre", length = 50)
    private String genre;

    @Column(name = "realisateur", length = 100)
    private String realisateur;

    @Column(name = "age_minimum")
    private int ageMinimum = 0;

    @Column(name = "affiche_url", length = 500)
    private String afficheUrl;

    @OneToMany(mappedBy = "film", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Seance> seances = new ArrayList<>();


    public Film() {}

    public Film(String titre, String description, int duree, String genre,
                String realisateur, int ageMinimum) {
        this.titre = titre;
        this.description = description;
        this.duree = duree;
        this.genre = genre;
        this.realisateur = realisateur;
        this.ageMinimum = ageMinimum;
    }


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getRealisateur() { return realisateur; }
    public void setRealisateur(String realisateur) { this.realisateur = realisateur; }

    public int getAgeMinimum() { return ageMinimum; }
    public void setAgeMinimum(int ageMinimum) { this.ageMinimum = ageMinimum; }

    public String getAfficheUrl() { return afficheUrl; }
    public void setAfficheUrl(String afficheUrl) { this.afficheUrl = afficheUrl; }

    public List<Seance> getSeances() { return seances; }
    public void setSeances(List<Seance> seances) { this.seances = seances; }

    public String getDureeFormatee() {
        return (duree / 60) + "h" + String.format("%02d", duree % 60);
    }

    @Override
    public String toString() { return titre; }
}
