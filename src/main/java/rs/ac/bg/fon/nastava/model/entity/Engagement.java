package rs.ac.bg.fon.nastava.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "angazovanje")
public class Engagement {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    private Integer brojCasova;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeachingForm uloga;

    private Integer akademskaGodina;

    @ManyToOne
    @JoinColumn(name = "predmet_id")
    private Subject predmet;

    @ManyToOne
    @JoinColumn(name = "zaposleni_id")
    private Employee zaposleni;

}