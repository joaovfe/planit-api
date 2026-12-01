package com.planit.api.trips;

import com.planit.api.GoogleAI.AiClient;
import com.planit.api.GoogleAI.TravelPromptFactory;
import com.planit.api.GoogleAI.dtos.TripSuggestionDto;
import com.planit.api.models.BaggageItemModel;
import com.planit.api.models.ClimateModel;
import com.planit.api.models.CountryModel;
import com.planit.api.models.DestinationModel;
import com.planit.api.models.SeasonModel;
import com.planit.api.models.TripModel;
import com.planit.api.models.Users;
import com.planit.api.repositories.BaggageItemRepository;
import com.planit.api.repositories.DestinationRepository;
import com.planit.api.repositories.TripRepository;
import com.planit.api.repositories.UserRepository;
import com.planit.api.trips.dtos.CreateTripDto;
import com.planit.api.trips.dtos.TripListDto;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TripsService {

    private final TripRepository tripRepository;
    private final UserRepository usersRepository;
    private final DestinationRepository destinationRepository;
    private final BaggageItemRepository baggageItemRepository;
    private final AiClient aiClient;
    private final TravelPromptFactory promptFactory;

    @Transactional
    public TripModel createTrip(CreateTripDto dto) {
        DestinationModel destination = resolveDestination(dto.destination());

        TripModel trip =
                tripRepository.save(
                        TripModel.builder()
                                .name(dto.name())
                                .user(dto.user())
                                .destination(destination)
                                .startDate(dto.startDate())
                                .endDate(dto.endDate())
                                .participants(dto.participants())
                                .createdAt(LocalDateTime.now())
                                .build());

        saveBaggageItems(trip, dto.baggageSuggestion());

        return trip;
    }

    private DestinationModel resolveDestination(DestinationModel destination) {
        if (destination.getId() == null) {
            return destinationRepository.save(destination);
        }
        return destination;
    }

    private void saveBaggageItems(TripModel trip, List<String> descriptions) {
        for (String description : descriptions) {
            BaggageItemModel baggageItem = new BaggageItemModel();
            baggageItem.setDescription(description);
            baggageItem.setTrip(trip);

            baggageItemRepository.save(baggageItem);
        }
    }

    public List<TripModel> listTrips(String search, int take, int skip) {
        var page =
                search != null && !search.isEmpty()
                        ? tripRepository.findByNameContainingIgnoreCase(
                                search, PageRequest.of(skip / take, take))
                        : tripRepository.findAll(PageRequest.of(skip / take, take));

        List<TripModel> content = page.getContent();

        return content;
    }

    public TripListDto getTripById(Long id) {
        TripModel trip =
                tripRepository
                        .findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Viagem não encontrada"));

        List<BaggageItemModel> baggageItems = baggageItemRepository.findByTrip(trip);

        return new TripListDto(
                trip.getId(),
                trip.getName(),
                trip.getStartDate(),
                trip.getEndDate(),
                baggageItems.stream()
                        .map(BaggageItemModel::getDescription)
                        .collect(Collectors.toList()),
                trip.getParticipants(),
                trip.getEndDate(),
                trip.getDestination());
    }

    public void updateTrip(Long id, CreateTripDto dto) {
        TripModel trip =
                tripRepository
                        .findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Viagem não encontrada"));

        trip.setName(dto.name());
        trip.setStartDate(dto.startDate());
        trip.setEndDate(dto.endDate());
        trip.setDestination(dto.destination());
        trip.setParticipants(dto.participants());
        trip.setUser(dto.user());

        updateBaggageSuggestions(trip, dto.baggageSuggestion());

        tripRepository.save(trip);
    }

    private void updateBaggageSuggestions(TripModel trip, List<String> newSuggestions) {
        List<BaggageItemModel> existingBaggageItems = trip.getBaggageItems();

        List<BaggageItemModel> updatedBaggageItems =
                newSuggestions.stream()
                        .map(
                                description -> {
                                    return existingBaggageItems.stream()
                                            .filter(
                                                    item ->
                                                            item.getDescription()
                                                                    .equals(description))
                                            .findFirst()
                                            .orElse(new BaggageItemModel(null, trip, description));
                                })
                        .collect(Collectors.toList());

        trip.setBaggageItems(updatedBaggageItems);

        existingBaggageItems.removeAll(updatedBaggageItems);
        baggageItemRepository.deleteAll(existingBaggageItems);
    }

    public void deleteTrip(Long id) {
        TripModel trip =
                tripRepository
                        .findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Viagem não encontrada"));

        tripRepository.delete(trip);
    }

    public TripSuggestionDto generateSuggestion(String email) {

        Users user =
                usersRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        CountryModel country = user.getCountryDesired();
        ClimateModel climate = user.getClimatePreference();
        SeasonModel season = user.getSeasonPreference();

        List<DestinationModel> matchingDestinations = destinationRepository.findAll();

        String prompt =
                promptFactory.destinationSuggestion(
                        country.getName(),
                        climate.getName(),
                        season.getName(),
                        matchingDestinations);

        String responseGoogle = aiClient.sendPrompt(prompt);

        return new TripSuggestionDto(responseGoogle);
    }
}
