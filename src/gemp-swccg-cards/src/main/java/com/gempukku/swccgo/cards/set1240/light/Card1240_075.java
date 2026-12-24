package com.gempukku.swccgo.cards.set1240.light;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.MayRetrieveForceWithCardOnlyOncePerTurnModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 4
 * Type: Character
 * Subtype: Alien
 * Title: Talon Karrde (V)
 */
public class Card1240_075 extends AbstractAlien {
    public Card1240_075() {
        this(ExpansionSet.VIRTUAL_BLOCK_4);
    }

    /** For the Original Virtual printing, which prints the same text. */
    protected Card1240_075(ExpansionSet expansionSet) {
        super(Side.LIGHT, 3, 3, 2, 3, 4, "Talon Karrde", Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("Smuggler and information broker. Operates intelligence network. Pragmatic businessman. Strong sense of personal honor. Bounty placed on his head by Grand Admiral Thrawn.");
        setGameText("Adds 2 to power of anything he pilots. If your [Virtual Block 4] objective on table: aliens are forfeit +2 at Rebel Cell sites; Yerka Mig may deploy on a Rebel Cell site, ignores Jedi, is immune to Alter, and for remainder of game, you retrieve Force with it only once per turn.");
        addIcons(Icon.REFLECTIONS_II, Icon.PILOT);
        addKeywords(Keyword.SMUGGLER, Keyword.INFORMATION_BROKER);
    }

    /** Your objective that turns on the rest of the game text. */
    protected Filter yourObjective(PhysicalCard self) {
        return Filters.and(Filters.your(self), Filters.Objective, Icon.LEGACY_BLOCK_4);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition objectiveOnTable = new OnTableCondition(self, yourObjective(self));
        Filter yerka = Filters.title(Title.Yerka_Mig);
        Filter aliensAtRebelCell = Filters.and(Filters.alien, Filters.at(Filters.titleContains("Rebel Cell")));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2));
        modifiers.add(new ForfeitModifier(self, aliensAtRebelCell, objectiveOnTable, 2));
        modifiers.add(new MayDeployToTargetModifier(self, yerka, objectiveOnTable, Filters.and(Filters.site, Filters.titleContains("Rebel Cell"))) {
        });
        modifiers.add(new ModifyGameTextModifier(self, yerka, objectiveOnTable, ModifyGameTextType.LEGACY__YERKA_MIG__IGNORES_JEDI));
        modifiers.add(new ImmuneToTitleModifier(self, yerka, objectiveOnTable, Title.Alter));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // The retrieval limit is for the remainder of the game, even if Talon or the objective leaves table
        if (!GameConditions.cardHasWhileInPlayDataSet(self)
                && TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canSpot(game, self, yourObjective(self))) {
            self.setWhileInPlayData(new WhileInPlayData());
            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.skipInitialMessageAndAnimation();
            action.appendEffect(
                    new AddUntilEndOfGameModifierEffect(action,
                            new MayRetrieveForceWithCardOnlyOncePerTurnModifier(self, Filters.and(Filters.your(self), Filters.title(Title.Yerka_Mig)), null),
                            "Limits Force retrieval with Yerka Mig to once per turn"));
            return Collections.singletonList(action);
        }
        return null;
    }
}
