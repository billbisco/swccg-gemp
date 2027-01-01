package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.AbstractJediMaster;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.DuringBattleCondition;
import com.gempukku.swccgo.cards.effects.usage.TwicePerGameEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ShuffleReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardsIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.MayFireOneWeaponTwicePerBattleModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotAddBattleDestinyDrawsModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHaveGameTextCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Mace Windu (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Deploy cost 6, forfeit 9; no deploy bonus; also takes Jedi Lightsaber into hand.
 */
public class Card1109_014o extends AbstractJediMaster {
    public Card1109_014o() {
        super(Side.LIGHT, 1, 6, 6, 7, 9, "Mace Windu", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_9, Rarity.V);
        setVirtualSuffix(true);
        setLore("Senior Jedi Council member who maintains rigorous adherence to the Code. Sent Qui-Gon to Naboo to accompany the Queen and learn more about the mysterious 'dark warrior'.");
        setGameText("Mace Windu's game text may not be canceled. Twice per game, may [upload] Blaster Deflection and/or Jedi Lightsaber. Twice per battle, Mace may fire a weapon. Boba Fett may not add battle destiny draws at same location. Immune to attrition.");
        addPersona(Persona.MACE);
        addIcons(Icon.CORUSCANT, Icon.EPISODE_I, Icon.WARRIOR);
        addKeywords(Keyword.JEDI_COUNCIL_MEMBER);
        setTextState(new TextState("1109_14", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }



    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotHaveGameTextCanceledModifier(self));
        modifiers.add(new MayFireOneWeaponTwicePerBattleModifier(self, new DuringBattleCondition(), Filters.weapon));
        modifiers.add(new MayNotAddBattleDestinyDrawsModifier(self, Filters.and(Filters.Boba_Fett, Filters.here(self))));
        modifiers.add(new ImmuneToAttritionModifier(self));
        return modifiers;
    }



    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        // "Twice per game, may [upload] Blaster Deflection and/or Jedi Lightsaber"
        GameTextActionId gameTextActionId = GameTextActionId.EARLIER_VERSION__SEARCH_ONCE_PER_GAME_1;
        if (GameConditions.isTwicePerGame(game, self, gameTextActionId)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Take Blaster Deflection and/or Jedi Lightsaber into hand from Reserve Deck");
            action.appendUsage(
                    new TwicePerGameEffect(action));
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.or(Filters.title(Title.Blaster_Deflection), Filters.title(Title.Jedi_Lightsaber)), false) {
                        @Override
                        protected void cardTakenIntoHand(PhysicalCard card) {
                            String otherTitle = Filters.title(Title.Blaster_Deflection).accepts(game, card) ? Title.Jedi_Lightsaber : Title.Blaster_Deflection;
                            action.insertEffect(
                                    new TakeCardsIntoHandFromReserveDeckEffect(action, playerId, 0, 1, Filters.title(otherTitle), false));
                        }
                    });
            action.appendEffect(
                    new ShuffleReserveDeckEffect(action, playerId));
            actions.add(action);
        }
        return actions;
    }
}
