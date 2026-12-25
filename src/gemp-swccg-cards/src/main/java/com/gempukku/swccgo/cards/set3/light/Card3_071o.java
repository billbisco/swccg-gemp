package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.Statistic;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.FireWeaponAction;
import com.gempukku.swccgo.logic.actions.FireWeaponActionBuilder;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Hoth
 * Title: Anakin's Lightsaber
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Anakin's Lightsaber]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it targets only characters (no creatures), hit if total destiny > ability (FireWeaponActionBuilder.
 * characterDefenseValueIsAbility). "Any Skywalker" is your own (weapons deploy only on your characters).
 */
public class Card3_071o extends Card3_071 {
    public Card3_071o() {
        super();
        setGameText("Deploy on any Skywalker with ability > 3 (for free), and you may then use as follows: Add 1 to Force drain where present. OR Target a character for free. Draw two destiny. Character hit, and its forfeit = 0, if total destiny > ability.");
        setTextState(new TextState("3_71", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<FireWeaponAction> getGameTextFireWeaponActions(String playerId, final SwccgGame game, final PhysicalCard self, boolean forFree, int extraForceRequired, PhysicalCard sourceCard, boolean repeatedFiring, Filter targetedAsCharacter, Float defenseValueAsCharacter, Filter fireAtTargetFilter, boolean ignorePerAttackOrBattleLimit) {
        FireWeaponActionBuilder actionBuilder = FireWeaponActionBuilder.startBuildPrep(playerId, game, sourceCard, self, forFree, extraForceRequired, repeatedFiring, targetedAsCharacter, defenseValueAsCharacter, fireAtTargetFilter, ignorePerAttackOrBattleLimit)
                .targetForFree(Filters.or(Filters.character, targetedAsCharacter), TargetingReason.TO_BE_HIT).finishBuildPrep();
        if (actionBuilder != null) {
            FireWeaponAction action = actionBuilder.characterDefenseValueIsAbility().buildFireWeaponWithHitAction(2, Statistic.DEFENSE_VALUE, true, 0);
            return Collections.singletonList(action);
        }
        return null;
    }
}
