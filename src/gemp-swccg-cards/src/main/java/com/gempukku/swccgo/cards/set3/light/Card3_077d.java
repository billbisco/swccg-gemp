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
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Hoth
 * Title: Medium Repeating Blaster Cannon
 * Text state: d (Decipher's errata, Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Medium Repeating Blaster Cannon (Decipher Errata 1998)]]; superseded by the Decipher Glossary Supplement errata (29 January 2002).
 * It targets "up to two characters or two creatures", not one character and one creature together (the Supplement: "up to two
 * characters or creatures").
 */
public class Card3_077d extends Card3_077 {
    public Card3_077d() {
        super();
        setGameText("Deploy on a site. May be moved by two warriors for 1 additional Force. Your warrior present may target up to two characters or two creatures at same or adjacent site using 2 Force. Draw two destiny. Target(s) hit if total destiny > total defense value.");
        setTextState(new TextState("3_77", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    public List<FireWeaponAction> getGameTextFireWeaponActions(String playerId, final SwccgGame game, final PhysicalCard self, boolean forFree, int extraForceRequired, PhysicalCard sourceCard, boolean repeatedFiring, Filter targetedAsCharacter, Float defenseValueAsCharacter, Filter fireAtTargetFilter, boolean ignorePerAttackOrBattleLimit) {
        Filter character = Filters.or(Filters.character, targetedAsCharacter);
        List<FireWeaponAction> actions = new LinkedList<FireWeaponAction>();
        for (int numTargets = 1; numTargets <= 2; ++numTargets) {
            // One target: a character or a creature; two targets: two characters, or two creatures
            for (Filter targets : numTargets == 1 ? Collections.singletonList(Filters.or(character, Filters.creature)) : Arrays.asList(character, Filters.creature)) {
                FireWeaponActionBuilder actionBuilder = FireWeaponActionBuilder.startBuildPrep(playerId, game, sourceCard, self, forFree, extraForceRequired, repeatedFiring, targetedAsCharacter, defenseValueAsCharacter, fireAtTargetFilter, ignorePerAttackOrBattleLimit)
                        .targetAtSameOrAdjacentSiteUsingForce(numTargets, targets, 2, TargetingReason.TO_BE_HIT).finishBuildPrep();
                if (actionBuilder != null) {
                    actions.add(actionBuilder.buildFireWeaponByCharacterPresentWithHitAction(2));
                }
            }
        }
        return actions;
    }
}
