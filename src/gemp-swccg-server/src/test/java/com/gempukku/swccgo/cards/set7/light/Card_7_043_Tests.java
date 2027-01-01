package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("soth", "7_43");
                    put("chamber", "6_81");
                    put("corellian", "2_6");
                    put("geezum", "6_15");
                    put("jawa", "1_12");
                    put("rebelscout", "3_16");
                    put("thief", "1_14");
                    put("momaw", "1_20");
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
    public void SothPetikkinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("soth").getBlueprint();

        assertEquals("Soth Petikkin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Soth is at the site in Light Side's control phase. */
    private void Setup(VirtualTableScenario scn, PhysicalCardImpl site) {
        var soth = scn.GetLSCard("soth");
        var chamber = scn.GetLSCard("chamber");
        var corellian = scn.GetLSCard("corellian");
        var geezum = scn.GetLSCard("geezum");
        var jawa = scn.GetLSCard("jawa");
        var rebelscout = scn.GetLSCard("rebelscout");
        var thief = scn.GetLSCard("thief");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToBottomOfLSReserveDeck(corellian, geezum, jawa, rebelscout, thief, luke);
        scn.MoveCardsToLocation(site, soth);
    }

    @Test
    public void SothPetikkinTakesSmugglerScoutOrThiefAlienIntoHandForOneForceAtJabbasPalaceSiteYouControl() {
        var scn = GetScenario();
        var soth = scn.GetLSCard("soth");
        var corellian = scn.GetLSCard("corellian");
        var geezum = scn.GetLSCard("geezum");
        var jawa = scn.GetLSCard("jawa");
        var rebelscout = scn.GetLSCard("rebelscout");
        var thief = scn.GetLSCard("thief");
        //test1: smuggler, scout, thief
        //test2: not another alien, not a Rebel scout
        //test3: 1 Force
        //test4: once per control phase
        Setup(scn, scn.GetLSCard("chamber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(soth, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, corellian)); //test1
        assertTrue(Selectable(scn, VirtualTableScenario.LS, geezum));
        assertTrue(Selectable(scn, VirtualTableScenario.LS, thief));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, jawa)); //test2
        assertFalse(Selectable(scn, VirtualTableScenario.LS, rebelscout));
        scn.LSChooseCard(geezum);
        scn.PassAllResponses();
        assertInHand(geezum);
        assertEquals(1, force - scn.GetLSForcePileCount()); //test3
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(soth)); //test4
    }

    @Test
    public void SothPetikkinNeedsJabbasPalaceSiteYouControl() {
        var scn = GetScenario();
        var soth = scn.GetLSCard("soth");
        //test1: another Tatooine site
        //test2: Vader is there too
        Setup(scn, scn.GetDSStartingLocation());
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(soth)); //test1
        var other = GetScenario();
        Setup(other, other.GetLSCard("chamber"));
        other.MoveCardsToLocation(other.GetLSCard("chamber"), other.GetDSCard("vader"));
        other.SkipToLSTurn(Phase.CONTROL);
        assertFalse(other.LSCardActionAvailable(other.GetLSCard("soth"))); //test2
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
