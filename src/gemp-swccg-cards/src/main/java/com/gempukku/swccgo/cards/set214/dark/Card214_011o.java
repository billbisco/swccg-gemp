package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OnCondition;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardsFromTableEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.AttritionModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 14
 * Type: Effect
 * Title: The Dead Speak!
 * Text state: o, as first published (18 March 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * Downloads Sith Throne instead of a battleground system, names Pryde instead of Snoke, and makes your [Episode I] characters lost.
 */
public class Card214_011o extends Card214_011 {
    public Card214_011o() {
        super();
        setGameText("If I Will Finish What You Started on table, deploy on table. May [download] Sith Throne. While [Episode VII] Emperor on Exegol, attrition against opponent is +2 at same location as Kylo, Pryde, or Rey. Your [Episode I] characters are lost. [Immune to Alter.]");
        setTextState(new TextState("214_11", "Printed",
                "PC card image, 18 March 2021 (Virtual Set 14)",
                LocalDate.of(2021, 3, 18), LocalDate.of(2021, 6, 22)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new AttritionModifier(self, Filters.sameLocationAs(self, Filters.or(Filters.Kylo, Filters.Pryde, Filters.Rey)), new OnCondition(self, Filters.and(Filters.icon(Icon.EPISODE_VII), Filters.Emperor), Title.Exegol), 2, game.getOpponent(self.getOwner())));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.THE_DEAD_SPEAK__DOWNLOAD_SITH_THRONE;

        // Check condition(s)
        if (GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId, Title.Exegol_Sith_Throne)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Sith Throne from Reserve Deck");
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.title(Title.Exegol_Sith_Throne), true));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isTableChanged(game, effectResult)) {
            Collection<PhysicalCard> episodeICharacters = Filters.filterActive(game, self, Filters.and(Filters.your(self), Icon.EPISODE_I, Filters.character));
            if (!episodeICharacters.isEmpty()) {

                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setSingletonTrigger(true);
                action.setText("Make your [Episode I] characters lost");
                action.setActionMsg("Make " + GameUtils.getAppendedNames(episodeICharacters) + " lost");
                // Perform result(s)
                action.appendEffect(
                        new LoseCardsFromTableEffect(action, episodeICharacters));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
