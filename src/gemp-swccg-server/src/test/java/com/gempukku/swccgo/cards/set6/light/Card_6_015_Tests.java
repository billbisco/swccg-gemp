package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("geezum", "6_15");
                    put("snivvian", "6_41");
                    put("chamber", "6_81");
                    put("farm", "1_132");
                    put("cantina", "1_128");
                    put("corridor", "7_114");
                    put("snivvian2", "6_41");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void GeezumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("geezum").getBlueprint();

        assertEquals("Geezum", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SNIVVIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void GeezumTakesRelatedSiteIntoHandForTwoForceDuringYourControlPhaseAtExteriorPlanetSite() {
        var scn = GetScenario();
        var geezum = scn.GetLSCard("geezum");
        var farm = scn.GetLSCard("farm");
        var cantina = scn.GetLSCard("cantina");
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        //test1: Tatooine sites only
        //test2: 2 Force
        //test3: once per control phase
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), geezum);
        scn.MoveCardsToBottomOfLSReserveDeck(farm, cantina, corridor, luke);
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(geezum, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, farm)); //test1
        assertTrue(Selectable(scn, VirtualTableScenario.LS, cantina));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, corridor));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, luke));
        scn.LSChooseCard(cantina);
        scn.PassAllResponses();
        assertInHand(cantina);
        assertEquals(2, force - scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(geezum)); //test3
    }

    @Test
    public void GeezumCannotTakeSiteIntoHandAtInteriorSite() {
        var scn = GetScenario();
        var geezum = scn.GetLSCard("geezum");
        var chamber = scn.GetLSCard("chamber");
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, geezum);
        scn.MoveCardsToBottomOfLSReserveDeck(farm);
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(geezum));
    }

    @Test
    public void GeezumMakesYourOtherSnivviansForfeitPlusTwoWhileAtAudienceChamber() {
        var scn = GetScenario();
        var geezum = scn.GetLSCard("geezum");
        var snivvian = scn.GetLSCard("snivvian");
        var chamber = scn.GetLSCard("chamber");
        var snivvian2 = scn.GetLSCard("snivvian2");
        //test1: Snivvians anywhere, not Geezum himself
        //test2: not while he is elsewhere
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, geezum, snivvian);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), snivvian2);
        assertEquals(2 + 2, scn.GetForfeit(snivvian)); //test1
        assertEquals(2 + 2, scn.GetForfeit(snivvian2));
        assertEquals(2, scn.GetForfeit(geezum));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), geezum);
        assertEquals(2, scn.GetForfeit(snivvian)); //test2
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
