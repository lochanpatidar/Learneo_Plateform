
package com.learneo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.PriceNegotiationDTO;
import com.learneo.dto.PriceNegotiationResponse;
import com.learneo.entity.PriceNegotiation;
import com.learneo.service.PriceNegotiationService;

@RestController
@RequestMapping("/api/price-negotiations")
public class PriceNegotiationController {

    private final PriceNegotiationService negotiationService;

    public PriceNegotiationController(
            PriceNegotiationService negotiationService) {
        this.negotiationService = negotiationService;
    }

    private PriceNegotiationResponse convert(PriceNegotiation offer) {

        PriceNegotiationResponse response =
                new PriceNegotiationResponse();

        response.setId(offer.getId());
        response.setRequestId(offer.getLearningRequest().getId());
        response.setOfferedById(offer.getOfferedBy().getId());
        response.setOfferedByName(offer.getOfferedBy().getName());
        response.setOfferedPrice(offer.getOfferedPrice());
        response.setMessage(offer.getMessage());
        response.setStatus(offer.getStatus());
        response.setCreatedAt(offer.getCreatedAt());

        return response;
    }

    // 1. Teacher creates initial price offer
    @PostMapping("/offer")
    public ResponseEntity<PriceNegotiationResponse> createOffer(
            @RequestBody PriceNegotiationDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        PriceNegotiation offer =
                negotiationService.createOffer(
                        dto, userDetails.getUsername());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convert(offer));
    }

    // 2. Learner or teacher creates counter offer
    @PostMapping("/{id}/counter")
    public ResponseEntity<PriceNegotiationResponse> counterOffer(
            @PathVariable Long id,
            @RequestBody PriceNegotiationDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        PriceNegotiation offer =
                negotiationService.counterOffer(
                        id, dto, userDetails.getUsername());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convert(offer));
    }

    // 3. Accept or reject price offer
    @PutMapping("/{id}/decision")
    public ResponseEntity<PriceNegotiationResponse> decideOffer(
            @PathVariable Long id,
            @RequestParam("decision") String decision,
            @AuthenticationPrincipal UserDetails userDetails) {

        PriceNegotiation offer =
                negotiationService.decideOffer(
                        id, decision, userDetails.getUsername());

        return ResponseEntity.ok(convert(offer));
    }

    // 4. Get complete negotiation history
    @GetMapping("/request/{requestId}")
    public ResponseEntity<List<PriceNegotiationResponse>> getHistory(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {

        List<PriceNegotiationResponse> response =
                negotiationService
                        .getNegotiationHistory(
                                requestId, userDetails.getUsername())
                        .stream()
                        .map(this::convert)
                        .toList();

        return ResponseEntity.ok(response);
    }
}
