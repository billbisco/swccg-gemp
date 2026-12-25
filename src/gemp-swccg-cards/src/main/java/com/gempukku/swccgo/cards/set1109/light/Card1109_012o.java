package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.Statistic;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.FireWeaponAction;
import com.gempukku.swccgo.logic.actions.FireWeaponActionBuilder;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Jedi Lightsaber (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * On any Jedi Master; droids are lost; the Dark Side game text of Jedi Council Chamber is ignored.
 */
public class Card1109_012o extends Card1109_012 {
    public Card1109_012o() {
        super();
        setGameText("Deploy on a Jedi Master (considered a \"matching weapon\"). May cumulatively add 1 to Force drain where present. Jedi Council Chamber Dark Side game text is ignored. May target a character or creature for free. Draw 2 destiny (3 if on Yoda and defending). Target hit (lost if a droid) and forfeit = 0, if total destiny > defense value.");
        setTextState(new TextState("1109_12", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), Filters.Jedi_Master);
    }

    @Override
    protected Filter getGameTextValidToUseWeaponFilter(final SwccgGame game, final PhysicalCard self) {
        return Filters.Jedi_Master;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new CancelsGameTextOnSideOfLocationModifier(self, Filters.title(Title.Jedi_Council_Chamber), game.getOpponent(self.getOwner())));
        return modifiers;
    }

    @Override
    protected List<FireWeaponAction> getGameTextFireWeaponActions(String playerId, final SwccgGame game, final PhysicalCard self, boolean forFree, int extraForceRequired, PhysicalCard sourceCard, boolean repeatedFiring, Filter targetedAsCharacter, Float defenseValueAsCharacter, Filter fireAtTargetFilter, boolean ignorePerAttackOrBattleLimit) {
        List<FireWeaponAction> actions = new LinkedList<FireWeaponAction>();
        int numDestiny = GameConditions.isDuringBattleInitiatedBy(game, game.getOpponent(playerId)) && Filters.Yoda.accepts(game, self.getAttachedTo()) ? 3 : 2;
        // "Target hit (lost if a droid) and forfeit = 0"
        FireWeaponActionBuilder hit = FireWeaponActionBuilder.startBuildPrep(playerId, game, sourceCard, self, forFree, extraForceRequired, repeatedFiring, targetedAsCharacter, defenseValueAsCharacter, fireAtTargetFilter, ignorePerAttackOrBattleLimit)
                .targetForFree(Filters.and(Filters.or(Filters.character, targetedAsCharacter, Filters.creature), Filters.not(Filters.droid)), TargetingReason.TO_BE_HIT).finishBuildPrep();
        if (hit != null)
            actions.add(hit.buildFireWeaponWithHitAction(numDestiny, Statistic.DEFENSE_VALUE, true, 0));
        FireWeaponActionBuilder lost = FireWeaponActionBuilder.startBuildPrep(playerId, game, sourceCard, self, forFree, extraForceRequired, repeatedFiring, targetedAsCharacter, defenseValueAsCharacter, fireAtTargetFilter, ignorePerAttackOrBattleLimit)
                .targetForFree(Filters.droid, TargetingReason.TO_BE_LOST).finishBuildPrep();
        if (lost != null) {
            FireWeaponAction action = lost.buildFireWeaponLostAction(numDestiny, Statistic.DEFENSE_VALUE);
            action.setText("Fire at droid");
            actions.add(action);
        }
        return actions;
    }
}
