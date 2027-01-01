package com.gempukku.swccgo.logic.asteroid;

import com.gempukku.swccgo.game.PhysicalCard;

/** A card as it was when something happened to it, for showing it afterwards. */
public record ShownCard(int cardId, String blueprintId, String title, Float destiny) {
    public static ShownCard of(PhysicalCard card) {
        return card == null ? null : new ShownCard(card.getCardId(), card.getBlueprintId(true), card.getBlueprint().getTitle(), card.getBlueprint().getDestiny());
    }
}
