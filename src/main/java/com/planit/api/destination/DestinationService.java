package com.planit.api.destination;

import static com.planit.api.common.EntityLookup.findOrThrow;

import com.planit.api.destination.dtos.CreateDestinationDto;
import com.planit.api.destination.dtos.DestinationDto;
import com.planit.api.destination.dtos.DestinationRankingDto;
import com.planit.api.enums.EVisualizationType;
import com.planit.api.models.DestinationFavoriteModel;
import com.planit.api.models.DestinationModel;
import com.planit.api.models.DestinationTypeModel;
import com.planit.api.models.Users;
import com.planit.api.repositories.DestinationFavoriteRepository;
import com.planit.api.repositories.DestinationRepository;
import com.planit.api.repositories.DestinationRepository.DestinationRankingProjection;
import com.planit.api.repositories.DestinationTypeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;

@Service
public class DestinationService {

    @PersistenceContext private EntityManager entityManager;

    private final DestinationRepository destinationRepository;
    private final DestinationTypeRepository typeRepository;
    private final DestinationFavoriteRepository favoriteRepository;

    /** Consulta de ranking de cada tipo de visualização; um tipo novo entra só aqui. */
    private final Map<EVisualizationType, Supplier<List<DestinationRankingProjection>>>
            rankingQueries = new EnumMap<>(EVisualizationType.class);

    public DestinationService(
            DestinationRepository destinationRepository,
            DestinationTypeRepository typeRepository,
            DestinationFavoriteRepository favoriteRepository) {
        this.destinationRepository = destinationRepository;
        this.typeRepository = typeRepository;
        this.favoriteRepository = favoriteRepository;
        rankingQueries.put(
                EVisualizationType.VIEW, destinationRepository::findAllWithViewCountRanking);
        rankingQueries.put(
                EVisualizationType.FAVORITE,
                destinationRepository::findAllWithFavoriteCountRanking);
    }

    public List<DestinationDto> listDestinations() {
        List<DestinationModel> destinations = destinationRepository.findAll();

        return destinations.stream()
                .map(
                        dest ->
                                DestinationDto.builder()
                                        .id(dest.getId())
                                        .name(dest.getName())
                                        .description(dest.getDescription())
                                        .type(dest.getType())
                                        .build())
                .toList();
    }

    @Transactional
    public DestinationModel createDestination(CreateDestinationDto dto) {
        DestinationTypeModel type =
                findOrThrow(typeRepository, dto.typeId(), "Tipo não encontrado");
        DestinationModel destination =
                DestinationModel.builder()
                        .name(dto.name())
                        .description(dto.description())
                        .type(type)
                        .build();

        return destinationRepository.save(destination);
    }

    public void updateDestination(Long id, CreateDestinationDto dto) {
        DestinationModel model = findOrThrow(destinationRepository, id, "Destino não encontrado");

        model.setName(dto.name());
        model.setDescription(dto.description());

        destinationRepository.save(model);
    }

    public void deleteDestination(Long id) {
        DestinationModel trip = findOrThrow(destinationRepository, id, "Viagem não encontrada");

        destinationRepository.delete(trip);
    }

    public DestinationModel getDestinationById(Long id) {
        return findOrThrow(destinationRepository, id, "Destino não encontrado");
    }

    public DestinationModel getDestinationAndIncrementView(Long id) {
        DestinationModel destination = getDestinationById(id);

        destination.incrementViewCount();

        return destinationRepository.save(destination);
    }

    @Transactional
    public String favorite(Long destinationId, Users user) {
        DestinationModel destination =
                findOrThrow(destinationRepository, destinationId, "Destino não encontrado");

        boolean alreadyFavorited = favoriteRepository.existsByUserAndDestination(user, destination);

        if (alreadyFavorited) {
            return "Este destino já está favoritado.";
        }

        DestinationFavoriteModel favorite =
                DestinationFavoriteModel.builder().user(user).destination(destination).build();

        favoriteRepository.save(favorite);

        destination.incrementFavoriteCount();
        destinationRepository.save(destination);

        return "Destino favoritado com sucesso!";
    }

    @Transactional
    public String unfavorite(Long destinationId, Users user) {
        DestinationModel destination = getDestinationById(destinationId);

        Optional<DestinationFavoriteModel> favoriteOpt =
                favoriteRepository.findByUserAndDestination(user, destination);

        if (favoriteOpt.isEmpty()) {
            return "Este destino não está favoritado por este usuário.";
        }

        DestinationFavoriteModel favorite = favoriteOpt.get();

        if (!favorite.getUser().getId().equals(user.getId())) {
            throw new SecurityException(
                    "Você não pode desfavoritar um destino favoritado por outro usuário.");
        }

        favoriteRepository.delete(favorite);

        destination.decrementFavoriteCount();
        destinationRepository.save(destination);

        return "Destino removido dos favoritos com sucesso!";
    }

    public List<DestinationRankingDto> getDestinationsByRanking(
            EVisualizationType visualizationType) {
        List<DestinationRankingProjection> projections =
                rankingQueries
                        .getOrDefault(
                                visualizationType, rankingQueries.get(EVisualizationType.VIEW))
                        .get();

        return projections.stream()
                .map(
                        p ->
                                new DestinationRankingDto(
                                        p.getId(),
                                        p.getName(),
                                        p.getCountry(),
                                        p.getDescription(),
                                        p.getViewCount(),
                                        p.getFavoriteCount(),
                                        p.getRanking()))
                .toList();
    }
}
