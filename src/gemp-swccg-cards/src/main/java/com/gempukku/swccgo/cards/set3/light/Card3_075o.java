package com.gempukku.swccgo.cards.set3.light;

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
 * Title: Golan Laser Battery
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Golan Laser Battery]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it targets only vehicles and characters (no creatures); a character is hit if destiny +2 > ability
 * (FireWeaponActionBuilder.characterDefenseValueIsAbility). "Cannot be moved" is the rule for artillery weapons.
 */
public class Card3_075o extends Card3_075 {
    public Card3_075o() {
        super();
        setGameText("Deploy on any exterior planet site. Cannot be moved. Your warrior present may target at same or adjacent site using 2 Force. Draw destiny. Vehicle hit if destiny > armor or maneuver. Character hit if destiny +2 > ability.");
        setTextState(new TextState("3_75", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<FireWeaponAction> getGameTextFireWeaponActions(String playerId, final SwccgGame game, final PhysicalCard self, boolean forFree, int extraForceRequired, PhysicalCard sourceCard, boolean repeatedFiring, Filter targetedAsCharacter, Float defenseValueAsCharacter, Filter fireAtTargetFilter, boolean ignorePerAttackOrBattleLimit) {
        FireWeaponActionBuilder actionBuilder = FireWeaponActionBuilder.startBuildPrep(playerId, game, sourceCard, self, forFree, extraForceRequired, repeatedFiring, targetedAsCharacter, defenseValueAsCharacter, fireAtTargetFilter, ignorePerAttackOrBattleLimit)
                .targetAtSameOrAdjacentSiteUsingForce(Filters.or(Filters.character, targetedAsCharacter, Filters.vehicle), 2, TargetingReason.TO_BE_HIT).finishBuildPrep();
        if (actionBuilder != null) {
            FireWeaponAction action = actionBuilder.characterDefenseValueIsAbility().buildFireWeaponByCharacterPresentWithHitAction(1);
            return Collections.singletonList(action);
        }
        return null;
    }
}
