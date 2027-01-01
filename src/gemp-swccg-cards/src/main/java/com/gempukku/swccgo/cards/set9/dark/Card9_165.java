package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.cards.AbstractStarfighter;
import com.gempukku.swccgo.cards.conditions.DuringBattleWithParticipantCondition;
import com.gempukku.swccgo.cards.conditions.HasPilotingCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployWithPilotOrDriverAsReactForFreeModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployWithPilotOrDriverAsReactToTargetModifier;

import java.util.LinkedList;
import java.util.List;


/**
 * Set: Death Star II
 * Type: Starship
 * Subtype: Starfighter
 * Title: Saber 4
 */
public class Card9_165 extends AbstractStarfighter {
    public Card9_165() {
        super(Side.DARK, 3, 2, 3, null, 4, null, 3, "Saber 4", Uniqueness.UNIQUE, ExpansionSet.DEATH_STAR_II, Rarity.U);
        setLore("TIE interceptor often assigned to fly in a reserve position during battle. The bloodstripe of the 181st denotes the 10 kills scored by DS-181-4.");
        setGameText("May deploy with a pilot as a 'react' to a battle where you have a TIE (for free if TIE is in Saber Squadron). May add 1 pilot. Immune to attrition < 4 when DS-181-4 piloting.");
        addIcons(Icon.DEATH_STAR_II);
        addKeywords(Keyword.SABER_SQUADRON, Keyword.NO_HYPERDRIVE);
        addModelType(ModelType.TIE_INTERCEPTOR);
        setPilotCapacity(1);
        setMatchingPilotFilter(Filters.DS_181_4);
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        Condition yourTieDefendingBattle = new DuringBattleWithParticipantCondition(Filters.and(Filters.your(self), Filters.TIE, reactToBattleTIEFilter()));
        Condition yourSaberSquadronTieDefendingBattle = new DuringBattleWithParticipantCondition(Filters.and(Filters.your(self), Filters.TIE, Filters.Saber_Squadron, reactToBattleTIEFilter()));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayDeployWithPilotOrDriverAsReactToTargetModifier(self, new AndCondition(yourTieDefendingBattle, new NotCondition(yourSaberSquadronTieDefendingBattle)),
                Filters.pilot, Filters.any, 0));
        modifiers.add(new MayDeployWithPilotOrDriverAsReactForFreeModifier(self, yourSaberSquadronTieDefendingBattle, Filters.pilot));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, new HasPilotingCondition(self, Filters.DS_181_4), 4));
        return modifiers;
    }

    /**
     * PC errata (Advanced Rulebook 2023 Appendix A): a 'react' to "a battle where you have a TIE" (printed: "a battle
     * initiated against a TIE", i.e. your TIE defending).
     */
    protected Filter reactToBattleTIEFilter() {
        return Filters.participatingInBattle;
    }
}
