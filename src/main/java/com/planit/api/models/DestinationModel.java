package com.planit.api.models;

import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@SequenceGenerator(name = "destinations_id_seq", sequenceName = "destinations_id_seq", allocationSize = 1, schema = "planit")
@Table(name = "destinations", schema = "planit")
public class DestinationModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "destinations_id_seq")
    private Long id;

    private String name;

    private String country;

    private String description;

    @ManyToOne
    @JoinColumn(name = "type_id")
    private DestinationTypeModel type;

    @Column(name = "view_count")
    private Integer viewCount;

    @Column(name = "favorite_count")
    private Integer favoriteCount;

    public void incrementViewCount() {
        viewCount = increment(viewCount);
    }

    public void incrementFavoriteCount() {
        favoriteCount = increment(favoriteCount);
    }

    /** Diminui o contador de favoritos sem deixar passar de zero. */
    public void decrementFavoriteCount() {
        int current = favoriteCount != null ? favoriteCount : 0;
        favoriteCount = Math.max(0, current - 1);
    }

    private static int increment(Integer counter) {
        return counter != null ? counter + 1 : 1;
    }
}
