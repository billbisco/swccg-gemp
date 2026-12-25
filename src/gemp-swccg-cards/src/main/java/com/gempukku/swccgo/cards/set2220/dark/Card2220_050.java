package com.gempukku.swccgo.cards.set2220.dark;

import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.effects.ModifyTotalWeaponDestinyEffect;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.set1220.dark.Card1220_050;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.effects.PlaceCardInLostPileFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 2
 * Type: Effect
 * Title: Vader's Bounty
 *
 * Original version of 1220_50 (Virtual Block 2 release sheet, Dec 2009, card #50): the Lost Pile clause is not limited
 * to battles where Boba Fett is with Vader. Played as the Virtual Set 6 card with this text (1106_48): at any time,
 * Boba Fett's total weapon destiny is +3 for the rest of the turn.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2220_050 extends AbstractNormalEffect {
    public Card2220_050() {
        this(ExpansionSet.VIRTUAL_BLOCK_2);
        setLegacyVersion(new LegacyVersion("1220_50", "",
                "Virtual Block 2 release sheet (2009-12-07), card #50; superseded by the PC forum errata (2010-12-08)", LocalDate.of(2009, 12, 7), LocalDate.of(2010, 12, 8)));
    }

    /** For the other printings of this card. */
    protected Card2220_050(ExpansionSet expansionSet) {
        super(Side.DARK, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Vaders_Bounty, Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("'We would be honored if you would join us.'");
        setGameText("Deploy on table. During battle, while non-[Reflections 3] Boba Fett with Vader, neither may be excluded or lost until the damage segment. Slave I is destiny +2 when drawn for weapon or battle destiny. May place this Effect in Lost Pile to make Boba Fett's total weapon destiny +3.");
        addKeyword(Keyword.BOUNTY);
        addIcons(Icon.CLOUD_CITY);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DestinyWhenDrawnForWeaponDestinyModifier(self, Filters.Slave_I, 2));
        modifiers.add(new DestinyWhenDrawnForBattleDestinyModifier(self, Filters.Slave_I, 2));
        modifiers.addAll(Card1220_050.bobaAndVaderStayInBattle(self));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // One total weapon destiny, so it is used while Boba Fett's weapon destiny is being drawn
        if (TriggerConditions.isAboutToCompleteWeaponDestinyDraw(game, effectResult)
                && GameConditions.isDuringWeaponFiringAtTarget(game, Filters.weaponBeingFiredBy(Filters.Boba_Fett), Filters.any)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Place in Lost Pile to add 3 to Boba Fett's total weapon destiny");
            action.appendCost(
                    new PlaceCardInLostPileFromTableEffect(action, self));
            action.appendEffect(
                    new ModifyTotalWeaponDestinyEffect(action, 3));
            return Collections.singletonList(action);
        }
        return null;
    }
}
