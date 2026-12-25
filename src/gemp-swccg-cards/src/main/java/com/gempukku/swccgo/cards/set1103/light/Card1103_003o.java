package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.ReleaseCaptiveEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ForceRetrievalModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Cell 2187 (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * R2-D2 deploys for -2, not for free, and you retrieve no Force the turn Leia is released. May be canceled, except by Alter and This Is Some Rescue!.
 */
public class Card1103_003o extends Card1103_003 {
    public Card1103_003o() {
        super();
        setGameText("Deploy on table. Once per game, may [download] spy Artoo (deploy -2). During your control phase, if Artoo at same site as a captive Leia, may use 1 Force to release her (you retrieve no Force this turn). While Sometimes I Amaze Even Myself on table, Battle Order is suspended where Leia is present. (Immune to This Is Some Rescue.)[Immune to Alter]");
        setTextState(new TextState("1103_3", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ImmuneToTitleModifier(self, self, "This Is Some Rescue!"));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();

        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__CELL_2187_V__DEPLOY_R2D2;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId, Persona.R2D2)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy spy R2-D2");
            action.setActionMsg("Deploy spy R2-D2 from Reserve Deck");
            action.appendUsage(
                    new OncePerGameEffect(action));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.and(Filters.spy, Persona.R2D2), -2, true));

            actions.add(action);
        }

        if (GameConditions.isDuringYourPhase(game, playerId, Phase.CONTROL)
            && GameConditions.canTarget(game, self, SpotOverride.INCLUDE_CAPTIVE, TargetingReason.TO_BE_RELEASED, Filters.and(Filters.Leia, Filters.captive, Filters.at(Filters.sameSiteAs(self, Filters.R2D2))))
            && GameConditions.canUseForce(game, playerId, 1)) {

            PhysicalCard leia = Filters.findFirstActive(game, self, SpotOverride.INCLUDE_CAPTIVE, TargetingReason.TO_BE_RELEASED, Filters.and(Filters.Leia, Filters.captive, Filters.at(Filters.sameSiteAs(self, Filters.R2D2))));

            if (leia != null) {
                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
                action.setText("Release "+ GameUtils.getFullName(leia));
                action.setActionMsg("Release " + GameUtils.getCardLink(leia));
                action.appendCost(
                        new UseForceEffect(action, playerId, 1));
                action.appendEffect(
                        new ReleaseCaptiveEffect(action, leia));
                action.appendEffect(
                        new AddUntilEndOfTurnModifierEffect(action,
                                new ForceRetrievalModifier(self, -60, playerId), "Causes " + playerId + " to not retrieve Force"));
                actions.add(action);
            }
        }

        return actions;
    }
}
