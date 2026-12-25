package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.GuiUtils;

import java.util.ArrayList;
import java.util.List;

/** Parts of the card info of a game ({@link SwccgGameMediator#produceCardInfo}): what may be told, and where the card is. */
final class CardInfoText {
    private CardInfoText() {
    }

    /**
     * True if this player sees only the back of the card, or does not see it at all: nothing about which card it is may
     * be sent to them. The rule is the one by which the game page gets a card back instead of a card (GameEvent.card).
     */
    static boolean hidesIdentity(GameState gameState, String viewer, PhysicalCard card) {
        Zone zone = card.getZone();
        if (zone == null)
            return true;
        if (zone == Zone.STACKED_FACE_DOWN)
            return !GameUtils.canExamineFaceDownStackedCard(gameState, viewer, card);
        if (!zone.isPublic() && !(zone.isVisibleByOwner() && viewer.equals(card.getOwner())))
            return true;
        return !zone.isInPlay() && GameUtils.isGenericCardBack(card.getBlueprintId(gameState, false));
    }

    /**
     * The card a modifier comes from. A card in somebody else's hand, or face down, is not named. One that has gone to a
     * pile since is: it was played for all to see.
     */
    static String source(GameState gameState, String viewer, PhysicalCard source) {
        Zone zone = source.getZone();
        boolean secret = zone == Zone.HAND || zone == Zone.SABACC_HAND || zone == Zone.STACKED_FACE_DOWN;
        return secret && hidesIdentity(gameState, viewer, source) ? "a card you cannot see" : GameUtils.getCardLink(source);
    }

    /** " (printed 3)" when the value is not the printed one. */
    static String printed(Float printed, float current) {
        return printed == null || printed == current ? "" : " (printed " + GuiUtils.formatAsString(printed) + ")";
    }

    /** Where the card is and which cards are with it: its location, what it is on, what is on it, captives and their escort. */
    static String place(GameState gameState, ModifiersQuerying modifiersQuerying, String viewer, PhysicalCard card) {
        StringBuilder sb = new StringBuilder();
        Zone zone = card.getZone();
        if (zone.isInPlay() && card.getBlueprint().getCardCategory() != CardCategory.LOCATION) {
            PhysicalCard location = modifiersQuerying.getLocationThatCardIsAt(gameState, card);
            if (location != null)
                line(sb, "At: ", GameUtils.getCardLink(location));
        }
        PhysicalCard attachedTo = card.getAttachedTo();
        boolean aboard = card.isPilotOf() || card.isPassengerOf() || card.isInCargoHoldAsCapitalStarship()
                || card.isInCargoHoldAsStarfighterOrTIE() || card.isInCargoHoldAsVehicle();
        if (attachedTo != null && !aboard && !card.isCaptive())
            line(sb, "On: ", GameUtils.getCardLink(attachedTo));
        if (card.isCaptive()) {
            PhysicalCard holder = card.getEscort() != null ? card.getEscort() : attachedTo;
            line(sb, card.isImprisoned() ? "Imprisoned in: " : "Captive, escorted by: ", holder != null ? GameUtils.getCardLink(holder) : "nobody");
        }
        if (card.getStackedOn() != null)
            line(sb, zone == Zone.STACKED_FACE_DOWN ? "Stacked face down on: " : "Stacked on: ", GameUtils.getCardLink(card.getStackedOn()));

        List<PhysicalCard> captives = gameState.getCaptivesOfEscort(card);
        if (!captives.isEmpty())
            line(sb, "Captives: ", GameUtils.getAppendedNames(captives));
        List<PhysicalCard> attached = new ArrayList<>(gameState.getAttachedCards(card));
        attached.removeIf(other -> captives.contains(other) || other.isInCargoHoldAsCapitalStarship());
        if (!attached.isEmpty())
            line(sb, "Cards on it: ", GameUtils.getAppendedNames(attached));
        return sb.toString();
    }

    /** The cards stacked on this one: those this player sees by name, the others by number only. */
    static String stacked(GameState gameState, String viewer, List<PhysicalCard> stackedCards) {
        List<PhysicalCard> seen = stackedCards.stream().filter(card -> !hidesIdentity(gameState, viewer, card)).toList();
        int hidden = stackedCards.size() - seen.size();
        StringBuilder sb = new StringBuilder().append(stackedCards.size());
        if (!seen.isEmpty())
            sb.append(" (").append(GameUtils.getAppendedNames(seen)).append(hidden > 0 ? " and " + hidden + " face down" : "").append(")");
        return sb.toString();
    }

    private static void line(StringBuilder sb, String name, String value) {
        sb.append("<div>").append(name).append(value).append("</div>");
    }
}
