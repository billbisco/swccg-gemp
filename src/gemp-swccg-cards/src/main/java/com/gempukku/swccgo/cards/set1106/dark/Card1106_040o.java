package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.LegacyLadyValarian;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeAttackedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Jabba's Influence (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Bounty hunters are power +2, the alien may deploy every turn, and your aliens at Jabba's Palace sites may not be attacked.
 * Superseded by the Players Committee "Current Rulings/Errata" thread (9 November 2005).
 */
public class Card1106_040o extends Card1106_040 {
    public Card1106_040o() {
        super();
        setGameText("Deploy on table. Your gangsters are information brokers. Your aliens at Jabba's Palace sites are immune to creature attacks. Your bounty hunters (except Fett) are power +2. While Xizor on table, Scum And Villainy ignores Emperor Palpatine. If Jabba at Audience Chamber, once per turn may [download] any non-bounty hunter alien. [Immune to Alter]");
        setTextState(new TextState("1106_40", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2005, 11, 9)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotBeAttackedModifier(self, Filters.and(Filters.your(self), Filters.alien, Filters.at(Filters.Jabbas_Palace_site))));
        modifiers.add(new KeywordModifier(self, Filters.and(Filters.your(self), Filters.gangster), Keyword.INFORMATION_BROKER));
        modifiers.add(new PowerModifier(self, Filters.and(Filters.your(self), Filters.bounty_hunter, Filters.not(Filters.Boba_Fett)), 2));
        modifiers.add(new ModifyGameTextModifier(self, Filters.Scum_And_Villainy, new OnTableCondition(self, Filters.Xizor),
                ModifyGameTextType.LEGACY__SCUM_AND_VILLAINY__IGNORES_EMPEROR));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__JABBAS_INFLUENCE_V__DEPLOY_ALIEN;

        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canSpot(game, self, Filters.and(LegacyLadyValarian.jabba(self), Filters.at(Filters.Audience_Chamber)))
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy non-bounty hunter alien");
            action.setActionMsg("Deploy a non-bounty hunter alien on table from Reserve Deck");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.and(Filters.alien, Filters.not(Filters.bounty_hunter)), true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
