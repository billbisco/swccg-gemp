package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_204_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("endor", "204_24");
                    put("forest", "8_74"); // Endor: Great Forest
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                    put("wicket", "1_20"); // Momaw Nadon (alien)
                }},
                new HashMap<>() {{
                    put("scout", "8_92"); // Biker Scout Trooper
                    put("storm", "1_194");
                    put("tie", "1_304");
                    put("ponda", "1_190");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EndorStatsAreCorrect() {
        /**
         * Title: Endor
         * Side: Light
         * Type: Location
         * Subtype: SYSTEM
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Endor, Planet, Virtual Set 4, Light Force, Dark Force
         * Set: Virtual Set 4
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("endor").getBlueprint();

        assertEquals("Endor", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_4);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("endor"), Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("endor"), Icon.DARK_FORCE));
        assertEquals("If you have no Rebels on Endor, Force drain -1 here. If you control, each of opponent's biker scouts is forfeit -1.", card.getLocationLightSideGameText());
        assertEquals("If you have no Imperials on Endor, Force drain -1 here.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Endor() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        return scn;
    }

    private int LightDrain(String atForest, String atMarketplace) {
        var scn = Endor();
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetLSCard("xwing"));
        if (atForest != null) scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard(atForest));
        if (atMarketplace != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(atMarketplace));
        scn.SkipToLSTurn(Phase.CONTROL);
        return LSDrain(scn, scn.GetLSCard("endor"));
    }

    @Test
    public void EndorIsForceDrainMinusOneForLightSideUnlessRebelOnEndor() {
        //test1: a Rebel on Endor; test2: none, only an alien, or a Rebel elsewhere
        assertEquals(2, LightDrain("trooper", null)); //test1
        assertEquals(1, LightDrain(null, null)); //test2
        assertEquals(1, LightDrain("wicket", "trooper"));
    }

    private int DarkDrain(String atForest, String atMarketplace) {
        var scn = Endor();
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetDSCard("tie"));
        if (atForest != null) scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetDSCard(atForest));
        if (atMarketplace != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(atMarketplace));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetLSCard("endor"));
    }

    @Test
    public void EndorIsForceDrainMinusOneForDarkSideUnlessImperialOnEndor() {
        assertEquals(2, DarkDrain("storm", null));
        assertEquals(1, DarkDrain(null, null));
        assertEquals(1, DarkDrain("ponda", "storm"));
    }

    @Test
    public void EndorMakesOpponentsBikerScoutsForfeitMinusOneWhileYouControl() {
        //test1: not controlled; test2: controlled, scouts anywhere; test3: other troopers unchanged; test4: contested
        var scn = Endor();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"), scn.GetDSCard("storm"));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("scout"))); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetLSCard("xwing"));
        assertEquals(1, scn.GetForfeit(scn.GetDSCard("scout"))); //test2
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("storm"))); //test3
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetDSCard("tie"));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("scout"))); //test4
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }
}
