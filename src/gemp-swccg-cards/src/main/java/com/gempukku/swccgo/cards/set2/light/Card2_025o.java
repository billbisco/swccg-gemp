package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelBattleEffect;
import com.gempukku.swccgo.cards.effects.UseDeviceEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.DeionizeStarshipEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Fire Extinguisher
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Fire Extinguisher]] and its image (ANH-L-fireextinguisher-decipher-archive.gif); superseded by the Players Committee errata (upper bound: Advanced Rulebook 2023 Appendix A, 30 July 2023).
 * As printed, it cancels Lateral Damage and the effects of an ion cannon on the starship it is aboard (the errata makes that starship immune, so neither may target it), and with R2-D2 it may cancel a battle where present at any time, not only one just initiated.
 * Otherwise this state plays as the bare card (Card2_025).
 */
public class Card2_025o extends Card2_025 {
    public Card2_025o() {
        super();
        setLore("Among the various special devices on droids like R2 units are gas-based fire extinguishers. Effective against electrical fires and can cause confusion during battles.");
        setGameText("Deploy on any astromech droid. Cancels Lateral Damage, an exploding Program Trap or the effects of an Ion Cannon where present. Also, if deployed on R2-D2, may cancel a battle where present at a site, after which extinguisher is lost.");
        setTextState(new TextState("2_25", "Printed", "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2023, 7, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        // Printed text: no immunity; Lateral Damage and the effects of an ion cannon are canceled.
        return new LinkedList<Modifier>();
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        List<RequiredGameTextTriggerAction> programTrapActions = super.getGameTextRequiredAfterTriggers(game, effectResult, self, gameTextSourceCardId);
        if (programTrapActions != null) {
            actions.addAll(programTrapActions);
        }

        // Check condition(s)
        if (TriggerConditions.isTableChanged(game, effectResult)) {
            PhysicalCard starship = Filters.findFirstActive(game, self, Filters.and(Filters.starship, Filters.hasAboard(self)));
            if (starship != null) {
                Filter lateralDamage = Filters.and(Filters.Lateral_Damage, Filters.cardOnTableTargeting(starship));
                if (GameConditions.canTargetToCancel(game, self, lateralDamage)) {
                    RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
                    action.setSingletonTrigger(true);
                    // Build action using common utility
                    CancelCardActionBuilder.buildCancelCardAction(action, lateralDamage, Title.Lateral_Damage);
                    actions.add(action);
                }
                if (Filters.or(Filters.starship_defense_ionized, Filters.starship_hyperspeed_ionized, Filters.starship_power_ionized).accepts(game, starship)) {
                    RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
                    action.setSingletonTrigger(true);
                    action.setText("Cancel effects of ion cannon");
                    action.setActionMsg("Cancel the effects of an ion cannon on " + GameUtils.getCardLink(starship));
                    // Perform result(s)
                    action.appendEffect(
                            new DeionizeStarshipEffect(action, starship, true, true, true));
                    actions.add(action);
                }
            }
        }
        return actions;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (GameConditions.isDuringBattleAt(game, Filters.and(Filters.site, Filters.wherePresent(self)))
                && GameConditions.isAttachedTo(game, self, Filters.R2D2)
                && GameConditions.canUseDevice(game, self)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
            action.setText("Cancel battle");
            // Update usage limit(s)
            action.appendUsage(
                    new UseDeviceEffect(action, self));
            // Perform result(s)
            action.appendEffect(
                    new CancelBattleEffect(action));
            action.appendEffect(
                    new LoseCardFromTableEffect(action, self));
            return Collections.singletonList(action);
        }
        return null;
    }
}
