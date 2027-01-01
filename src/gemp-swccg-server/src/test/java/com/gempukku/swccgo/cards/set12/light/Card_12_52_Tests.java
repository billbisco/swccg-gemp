package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_52_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guts", "12_52");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("hobbie", "3_5");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("audience", "6_162");
                    put("scum", "6_149");
                    put("aurra", "11_52");
                    put("plains", "3_148");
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
    public void YouveGotALotOfGutsComingHereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("guts").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YouveGotALotOfGutsComingHereDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var guts = scn.GetLSCard("guts");

        scn.StartGame();
        scn.MoveCardsToLSHand(guts);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(guts);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, guts);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), guts, Title.Alter));
    }

    @Test
    public void YouveGotALotOfGutsComingHereAddsOneToPowerAndForfeitOfUniqueRebelsOfAbilityThree() {
        var scn = GetScenario();
        //test1: Han has ability 3
        //test2: not Luke of ability 4, Hobbie of ability 2 or a non-unique Rebel
        var guts = scn.GetLSCard("guts");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var hobbie = scn.GetLSCard("hobbie");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han, luke, hobbie, trooper);
        int lukePower = scn.GetPower(luke);
        int hobbiePower = scn.GetPower(hobbie);
        scn.MoveCardsToLSSideOfTable(guts);
        assertEquals(3 + 1, scn.GetPower(han)); //test1
        assertEquals(6 + 1, scn.GetForfeit(han));
        assertEquals(lukePower, scn.GetPower(luke)); //test2
        assertEquals(7, scn.GetForfeit(luke));
        assertEquals(hobbiePower, scn.GetPower(hobbie));
        assertEquals(4, scn.GetForfeit(hobbie));
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(2, scn.GetForfeit(trooper));
    }

    @Test
    public void YouveGotALotOfGutsComingHereAddsTwoToPowerAndForfeitAtCloudCityOrJabbasPalaceSite() {
        var scn = GetScenario();
        var guts = scn.GetLSCard("guts");
        var han = scn.GetLSCard("han");
        var audience = scn.GetDSCard("audience");

        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLSSideOfTable(guts);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        assertEquals(3 + 2, scn.GetPower(han));
        assertEquals(6 + 2, scn.GetForfeit(han));
        scn.MoveCardsToLocation(audience, han);
        assertEquals(3 + 2, scn.GetPower(han));
        assertEquals(6 + 2, scn.GetForfeit(han));
    }

    private void DSInitiatesBattleWithScumAndVillainy(VirtualTableScenario scn, PhysicalCardImpl hansSite) {
        var guts = scn.GetLSCard("guts");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var audience = scn.GetDSCard("audience");
        var scum = scn.GetDSCard("scum");
        var aurra = scn.GetDSCard("aurra");
        var plains = scn.GetDSCard("plains");
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLSSideOfTable(guts);
        scn.MoveLocationToTable(plains);
        scn.AttachCardsTo(audience, scum);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra, luke);
        scn.MoveCardsToLocation(hansSite, han);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassAllResponses();
    }

    @Test
    public void YouveGotALotOfGutsComingHereStopsRetrievalFromScumAndVillainyWhileHanAtBattleground() {
        var scn = GetScenario();

        scn.StartGame();
        DSInitiatesBattleWithScumAndVillainy(scn, scn.GetLSStartingLocation());
        assertTrue(scn.IsActiveBattle());
        assertEquals(4, scn.GetDSLostPileCount());
    }

    @Test
    public void YouveGotALotOfGutsComingHereDoesNotStopRetrievalFromScumAndVillainyWhileHanNotAtBattleground() {
        var scn = GetScenario();
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        DSInitiatesBattleWithScumAndVillainy(scn, plains);
        assertTrue(scn.IsActiveBattle());
        assertEquals(4 - 2, scn.GetDSLostPileCount());
    }
}
