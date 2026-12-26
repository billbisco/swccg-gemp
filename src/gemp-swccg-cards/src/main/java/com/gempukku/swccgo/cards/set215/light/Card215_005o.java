package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 15: Cell 2187 (V)
 * Text state: o (as first published; PC-E1 of 20 April 2022 prints the same words) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee errata sheet (12 December 2022).
 */
public class Card215_005o extends Card215_005 {
    public Card215_005o() {
        super();
        setGameText("If Leia imprisoned, deploy on table. [Set 8] Luke is a spy and stormtrooper. Han, Leia, and Luke are immune to Nevar Yalnal and Put All Sections On Alert. Once per turn, may [download] a Death Star site. Immune to This Is Some Rescue! [Immune to Alter.]");
        setTextState(new TextState("215_5", "Printed",
                "PC card image, 22 June 2021 (same words on PC-E1, 20 April 2022)",
                LocalDate.of(2021, 6, 22), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.canSpot(game, self, SpotOverride.INCLUDE_CAPTIVE, Filters.and(Filters.Leia, Filters.imprisoned));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        Filter set8Luke = Filters.and(Filters.Luke, Icon.VIRTUAL_SET_8);
        Filter hanLeiaLuke = Filters.or(Filters.Han, Filters.Leia, Filters.Luke);

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new KeywordModifier(self, set8Luke, Keyword.SPY));
        modifiers.add(new KeywordModifier(self, set8Luke, Keyword.STORMTROOPER));
        modifiers.add(new ImmuneToTitleModifier(self, hanLeiaLuke, Title.Nevar_Yalnal));
        modifiers.add(new ImmuneToTitleModifier(self, hanLeiaLuke, Title.Put_All_Sections_On_Alert));
        return modifiers;
    }

    static List<TopLevelGameTextAction> downloadDeathStarSite(String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.CELL_2187__DOWNLOAD_DEATH_STAR_SITE;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {
            TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy a Death Star site from Reserve Deck");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.Death_Star_site, true));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return downloadDeathStarSite(playerId, game, self, gameTextSourceCardId);
    }
}
