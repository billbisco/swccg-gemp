package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_202_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("yoda", "202_4");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("docks", "12_74");
                    put("forget", "6_64");
                    put("artoo", "2_14");
                }},
                new HashMap<>()
                {{
                    put("emperor", "9_109");
                    put("lightning", "9_136");
                    put("vader", "1_168");
                    put("trooper", "1_194");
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
    public void YodaKeeperOfThePeaceStatsAndKeywordsAreCorrect() {
        /**
         * Title: Yoda, Keeper Of The Peace
         * Side: Light
         * Type: Character
         * Subtype: Jedi Master
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 5
         * Power: 3
         * Ability: 7
         * Landspeed: 1
         * Forfeit: 7
         * Lore: Yoda calls upon the Force often to try and foresee what destiny has in store. Jedi Council member.
         * Game Text: Deploys -1 to Coruscant. At same site, your characters are immune to Force Lightning, and
         *              players may not draw more than one battle destiny (those destiny draws may not be modified or
         *              canceled). Immune to attrition.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("yoda").getBlueprint();

        assertEquals("Yoda, Keeper Of The Peace", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.VIRTUAL_SET_2);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.YODA);
        }});
    }

    @Test
    public void YodaKeeperOfThePeaceDeploysForOneLessToCoruscant() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var docks = scn.GetLSCard("docks");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLSHand(yoda);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(yoda);
        scn.LSChooseCard(docks);
        scn.PassAllResponses();
        assertAtLocation(docks, yoda);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void YodaKeeperOfThePeaceDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(yoda);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(yoda);
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();
        assertEquals(force - 5, scn.GetLSForcePileCount());
    }

    @Test
    public void YodaKeeperOfThePeaceIsImmuneToAttrition() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), yoda, rebel);
        assertEquals(Float.MAX_VALUE, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), yoda), scn.epsilon);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), rebel), scn.epsilon);
    }

    @Test
    public void YodaKeeperOfThePeaceMakesYourCharactersAtSameSiteImmuneToForceLightning() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var emperor = scn.GetDSCard("emperor");
        var lightning = scn.GetDSCard("lightning");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, yoda, luke, emperor);
        scn.MoveCardsToDSHand(lightning);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        //test1: no character of yours may be targeted
        assertFalse(scn.DSCardPlayAvailable(lightning));
        //test2: without Yoda
        scn.MoveCardsToLSHand(yoda);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(lightning));
    }

    @Test
    public void YodaKeeperOfThePeaceDoesNotProtectOpponentsCharactersFromForceLightning() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var emperor = scn.GetDSCard("emperor");
        var lightning = scn.GetDSCard("lightning");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, yoda, luke, emperor, trooper);
        scn.MoveCardsToDSHand(lightning);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(lightning);
        assertTrue(scn.DSHasCardChoiceAvailable(trooper));
        assertFalse(scn.DSHasCardChoiceAvailable(luke));
    }

    @Test
    public void YodaKeeperOfThePeaceLimitsBothPlayersToOneBattleDestinyWhichMayNotBeModified() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var emperor = scn.GetDSCard("emperor");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, yoda, luke, vader, emperor);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyLimit());
        assertEquals(1, scn.GetLSBattleDestinyLimit());
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(2);
        scn.SkipToDamageSegment(true);
        //the Vader in this battle would add 1 to each battle destiny draw
        assertEquals(3, scn.GetDSTotalDestiny());
        assertEquals(2, scn.GetLSTotalDestiny());
    }

    @Test
    public void YodaKeeperOfThePeaceStopsBattleDestinyFromBeingCanceled() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var artoo = scn.GetLSCard("artoo");
        var forget = scn.GetLSCard("forget");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, yoda, artoo, vader);
        scn.MoveCardsToLSHand(forget);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertFalse(scn.LSCardPlayAvailable(forget, "Cancel"));
    }
}
