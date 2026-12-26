package com.gempukku.swccgo.filters;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Creature classifications retained by Original Virtual AR1.7.1 and Legacy AR2.0, page9-5. */
public final class LegacyCreatureFilters {
    private LegacyCreatureFilters() {
    }

    public static final Filter packhunter = Filters.and(Filters.creature,
            Filters.not(Filters.parasite), Icon.SELECTIVE_CREATURE, Filters.landspeedMoreThan(1));

    public static final Filter ferocious = Filters.and(Filters.creature,
            Filters.not(Filters.parasite), Filters.not(packhunter));

    /**
     * The pack of a packhunter: its owner's packhunters at the same site ("a single packhunter at a site is still considered
     * a pack", "Creatures - Packhunters").
     */
    public static Collection<PhysicalCard> packOf(SwccgGame game, PhysicalCard packhunter) {
        return Filters.filterActive(game, null, Filters.and(Filters.owner(packhunter.getOwner()), LegacyCreatureFilters.packhunter,
                Filters.or(Filters.sameCardId(packhunter), Filters.atSameSite(packhunter))));
    }

    /** The creatures with the highest ferocity of a pack: one of them is the lead creature ("if they're all the same, pick one"). */
    public static List<PhysicalCard> leadsOf(SwccgGame game, Collection<PhysicalCard> pack) {
        List<PhysicalCard> leads = new ArrayList<>();
        float highest = 0;
        for (PhysicalCard creature : pack) {
            float ferocity = game.getModifiersQuerying().getFerocity(game.getGameState(), creature, null);
            if (leads.isEmpty() || ferocity > highest) {
                leads.clear();
                highest = ferocity;
            }
            if (ferocity == highest) {
                leads.add(creature);
            }
        }
        return leads;
    }

    /** False for a packhunter that is not (one of) the most ferocious of its pack, in a format with the pack rule. */
    public static boolean mayInitiateAttack(SwccgGame game, PhysicalCard creature) {
        return !game.getFormat().hasPackRule() || !packhunter.accepts(game, creature)
                || leadsOf(game, attackingPackOf(game, creature)).contains(creature);
    }

    /** The pack that attacks with a packhunter. In battle phase a creature attacks once per turn, so one that already has stays out. */
    public static Collection<PhysicalCard> attackingPackOf(SwccgGame game, PhysicalCard packhunter) {
        Collection<PhysicalCard> pack = new ArrayList<>(packOf(game, packhunter));
        if (game.getGameState().getCurrentPhase() == Phase.BATTLE) {
            pack.removeIf(creature -> creature.getCardId() != packhunter.getCardId()
                    && game.getModifiersQuerying().hasParticipatedInBattlePhaseAttackOnNonCreatureThisTurn(creature));
        }
        return pack;
    }
}
