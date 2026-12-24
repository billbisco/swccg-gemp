package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sabacc", "7_109");
                    put("trooper", "1_28");
                    put("gambler", "1_11");
                    put("luke", "1_19");
                    put("leader", "1_17");
                    put("blaster", "1_152");
                    put("droid", "2_12");
                    put("d5", "11_48");
                    put("farm", "1_132");
                    put("d4", "1_90");
                }},
                new HashMap<>() {{
                    put("warrior", "1_194");
                    put("dsblaster", "1_317");
                    put("skiff", "112_18");
                    put("barge", "6_172");
                    put("dstrooper", "1_194");
                    put("cannon", "8_178");
                }},
                20, 20,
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
    public void TrooperSabaccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sabacc").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TrooperSabaccCanBePlayedOnlyWithYourGamblerOrTrooperAtSite() {
        var scn = GetScenario();
        var sabacc = scn.GetLSCard("sabacc");
        var trooper = scn.GetLSCard("trooper");
        var gambler = scn.GetLSCard("gambler");
        var luke = scn.GetLSCard("luke");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, warrior);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(sabacc));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gambler);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(sabacc));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.LSPlayCard(sabacc);
        assertTrue(scn.LSHasCardChoicesAvailable(gambler, trooper));
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
    }

    /** The given character plays against an unseen adversary; both players keep their two prepared cards. */
    private void PlaySabacc(VirtualTableScenario scn, PhysicalCardImpl player, PhysicalCardImpl ls1, PhysicalCardImpl ls2, PhysicalCardImpl ds1, PhysicalCardImpl ds2) {
        var sabacc = scn.GetLSCard("sabacc");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), player);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(ls1, ls2);
        scn.MoveCardsToTopOfDSReserveDeck(ds1, ds2);
        scn.LSPlayCard(sabacc);
        scn.LSChooseCard(player);
        scn.PassAllResponses();
        scn.DSExpectDecision("draw another sabacc card");
        scn.DSChooseNo();
        scn.LSChooseNo();
    }

    @Test
    public void TrooperSabaccLetsTrooperUseWeaponAsWildCardAndSetLeaderFromTwoToSeven() {
        var scn = GetScenario();
        //test1: both cards are wild for a trooper
        //test2: 2 is the lowest and 7 the highest value
        var trooper = scn.GetLSCard("trooper");
        var leader = scn.GetLSCard("leader");
        var blaster = scn.GetLSCard("blaster");
        var warrior = scn.GetDSCard("warrior");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();
        PlaySabacc(scn, trooper, leader, blaster, warrior, dstrooper);
        scn.LSExpectDecision("set sabacc value");
        assertTrue(scn.LSHasCardChoicesAvailable(leader, blaster)); //test1
        scn.LSChooseCard(blaster);
        scn.LSChooseYes();
        assertEquals(2, scn.LSGetChoiceMin()); //test2
        assertEquals(7, scn.LSGetChoiceMax());
        scn.LSDecided(4);
        scn.LSChooseCard(leader);
        scn.LSDecided(7);
        assertEquals(4 + 7, scn.GetLSSabaccTotal());
        assertEquals(1 + 1, scn.GetDSSabaccTotal());
    }

    @Test
    public void TrooperSabaccDoesNotLetGamblerUseWeaponAsWildCard() {
        var scn = GetScenario();
        //test1: the blaster counts for its destiny of 3
        var gambler = scn.GetLSCard("gambler");
        var leader = scn.GetLSCard("leader");
        var blaster = scn.GetLSCard("blaster");
        var warrior = scn.GetDSCard("warrior");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();
        PlaySabacc(scn, gambler, leader, blaster, warrior, dstrooper);
        assertFalse(scn.LSHasCardChoiceAvailable(blaster));
        scn.LSChooseCard(leader);
        scn.LSDecided(7);
        assertEquals(3 + 7, scn.GetLSSabaccTotal()); //test1
    }

    @Test
    public void TrooperSabaccLetsDroidCloneAnotherCard() {
        var scn = GetScenario();
        var gambler = scn.GetLSCard("gambler");
        var droid = scn.GetLSCard("droid");
        var d5 = scn.GetLSCard("d5");
        var warrior = scn.GetDSCard("warrior");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();
        PlaySabacc(scn, gambler, droid, d5, warrior, dstrooper);
        scn.LSChooseCard(droid);
        scn.LSChooseCard(d5);
        assertEquals(5 + 5, scn.GetLSSabaccTotal());
    }

    @Test
    public void TrooperSabaccLetsLocationCloneAnotherCard() {
        var scn = GetScenario();
        var gambler = scn.GetLSCard("gambler");
        var d5 = scn.GetLSCard("d5");
        var farm = scn.GetLSCard("farm");
        var warrior = scn.GetDSCard("warrior");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();
        PlaySabacc(scn, gambler, farm, d5, warrior, dstrooper);
        scn.LSChooseCard(farm);
        scn.LSChooseCard(d5);
        assertEquals(5 + 5, scn.GetLSSabaccTotal());
    }

    /** Han Solo wins with 5 + 4 against the two given cards. */
    private void WinAgainst(VirtualTableScenario scn, PhysicalCardImpl ds1, PhysicalCardImpl ds2) {
        var gambler = scn.GetLSCard("gambler");
        var d5 = scn.GetLSCard("d5");
        var d4 = scn.GetLSCard("d4");
        PlaySabacc(scn, gambler, d5, d4, ds1, ds2);
        scn.PassAllResponses();
    }

    @Test
    public void TrooperSabaccWinsCharacterWeaponOrTransportVehicleWithoutArmorAsStakes() {
        var scn = GetScenario();
        //test1: Light Side chooses between the two stakes
        //test2: the chosen one goes to Light Side's Used Pile, the other stays Dark Side's
        var dsblaster = scn.GetDSCard("dsblaster");
        var skiff = scn.GetDSCard("skiff");

        scn.StartGame();
        WinAgainst(scn, dsblaster, skiff);
        scn.LSExpectDecision("place in your Used Pile");
        assertTrue(scn.LSHasCardChoicesAvailable(dsblaster, skiff)); //test1
        scn.LSChooseCard(skiff);
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(skiff)); //test2
        assertFalse(scn.GetLSUsedPile().contains(dsblaster));
    }

    @Test
    public void TrooperSabaccDoesNotWinTransportVehicleWithArmorOrVehicleWeaponAsStakes() {
        var scn = GetScenario();
        //test1: Light Side only chooses which of them is lost
        var barge = scn.GetDSCard("barge");
        var cannon = scn.GetDSCard("cannon");

        scn.StartGame();
        WinAgainst(scn, barge, cannon);
        scn.LSExpectDecision("to be lost");
        assertTrue(scn.LSHasCardChoicesAvailable(barge, cannon));
        scn.LSChooseCard(barge);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(barge)); //test1
    }
}
