package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.cards.AbstractSite;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.CommuningCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotForceDrainAtLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 16
 * Type: Location
 * Subtype: Site
 * Title: Coruscant: Jedi Temple Meditation Room
 * Text state: o, as first published (3 September 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * The download has no once-per-turn limit, and "no Force drains here" is the Dark Side text (so it goes when that side's text is canceled).
 */
public class Card216_025o extends AbstractSite {
    public Card216_025o() {
        super(Side.LIGHT, "Coruscant: Jedi Temple Meditation Room", Title.Coruscant, Uniqueness.UNIQUE, ExpansionSet.SET_16, Rarity.V);
        setLocationDarkSideGameText("While Qui-Gon 'communing,' no Force drains here.");
        setLocationLightSideGameText("If Qui-Gon 'communing,' may [download] Theed Palace Generator.");
        addIcon(Icon.LIGHT_FORCE, 2);
        addIcons(Icon.INTERIOR_SITE, Icon.PLANET, Icon.EPISODE_I, Icon.VIRTUAL_SET_16);
        setTextState(new TextState("216_25", "Printed",
                "PC card image, 3 September 2021 (Virtual Set 16)",
                LocalDate.of(2021, 9, 3), LocalDate.of(2022, 4, 21)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextLightSideTopLevelActions(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.CORUSCANT_JEDI_TEMPLE_MEDITATION_ROOM__DOWNLOAD_THEED_PALACE_GENERATOR;
        if (game.getModifiersQuerying().isCommuning(game.getGameState(), Filters.QuiGon)
                && GameConditions.canDeployCardFromReserveDeck(game, playerOnLightSideOfLocation, self, gameTextActionId, Title.Theed_Palace_Generator)) {
            TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerOnLightSideOfLocation, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Theed Palace Generator from Reserve Deck");
            action.appendEffect(new DeployCardFromReserveDeckEffect(action, Filters.Theed_Palace_Generator, true));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayNotForceDrainAtLocationModifier(self, new CommuningCondition(Filters.QuiGon)));
        return modifiers;
    }
}
