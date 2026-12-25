package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.Locale;
import java.util.Set;

/**
 * Who may be a Rep by the printed text of Agents In The Court (112_1o) and My Kind Of Scum (112_15o): an alien "whose lore
 * specifies its species". Decipher added that "a character who's species is defined in the Glossary or Glossary Supplement
 * may be revealed normally as a Rep as if that species was defined in that card's lore" (Glossary Supplement, 29 January 2002).
 */
public final class PrintedRep {
    /**
     * The unique aliens whose species the Glossary Supplement gives ("This character is a Hutt") and their lore does not.
     * Not in it, so no Reps: Gardulla The Hutt, Iasa and Thedit.
     */
    private static final Set<String> SPECIES_IN_GLOSSARY = Set.of("Dash Rendar", "General Jar Jar", "Jabba Desilijic Tiure", "Thok & Thug");

    public static final Filter speciesSpecified = new Filter() {
        @Override
        public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
            return isSpeciesSpecified(physicalCard.getBlueprint());
        }
    };

    private PrintedRep() {
    }

    public static boolean isSpeciesSpecified(SwccgCardBlueprint card) {
        if (!card.hasSpeciesAttribute() || card.getSpecies() == null) {
            return false;
        }
        return SPECIES_IN_GLOSSARY.contains(card.getTitle())
                || (card.getLore() != null && letters(card.getLore()).contains(letters(card.getSpecies().getHumanReadable())));
    }

    /** Letters only, doubled ones once: Ghoel's card says "Wol Cabasshite", the species is written "Wol Cabbasshite". */
    private static String letters(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "").replaceAll("(.)\\1+", "$1");
    }
}
