package com.cinema.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "seances")
public class Seance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Column(name = "salle", nullable = false, length = 50)
    private String salle;

    @Column(name = "capacite", nullable = false)
    private int capacite = 100;

    @Column(name = "places_disponibles", nullable = false)
    private int placesDisponibles = 100;

    @Column(name = "prix", nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_seance", length = 10)
    private TypeSeance typeSeance = TypeSeance.D2;

    @OneToMany(mappedBy = "seance", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();

    public enum TypeSeance {
        D2("2D"), D3("3D"), IMAX("IMAX"), D4X("4DX");

        private final String label;
        TypeSeance(String label) { this.label = label; }
        public String getLabel() { return label; }

        @Override
        public String toString() { return label; }

        public static TypeSeance fromLabel(String label) {
            for (TypeSeance t : values()) {
                if (t.label.equalsIgnoreCase(label)) return t;
            }
            return D2;
        }
    }


    public Seance() {}


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public int getPlacesDisponibles() { return placesDisponibles; }
    public void setPlacesDisponibles(int placesDisponibles) { this.placesDisponibles = placesDisponibles; }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

    public TypeSeance getTypeSeance() { return typeSeance; }
    public void setTypeSeance(TypeSeance typeSeance) { this.typeSeance = typeSeance; }

    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }

    public String getDateHeureFormatee() {
        if (dateHeure == null) return "";
        return dateHeure.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }


    public String getFilmTitre() {
        return film != null ? film.getTitre() : "";
    }

    @Override
    public String toString() {
        return getFilmTitre() + " - " + getDateHeureFormatee() + " - " + salle
               + " (" + (typeSeance != null ? typeSeance.getLabel() : "") + ")";
    }
}
