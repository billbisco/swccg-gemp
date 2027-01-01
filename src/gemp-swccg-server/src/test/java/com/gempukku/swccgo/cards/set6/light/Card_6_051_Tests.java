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

public class Card_6_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("holo", "6_51");
                    put("runit", "3_15");
                    put("threepio", "1_5");
                    put("hologram", "1_86");
                    put("dejarik", "1_53");
                    put("luke", "1_19");
                    put("houjix", "2_50");
                }},
                new HashMap<>() {{
                    put("dsrunit", "1_192");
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
    public void HoloprojectorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("holo").getBlueprint();

        assertEquals("Holoprojector", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void HoloprojectorDeploysOnYourRUnitDroid() {
        var scn = GetScenario();
        var holo = scn.GetLSCard("holo");
        var runit = scn.GetLSCard("runit");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), runit, threepio);
        scn.MoveCardsToLSHand(holo);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(holo);
        assertTrue(scn.LSHasCardChoiceAvailable(runit));
        assertFalse(scn.LSHasCardChoiceAvailable(threepio));
    }

    @Test
    public void HoloprojectorTakesHologramOrDejarikIntoHandForOneForceOncePerControlPhase() {
        var scn = GetScenario();
        var holo = scn.GetLSCard("holo");
        var runit = scn.GetLSCard("runit");
        var hologram = scn.GetLSCard("hologram");
        var dejarik = scn.GetLSCard("dejarik");
        var luke = scn.GetLSCard("luke");
        //test1: a hologram or a dejarik card
        //test2: 1 Force
        //test3: once per control phase
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), runit);
        scn.AttachCardsTo(runit, holo);
        scn.MoveCardsToBottomOfLSReserveDeck(hologram, dejarik, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(holo);
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, hologram)); //test1
        assertTrue(Selectable(scn, VirtualTableScenario.LS, dejarik));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, luke));
        scn.LSChooseCard(dejarik);
        scn.PassAllResponses();
        assertInHand(dejarik);
        assertEquals(1, force - scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(holo)); //test3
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
