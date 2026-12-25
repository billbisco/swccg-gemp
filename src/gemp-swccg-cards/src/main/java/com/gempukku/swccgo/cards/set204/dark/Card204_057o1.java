package com.gempukku.swccgo.cards.set204.dark;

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
 * Set: Set 4
 * Text state: 204_57o1 (docs/legacy-versions.md "Text states")
 * <p>
 * F-11D Blaster Rifle with the errata of 16 November 2016: destiny +1 whoever fires it (+2 if fired by a stormtrooper).
 */
public class Card204_057o1 extends Card204_057 {
    public Card204_057o1() {
        setGameText("Deploy on your First Order warrior. May target a character or vehicle for free. Draw destiny. Target hit, and may not be used to satisfy attrition, if destiny +1 (+2 if fired by a stormtrooper) > defense value.");
        setTextState(new TextState("204_57", "PC-E1",
                "Players Committee errata, 16 November 2016; PC card image uploaded by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2016, 11, 16), LocalDate.of(2019, 12, 9)));
    }

    @Override
    protected List<FireWeaponAction> getGameTextFireWeaponActions(String playerId, SwccgGame game, PhysicalCard self, boolean forFree, int extraForceRequired, PhysicalCard sourceCard, boolean repeatedFiring, Filter targetedAsCharacter, Float defenseValueAsCharacter, Filter fireAtTargetFilter, boolean ignorePerAttackOrBattleLimit) {
        FireWeaponActionBuilder actionBuilder = FireWeaponActionBuilder.startBuildPrep(playerId, game, sourceCard, self, forFree, extraForceRequired, repeatedFiring, targetedAsCharacter, defenseValueAsCharacter, fireAtTargetFilter, ignorePerAttackOrBattleLimit)
                .targetForFree(Filters.or(Filters.character, targetedAsCharacter, Filters.vehicle), TargetingReason.TO_BE_HIT).finishBuildPrep();
        if (actionBuilder != null) {

            // Build action using common utility
            FireWeaponAction action = actionBuilder.buildFireWeaponF11DBlasterRifleAction(1);
            return Collections.singletonList(action);
        }
        return null;
    }
}
