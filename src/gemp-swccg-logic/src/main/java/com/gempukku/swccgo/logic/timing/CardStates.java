package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * One word for each state of a card in play that its player has to know and that the card's picture and place do not
 * tell, for the new table (swccg-guild/work#1458). At most two for a card, the one that matters most first.
 */
final class CardStates {
    private static final int MOST = 2;

    private CardStates() {
    }

    /** By card id, only the cards that have a state; words joined with a comma. */
    static Map<Integer, String> ofCardsInPlay(GameState gameState) {
        Map<Integer, String> states = new TreeMap<>();
        for (PhysicalCard card : gameState.getCardsInPlay()) {
            if (card.getZone() == Zone.STACKED_FACE_DOWN)
                continue;
            List<String> words = of(card);
            if (!words.isEmpty())
                states.put(card.getCardId(), String.join(",", words.subList(0, Math.min(MOST, words.size()))));
        }
        return states;
    }

    static List<String> of(PhysicalCard card) {
        List<String> words = new ArrayList<>();
        add(words, card.isMissing(), "Missing");
        // A frozen or imprisoned character is a captive too: the narrower word says it
        if (card.isFrozen())
            words.add("Frozen");
        else if (card.isImprisoned())
            words.add("Imprisoned");
        else if (card.isCaptive())
            words.add("Captive");
        add(words, card.isCapturedStarship(), "Captured");
        add(words, card.isHit(), "Hit");
        add(words, card.isUndercover(), "Undercover");
        add(words, card.isConcealed(), "Concealed");
        add(words, card.isCrashed(), "Crashed");
        add(words, card.isDamaged(), "Damaged");
        add(words, card.isBinaryOff(), "Off");
        add(words, card.isSuspended(), "Suspended");
        add(words, card.isCollapsed(), "Collapsed");
        add(words, card.isDisarmed(), "Disarmed");
        add(words, card.isMouthClosed(), "Closed");
        add(words, card.isMakingBombingRun(), "Bombing");
        return words;
    }

    private static void add(List<String> words, boolean is, String word) {
        if (is)
            words.add(word);
    }
}
