package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("kenobi", "226_24");
                    put("blow", "5_49");
                    put("help", "1_86");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                    put("maul", "11_54");
                    put("sidious", "14_78");
                    put("trooper", "1_194");
                    put("beaten", "5_163");
                    put("saber", "1_324");
                    put("tusken", "1_196");
                    put("motti", "1_179");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ObiWanKenobiJediInExileStatsAndKeywordsAreCorrect() {
        /**
         * Title: Obi-Wan Kenobi, Jedi In Exile
         * Side: Light
         * Type: Character
         * Subtype: Rebel
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 8
         * Power: 6
         * Ability: 6
         * Landspeed: 1
         * Forfeit: 8
         * Icons: Pilot Warrior
         * Lore: Jedi survivor.
         * Game Text: Adds one battle destiny with Maul, Sidious, or Vader. Opponent's characters here are power and
         *              forfeit -1. Once per game, may ▲ (or retrieve into hand) Glancing Blow or Help Me Obi-Wan
         *              Kenobi. Immune to You Are Beaten and attrition < 6.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("kenobi").getBlueprint();

        assertEquals("Obi-Wan Kenobi, Jedi In Exile", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_SURVIVOR);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.OBIWAN);
        }});
    }

    @Test
    public void ObiWanKenobiJediInExileMakesOpponentsCharactersHerePowerAndForfeitMinusOne() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var tusken = scn.GetDSCard("tusken");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, kenobi, rebel, trooper);
        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), tusken);
        assertEquals(0, scn.GetPower(trooper));
        assertEquals(1, scn.GetForfeit(trooper));
        assertEquals(1, scn.GetPower(tusken));
        assertEquals(1, scn.GetForfeit(tusken));
        assertEquals(1, scn.GetPower(rebel));
        assertEquals(2, scn.GetForfeit(rebel));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), kenobi), scn.epsilon);
    }

    @Test
    public void ObiWanKenobiJediInExileAddsBattleDestinyWithVader() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        assertEquals(2, BattleDestiniesWith(scn, vader));
    }

    @Test
    public void ObiWanKenobiJediInExileAddsBattleDestinyWithMaul() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();

        assertEquals(2, BattleDestiniesWith(scn, maul));
    }

    @Test
    public void ObiWanKenobiJediInExileAddsBattleDestinyWithSidious() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var sidious = scn.GetDSCard("sidious");

        scn.StartGame();

        assertEquals(2, BattleDestiniesWith(scn, sidious));
    }

    @Test
    public void ObiWanKenobiJediInExileDoesNotAddBattleDestinyWithAnotherCharacter() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();

        assertEquals(1, BattleDestiniesWith(scn, motti));
    }

    private int BattleDestiniesWith(VirtualTableScenario scn, PhysicalCardImpl enemy) {
        var marketplace = scn.GetDSCard("starting-location");
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("kenobi"), enemy);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void ObiWanKenobiJediInExileTakesGlancingBlowIntoHandOncePerGame() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var blow = scn.GetLSCard("blow");
        var help = scn.GetLSCard("help");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), kenobi);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(blow);
        scn.MoveCardsToTopOfOwnLostPile(help);
        scn.LSUseCardAction(kenobi, "Take card into hand");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(blow);
        scn.PassAllResponses();
        assertInHand(blow);
        //the retrieval is the same once per game action
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(kenobi));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(kenobi));
    }

    @Test
    public void ObiWanKenobiJediInExileRetrievesHelpMeObiWanKenobiIntoHand() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var help = scn.GetLSCard("help");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), kenobi);
        scn.MoveCardsToTopOfOwnLostPile(help, rebel);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(kenobi, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(help);
        scn.PassAllResponses();
        assertInHand(help);
        assertInZone(Zone.LOST_PILE, rebel);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(kenobi));
    }

    @Test
    public void ObiWanKenobiJediInExileIsImmuneToYouAreBeaten() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var beaten = scn.GetDSCard("beaten");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, kenobi, luke, vader);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(beaten);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(beaten, "Prevent");
        assertTrue(scn.DSHasCardChoiceAvailable(luke));
        assertFalse(scn.DSHasCardChoiceAvailable(kenobi));
    }
}
