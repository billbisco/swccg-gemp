package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("utinni", "219_46");
                    put("aved", "6_5");
                    put("thedit", "7_45");
                    put("jawa", "1_12");
                    put("jawa2", "1_12");
                    put("jawa3", "1_12");
                    put("crawler", "1_150");
                    put("driver", "1_28");
                    put("tube", "2_26");
                    put("docks", "7_125");
                    put("desert", "7_119");
                    put("uutkik", "7_49");
                    put("rebel", "1_28");
                    put("loading", "2_66");
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("dsjawa", "1_182");
                    put("dsjawa2", "1_182");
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
    public void UtinniStatsAndKeywordsAreCorrect() {
        /**
         * Title: Utinni!
         * Side: Light
         * Type: Interrupt
         * Subtype: Used Interrupt
         * Uniqueness: Unrestricted
         * Destiny: 4
         * Lore: Jawa trade language word for “Come here!” Jawas work communally and scavenge for equipment.
         * Game Text: Deploy or move a Jawa as a ‘react’ (for -1 Force). OR If a battle was just initiated where you
         *              have three Jawas, choose: Use a magnetic suction tube. OR Each of your Jawas and sandcrawlers
         *              there are power and forfeit +1 and immune to attrition for remainder of turn.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("utinni").getBlueprint();

        assertEquals("Utinni!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void UtinniDeploysJawaAsReactToBattleForOneLessForce() {
        var scn = GetScenario();

        var utinni = scn.GetLSCard("utinni");
        var aved = scn.GetLSCard("aved");
        var uutkik = scn.GetLSCard("uutkik");
        var jawa = scn.GetLSCard("jawa");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(utinni, aved);
        scn.MoveCardsToLocation(marketplace, uutkik, trooper);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(marketplace);
        scn.LSPlayCard(utinni, "Deploy");
        scn.PassResponses("Utinni");
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(aved));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, utinni);
    }

    @Test
    public void UtinniDeploysJawaAsReactToForceDrain() {
        var scn = GetScenario();

        var utinni = scn.GetLSCard("utinni");
        var aved = scn.GetLSCard("aved");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(utinni, aved);
        scn.MoveCardsToLocation(marketplace, trooper);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.DSForceDrainAt(marketplace);
        scn.LSPlayCard(utinni, "Deploy");
        scn.PassResponses("Utinni");
        scn.PassAllResponses();
        assertAtLocation(marketplace, aved);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void UtinniDoesNotReactToOwnBattle() {
        var scn = GetScenario();

        var utinni = scn.GetLSCard("utinni");
        var aved = scn.GetLSCard("aved");
        var uutkik = scn.GetLSCard("uutkik");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(utinni, aved);
        scn.MoveCardsToLocation(marketplace, uutkik, trooper);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        assertFalse(scn.LSCardPlayAvailable(utinni));
    }

    @Test
    public void UtinniDoesNotDeployJawaAsReactWithoutEnoughForce() {
        var scn = GetScenario();

        var utinni = scn.GetLSCard("utinni");
        var aved = scn.GetLSCard("aved");
        var uutkik = scn.GetLSCard("uutkik");
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var jawa3 = scn.GetLSCard("jawa3");
        var thedit = scn.GetLSCard("thedit");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        //only Aved Luun could deploy
        scn.MoveOutOfPlay(jawa);
        scn.MoveOutOfPlay(jawa2);
        scn.MoveOutOfPlay(jawa3);
        scn.MoveOutOfPlay(thedit);
        scn.MoveCardsToLSHand(utinni, aved);
        scn.MoveCardsToLocation(marketplace, uutkik, trooper);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(1);
        scn.DSInitiateBattle(marketplace);
        assertFalse(scn.LSAnyDecisionsAvailable());
    }

    @Test
    public void UtinniMovesJawaAsReactForOneLessForce() {
        var scn = GetScenario();

        var utinni = scn.GetLSCard("utinni");
        var aved = scn.GetLSCard("aved");
        var uutkik = scn.GetLSCard("uutkik");
        var docks = scn.GetLSCard("docks");
        var desert = scn.GetLSCard("desert");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLSHand(utinni);
        scn.MoveCardsToLocation(docks, uutkik, trooper);
        scn.MoveCardsToLocation(desert, aved, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(0);
        scn.DSInitiateBattle(docks);
        scn.LSPlayCard(utinni, "Move");
        assertTrue(scn.LSHasCardChoiceAvailable(aved));
        assertFalse(scn.LSHasCardChoiceAvailable(rebel));
        scn.LSChooseCard(aved);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(aved));
    }

    @Test
    public void UtinniAddsToJawasAndSandcrawlersInBattleWithThreeJawas() {
        var scn = GetScenario();

        var utinni = scn.GetLSCard("utinni");
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var jawa3 = scn.GetLSCard("jawa3");
        var crawler = scn.GetLSCard("crawler");
        var driver = scn.GetLSCard("driver");
        var rebel = scn.GetLSCard("rebel");
        var uutkik = scn.GetLSCard("uutkik");
        var docks = scn.GetLSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var dsjawa = scn.GetDSCard("dsjawa");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLSHand(utinni);
        scn.MoveCardsToLocation(marketplace, jawa, jawa2, jawa3, crawler, rebel, trooper, dsjawa);
        scn.BoardAsPilot(crawler, driver);
        scn.MoveCardsToLocation(docks, uutkik);
        scn.SkipToPhase(Phase.BATTLE);
        int crawlerPower = scn.GetPower(crawler);
        int jawaPower = scn.GetPower(jawa);
        int jawaForfeit = scn.GetForfeit(jawa);
        int crawlerForfeit = scn.GetForfeit(crawler);
        int rebelPower = scn.GetPower(rebel);
        int dsJawaPower = scn.GetPower(dsjawa);
        int uutkikPower = scn.GetPower(uutkik);
        scn.DSInitiateBattle(marketplace);
        scn.LSPlayCard(utinni, "Add power");
        scn.PassResponses("Utinni");
        //test1: each of your Jawas and sandcrawlers there
        assertEquals(jawaPower + 1, scn.GetPower(jawa));
        assertEquals(jawaPower + 1, scn.GetPower(jawa3));
        assertEquals(crawlerPower + 1, scn.GetPower(crawler));
        assertEquals(jawaForfeit + 1, scn.GetForfeit(jawa));
        assertEquals(crawlerForfeit + 1, scn.GetForfeit(crawler));
        assertEquals(Float.MAX_VALUE, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), jawa), scn.epsilon);
        assertEquals(Float.MAX_VALUE, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), crawler), scn.epsilon);
        //test2: not other cards, opponent's Jawas or Jawas elsewhere
        assertEquals(rebelPower, scn.GetPower(rebel));
        assertEquals(dsJawaPower, scn.GetPower(dsjawa));
        assertEquals(uutkikPower, scn.GetPower(uutkik));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), rebel), scn.epsilon);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), dsjawa), scn.epsilon);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), uutkik), scn.epsilon);
        //test3: only this turn
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
        scn.PassBattleActions();
        scn.PassMoveActions();
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(jawaPower, scn.GetPower(jawa));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), jawa), scn.epsilon);
    }

    @Test
    public void UtinniNeedsThreeOwnJawasInBattle() {
        var scn = GetScenario();

        var utinni = scn.GetLSCard("utinni");
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var docks = scn.GetLSCard("docks");
        var uutkik = scn.GetLSCard("uutkik");
        var trooper = scn.GetDSCard("trooper");
        var dsjawa = scn.GetDSCard("dsjawa");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLSHand(utinni);
        scn.MoveCardsToLocation(marketplace, jawa, jawa2, trooper, dsjawa);
        scn.MoveCardsToLocation(docks, uutkik);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        assertFalse(scn.LSCardPlayAvailable(utinni));
    }

    @Test
    public void UtinniUsesMagneticSuctionTube() {
        var scn = GetScenario();

        var utinni = scn.GetLSCard("utinni");
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var jawa3 = scn.GetLSCard("jawa3");
        var crawler = scn.GetLSCard("crawler");
        var driver = scn.GetLSCard("driver");
        var tube = scn.GetLSCard("tube");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(utinni);
        scn.MoveCardsToLocation(marketplace, jawa, jawa2, jawa3, crawler, trooper);
        scn.BoardAsPilot(crawler, driver);
        scn.AttachCardsTo(crawler, tube);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        scn.LSPlayCard(utinni, "Use");
        scn.LSChooseCard(tube);
        scn.PassResponses("Utinni");
        scn.LSChooseCard(trooper);
        scn.PrepareLSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, trooper);
    }
}
