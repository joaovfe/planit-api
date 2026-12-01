package com.planit.api.baggage;

import com.planit.api.GoogleAI.AiClient;
import com.planit.api.GoogleAI.TravelPromptFactory;
import com.planit.api.baggage.dtos.BaggageItemDto;
import com.planit.api.baggage.dtos.CreateBaggageItemDto;
import com.planit.api.models.BaggageItemModel;
import com.planit.api.models.DestinationModel;
import com.planit.api.repositories.BaggageItemRepository;
import com.planit.api.repositories.ClimateRepository;
import com.planit.api.repositories.DestinationRepository;
import com.planit.api.repositories.SeasonRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BaggageItemService {

    private final BaggageItemRepository baggageItemRepository;
    private final DestinationRepository destinationRepository;
    private final ClimateRepository climateRepository;
    private final SeasonRepository seasonRepository;
    private final AiClient aiClient;
    private final TravelPromptFactory promptFactory;

    @Autowired
    public BaggageItemService(
            BaggageItemRepository baggageItemRepository,
            DestinationRepository destinationRepository,
            ClimateRepository climateRepository,
            SeasonRepository seasonRepository,
            AiClient aiClient,
            TravelPromptFactory promptFactory) {
        this.baggageItemRepository = baggageItemRepository;
        this.destinationRepository = destinationRepository;
        this.climateRepository = climateRepository;
        this.seasonRepository = seasonRepository;
        this.aiClient = aiClient;
        this.promptFactory = promptFactory;
    }

    public BaggageItemModel createBaggageItem(CreateBaggageItemDto baggageItemDto) {

        BaggageItemModel baggageItem =
                BaggageItemModel.builder().description(baggageItemDto.description()).build();

        return baggageItemRepository.save(baggageItem);
    }

    public List<BaggageItemModel> getAllBaggageItems() {
        return baggageItemRepository.findAll();
    }

    public BaggageItemModel getBaggageItem(Long id) {
        return baggageItemRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item de bagagem não encontrado"));
    }

    public BaggageItemModel updateBaggageItem(Long id, CreateBaggageItemDto baggageItemDetails) {
        BaggageItemModel baggageItem =
                baggageItemRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Item de bagagem não encontrado"));

        baggageItem.setDescription(baggageItemDetails.description());

        return baggageItemRepository.save(baggageItem);
    }

    public void deleteBaggageItem(Long id) {
        BaggageItemModel baggageItem =
                baggageItemRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Item de bagagem não encontrado"));

        baggageItemRepository.delete(baggageItem);
    }

    public BaggageItemDto suggestBaggageItems(Long destinationId) {

        DestinationModel destination =
                destinationRepository
                        .findById(destinationId)
                        .orElseThrow(() -> new RuntimeException("Tipo de destino não encontrado"));

        String prompt = promptFactory.baggageList(destination);

        String suggestions = aiClient.sendPrompt(prompt);

        return new BaggageItemDto(suggestions);
    }
}
