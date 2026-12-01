package com.planit.api.repositories;

import com.planit.api.models.BaggageItemModel;
import com.planit.api.models.TripModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BaggageItemRepository extends JpaRepository<BaggageItemModel, Long> {
    List<BaggageItemModel> findByTrip(TripModel trip);
}
